package com.example.camera

import android.annotation.SuppressLint
import android.graphics.ColorMatrix
import android.graphics.Rect
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.CaptureResult
import android.hardware.camera2.TotalCaptureResult
import android.os.SystemClock
import android.util.Range
import androidx.camera.camera2.interop.Camera2CameraControl
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.Camera2Interop
import androidx.camera.camera2.interop.CaptureRequestOptions
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.view.PreviewView
import com.example.model.EditorialLook
import com.example.model.HdrModeOption
import com.example.model.WhiteBalancePreset
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Lightweight, zero-buffer Camera2 ISP telemetry extracted directly from TotalCaptureResult.
 * Avoids any ImageReader / TextureView.getBitmap / ZSL Gralloc3 buffer locks while providing real
 * hardware exposure, ISO, AF/AE lock, AWB color gains, focus distance, and face detection metadata.
 */
data class CameraMetadataFrame(
    val iso: Int? = null,
    val exposureTimeNs: Long? = null,
    val aeState: Int? = null,
    val afState: Int? = null,
    val faceCenterX: Float? = null,
    val faceCenterY: Float? = null,
    val faceWidthNorm: Float? = null,
    val awbRedGain: Float? = null,
    val awbBlueGain: Float? = null,
    val focusDistance: Float? = null
)

/**
 * Native Camera2 + CameraX ISP Imaging Engine:
 * - Resolves native Vendor Extensions (HDR / Auto) where supported by device HAL
 * - Attaches read-only, zero-buffer metadata telemetry callbacks to Preview
 * - Uses stable CAPTURE_MODE_MINIMIZE_LATENCY / CAPTURE_MODE_MAXIMIZE_QUALITY (no ZSL private ImageReader ring buffer)
 * - Drives real hardware White Balance (AWB presets + AWB Lock), Manual EV Compensation,
 *   Face-Weighted AE/AF Metering, and Torch Fill
 * - Generates a unified ColorMatrix for final JPEG grading
 */
@OptIn(ExperimentalCamera2Interop::class)
object CameraImagingEngine {

    /**
     * Checks whether the camera HAL supports FULL or LEVEL_3 Camera2 capabilities before applying
     * advanced Camera2Interop options.
     */
    fun isAdvancedCamera2Hardware(cameraInfo: CameraInfo?): Boolean {
        if (cameraInfo == null) return false
        return try {
            val level = Camera2CameraInfo.from(cameraInfo)
                .getCameraCharacteristic(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)
            level == CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL ||
                level == CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Resolves the best hardware CameraSelector for the requested HDR mode using CameraX Vendor Extensions.
     * Falls back cleanly to the base CameraSelector if the device/emulator does not advertise vendor HDR.
     */
    fun resolveExtensionCameraSelector(
        extensionsManager: ExtensionsManager?,
        baseSelector: CameraSelector,
        hdrMode: HdrModeOption
    ): Pair<CameraSelector, Boolean> {
        if (extensionsManager == null || hdrMode == HdrModeOption.OFF) {
            return baseSelector to false
        }
        val desiredExtension = when (hdrMode) {
            HdrModeOption.ON -> ExtensionMode.HDR
            HdrModeOption.AUTO -> ExtensionMode.AUTO
            HdrModeOption.OFF -> ExtensionMode.NONE
        }
        return try {
            if (extensionsManager.isExtensionAvailable(baseSelector, desiredExtension)) {
                extensionsManager.getExtensionEnabledCameraSelector(baseSelector, desiredExtension) to true
            } else if (hdrMode == HdrModeOption.AUTO &&
                extensionsManager.isExtensionAvailable(baseSelector, ExtensionMode.HDR)
            ) {
                extensionsManager.getExtensionEnabledCameraSelector(baseSelector, ExtensionMode.HDR) to true
            } else {
                baseSelector to false
            }
        } catch (_: Throwable) {
            baseSelector to false
        }
    }

    /**
     * Attaches a throttled, read-only, zero-buffer CameraCaptureSession.CaptureCallback for
     * real-time ISP scene & lighting telemetry without modifying vendor HAL preview processing modes.
     */
    fun configurePreviewIspAndTelemetry(
        previewBuilder: Preview.Builder,
        cameraInfo: CameraInfo?,
        vendorExtensionActive: Boolean,
        isFrontCamera: Boolean,
        onMetadata: (CameraMetadataFrame) -> Unit
    ) {
        if (vendorExtensionActive) return
        try {
            val extender = Camera2Interop.Extender(previewBuilder)
            val c2Info = cameraInfo?.let {
                try {
                    Camera2CameraInfo.from(it)
                } catch (_: Throwable) {
                    null
                }
            }
            val activeArray: Rect? = try {
                c2Info?.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE)
            } catch (_: Throwable) {
                null
            }
            val faceModes: IntArray? = try {
                c2Info?.getCameraCharacteristic(CameraCharacteristics.STATISTICS_INFO_AVAILABLE_FACE_DETECT_MODES)
            } catch (_: Throwable) {
                null
            }
            if (faceModes != null && faceModes.contains(CaptureRequest.STATISTICS_FACE_DETECT_MODE_SIMPLE)) {
                extender.setCaptureRequestOption(
                    CaptureRequest.STATISTICS_FACE_DETECT_MODE,
                    CaptureRequest.STATISTICS_FACE_DETECT_MODE_SIMPLE
                )
            }

            var lastEmitMs = 0L
            extender.setSessionCaptureCallback(object : CameraCaptureSession.CaptureCallback() {
                override fun onCaptureCompleted(
                    session: CameraCaptureSession,
                    request: CaptureRequest,
                    result: TotalCaptureResult
                ) {
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastEmitMs < 400L) return
                    lastEmitMs = now

                    try {
                        val iso = result.get(CaptureResult.SENSOR_SENSITIVITY)
                        val expNs = result.get(CaptureResult.SENSOR_EXPOSURE_TIME)
                        val aeState = result.get(CaptureResult.CONTROL_AE_STATE)
                        val afState = result.get(CaptureResult.CONTROL_AF_STATE)
                        val gains = result.get(CaptureResult.COLOR_CORRECTION_GAINS)
                        val focusDist = result.get(CaptureResult.LENS_FOCUS_DISTANCE)

                        var faceCx: Float? = null
                        var faceCy: Float? = null
                        var faceW: Float? = null
                        val faces = result.get(CaptureResult.STATISTICS_FACES)
                        if (!faces.isNullOrEmpty() && activeArray != null && activeArray.width() > 0 && activeArray.height() > 0) {
                            val b = faces[0].bounds
                            val rawX = (b.centerY().toFloat() / activeArray.height().toFloat()).coerceIn(0f, 1f)
                            val rawY = (b.centerX().toFloat() / activeArray.width().toFloat()).coerceIn(0f, 1f)
                            faceCx = if (isFrontCamera) rawX else (1f - rawX)
                            faceCy = rawY
                            faceW = (b.height().toFloat() / activeArray.height().toFloat()).coerceIn(0.05f, 0.9f)
                        }

                        onMetadata(
                            CameraMetadataFrame(
                                iso = iso,
                                exposureTimeNs = expNs,
                                aeState = aeState,
                                afState = afState,
                                faceCenterX = faceCx,
                                faceCenterY = faceCy,
                                faceWidthNorm = faceW,
                                awbRedGain = gains?.red,
                                awbBlueGain = gains?.blue,
                                focusDistance = focusDist
                            )
                        )
                    } catch (_: Throwable) {
                    }
                }
            })
        } catch (_: Throwable) {
        }
    }

    /**
     * Builds a rock-solid ImageCapture use case without CameraX ZslControlImpl private reprocessing
     * ring buffers (which trigger Gralloc3 unlock BAD_VALUE / Maximum image number reached on HALs).
     */
    @SuppressLint("UnsafeOptInUsageError")
    fun buildOptimalImageCapture(
        vendorExtensionActive: Boolean,
        flashMode: Int
    ): ImageCapture {
        val captureMode = if (vendorExtensionActive) {
            ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
        } else {
            ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
        }
        return ImageCapture.Builder()
            .setCaptureMode(captureMode)
            .setFlashMode(flashMode)
            .build()
    }

    /**
     * Applies hardware White Balance preset (and optional AWB Lock for consistent multi-shot sessions)
     * directly to the live Camera2 control pipeline.
     */
    fun applyHardwareWhiteBalance(
        camera: Camera?,
        preset: WhiteBalancePreset,
        lockAwb: Boolean
    ) {
        val control = camera?.cameraControl ?: return
        val awbMode = when (preset) {
            WhiteBalancePreset.AUTO -> CaptureRequest.CONTROL_AWB_MODE_AUTO
            WhiteBalancePreset.DAYLIGHT -> CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT
            WhiteBalancePreset.CLOUDY -> CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT
            WhiteBalancePreset.TUNGSTEN -> CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT
            WhiteBalancePreset.SHADE -> CaptureRequest.CONTROL_AWB_MODE_SHADE
        }
        try {
            val c2Control = Camera2CameraControl.from(control)
            val options = CaptureRequestOptions.Builder()
                .setCaptureRequestOption(CaptureRequest.CONTROL_AWB_MODE, awbMode)
                .setCaptureRequestOption(CaptureRequest.CONTROL_AWB_LOCK, lockAwb && preset == WhiteBalancePreset.AUTO)
                .build()
            c2Control.setCaptureRequestOptions(options)
        } catch (_: Throwable) {
            // Safe fallback when vendor extension wraps control
        }
    }

    /**
     * Maps normalized EV slider (-2.0..+2.0 stops) to the device's real ExposureState index range.
     */
    fun applyHardwareExposureCompensation(camera: Camera?, evStops: Float): Float {
        val info = camera?.cameraInfo ?: return 0f
        val state = info.exposureState
        if (!state.isExposureCompensationSupported) return 0f
        val range: Range<Int> = state.exposureCompensationRange
        val step = state.exposureCompensationStep.toFloat().takeIf { it > 0f } ?: 0.33f
        val targetIndex = (evStops / step).roundToInt().coerceIn(range.lower, range.upper)
        return try {
            camera.cameraControl.setExposureCompensationIndex(targetIndex)
            targetIndex * step
        } catch (_: Throwable) {
            0f
        }
    }

    /**
     * Triggers hardware Face-Weighted or Tap-to-Focus AE/AF/AWB metering at normalized screen coordinates.
     */
    fun triggerWeightedMetering(
        camera: Camera?,
        previewView: PreviewView?,
        xNormalized: Float,
        yNormalized: Float,
        autoCancelSeconds: Long = 5L
    ) {
        val cam = camera ?: return
        val pv = previewView ?: return
        if (pv.width <= 0 || pv.height <= 0) return
        try {
            val px = (xNormalized.coerceIn(0.08f, 0.92f)) * pv.width
            val py = (yNormalized.coerceIn(0.08f, 0.92f)) * pv.height
            val point = pv.meteringPointFactory.createPoint(px, py)
            val action = FocusMeteringAction.Builder(
                point,
                FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB
            )
                .setAutoCancelDuration(autoCancelSeconds, TimeUnit.SECONDS)
                .build()
            cam.cameraControl.startFocusAndMetering(action)
        } catch (_: Throwable) {
        }
    }

    /**
     * Builds the unified 4x5 ColorMatrix used in PhotoCapturePipeline to preserve natural skin tones
     * and deliver exact editorial color grading, warmth trim, and highlight protection.
     */
    fun buildUnifiedColorMatrix(
        look: EditorialLook,
        lookIntensity: Float,
        wbWarmthShift: Float, // -1f (cooler) .. +1f (warmer)
        softwareHdrHighlightProtect: Boolean
    ): ColorMatrix {
        val result = ColorMatrix()

        if (look.id != "true_neutral" && lookIntensity > 0.01f) {
            result.postConcat(ColorMatrix(look.buildColorMatrix(lookIntensity)))
        }

        if (abs(wbWarmthShift) > 0.02f) {
            val w = wbWarmthShift.coerceIn(-1f, 1f) * 0.14f
            val wbMatrix = ColorMatrix(
                floatArrayOf(
                    1f + w * 0.72f, 0f, 0f, 0f, w * 8f,
                    0f, 1f + w * 0.12f, 0f, 0f, 0f,
                    0f, 0f, 1f - w * 0.78f, 0f, -w * 8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            result.postConcat(wbMatrix)
        }

        if (softwareHdrHighlightProtect) {
            val hdrMatrix = ColorMatrix(
                floatArrayOf(
                    0.96f, 0f, 0f, 0f, 7f,
                    0f, 0.96f, 0f, 0f, 7f,
                    0f, 0f, 0.96f, 0f, 7f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            result.postConcat(hdrMatrix)
        }

        return result
    }

    fun isIdentityMatrix(
        look: EditorialLook,
        lookIntensity: Float,
        wbWarmthShift: Float,
        softwareHdrHighlightProtect: Boolean
    ): Boolean {
        return (look.id == "true_neutral" || lookIntensity <= 0.01f) &&
            abs(wbWarmthShift) <= 0.02f &&
            !softwareHdrHighlightProtect
    }
}
