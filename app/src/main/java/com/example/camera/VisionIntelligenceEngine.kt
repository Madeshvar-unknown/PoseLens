package com.example.camera

import android.hardware.camera2.CaptureResult
import android.os.SystemClock
import com.example.data.PoseCatalog
import com.example.model.GuideTransform
import com.example.model.PoseItem
import com.example.model.SceneAnalysisSnapshot
import com.example.model.SceneEnvironment
import com.example.model.SensorTelemetry
import kotlin.math.abs
import kotlin.math.min

/**
 * Clean internal boundary for swappable on-device vision intelligence (scene geometry matching,
 * silhouette alignment tracking, eye-line verification, and lighting direction coaching).
 */
interface SceneVisionAnalyzer {
    fun updateContext(
        activePose: PoseItem?,
        transform: GuideTransform,
        allPoses: List<PoseItem>,
        sensorTelemetry: SensorTelemetry,
        isStandbyOrDownward: Boolean,
        isFrontCamera: Boolean
    )

    fun triggerImmediateSceneScan()

    fun onCameraMetadata(meta: CameraMetadataFrame)
}

/**
 * Zero-buffer, hardware-metadata vision intelligence engine driven directly by Camera2 ISP
 * TotalCaptureResult telemetry (ISO, exposure time, AE/AF lock, AWB gains, focus distance,
 * and hardware face bounding boxes) combined with hardware rotation/accelerometer sensors.
 *
 * Uses zero ImageReader / TextureView.getBitmap calls so Gralloc3 buffers are never locked by CPU.
 */
class OnDeviceGeometryVisionAnalyzer(
    private val onSnapshot: (SceneAnalysisSnapshot) -> Unit
) : SceneVisionAnalyzer {

    @Volatile private var activePose: PoseItem? = null
    @Volatile private var transform: GuideTransform = GuideTransform()
    @Volatile private var allPoses: List<PoseItem> = PoseCatalog.poses
    @Volatile private var telemetry: SensorTelemetry = SensorTelemetry()
    @Volatile private var isStandby: Boolean = false
    @Volatile private var isFrontCamera: Boolean = false
    @Volatile private var forceScanRequested: Boolean = false

    private var lastProcessedMs: Long = 0L
    private var smoothedAlignment: Float = 0f
    private var lastScene: SceneEnvironment = SceneEnvironment.STREET
    private var sceneStableCount: Int = 2
    private var lastMeta: CameraMetadataFrame = CameraMetadataFrame()

    override fun updateContext(
        activePose: PoseItem?,
        transform: GuideTransform,
        allPoses: List<PoseItem>,
        sensorTelemetry: SensorTelemetry,
        isStandbyOrDownward: Boolean,
        isFrontCamera: Boolean
    ) {
        this.activePose = activePose
        this.transform = transform
        this.allPoses = allPoses
        this.telemetry = sensorTelemetry
        this.isStandby = isStandbyOrDownward
        this.isFrontCamera = isFrontCamera
    }

    override fun triggerImmediateSceneScan() {
        forceScanRequested = true
        evaluateAndEmit(lastMeta, forced = true)
    }

    override fun onCameraMetadata(meta: CameraMetadataFrame) {
        lastMeta = meta
        val force = forceScanRequested
        if (isStandby && !force) return
        val now = SystemClock.elapsedRealtime()
        val intervalMs = when {
            force -> 0L
            activePose != null && telemetry.isSteady -> 240L
            activePose != null -> 380L
            else -> 560L
        }
        if (now - lastProcessedMs < intervalMs) return
        evaluateAndEmit(meta, forced = force)
    }

    private fun evaluateAndEmit(meta: CameraMetadataFrame, forced: Boolean) {
        lastProcessedMs = SystemClock.elapsedRealtime()
        forceScanRequested = false

        val iso = meta.iso ?: 200
        val expMs = (meta.exposureTimeNs ?: 16_000_000L) / 1_000_000f
        val aeFlashRequired = meta.aeState == CaptureResult.CONTROL_AE_STATE_FLASH_REQUIRED
        val aeConverged = meta.aeState == CaptureResult.CONTROL_AE_STATE_CONVERGED ||
            meta.aeState == CaptureResult.CONTROL_AE_STATE_LOCKED
        val afLocked = meta.afState == CaptureResult.CONTROL_AF_STATE_FOCUSED_LOCKED ||
            meta.afState == CaptureResult.CONTROL_AF_STATE_PASSIVE_FOCUSED ||
            meta.afState == CaptureResult.CONTROL_AF_STATE_INACTIVE

        // Normalized estimated scene brightness (0 = dark, 1 = bright daylight)
        val exposureProduct = (iso.toFloat() * expMs).coerceAtLeast(1f)
        val estimatedLuma = when {
            aeFlashRequired || exposureProduct > 24_000f -> 0.16f
            exposureProduct > 9_000f -> 0.34f
            exposureProduct > 3_000f -> 0.56f
            else -> 0.78f
        }

        val redGain = meta.awbRedGain ?: 1.5f
        val blueGain = meta.awbBlueGain ?: 1.5f
        val warmthRatio = redGain / blueGain.coerceAtLeast(0.4f)
        val focusDiopters = meta.focusDistance ?: 0.5f
        val pitch = telemetry.pitchDegrees

        val rawScene = when {
            isFrontCamera -> SceneEnvironment.CLOSE_UP
            estimatedLuma < 0.22f -> SceneEnvironment.LOW_LIGHT
            focusDiopters > 1.6f || (meta.faceWidthNorm != null && meta.faceWidthNorm > 0.28f) ->
                SceneEnvironment.CLOSE_UP
            pitch < -14f -> SceneEnvironment.STAIRS
            pitch > 12f && estimatedLuma > 0.62f -> SceneEnvironment.ARCHITECTURE
            estimatedLuma > 0.68f && warmthRatio < 1.15f -> SceneEnvironment.SCENIC_OPEN
            warmthRatio > 1.32f && estimatedLuma in 0.24f..0.60f -> SceneEnvironment.CAFE_TABLE
            abs(telemetry.rollDegrees) < 2.2f && estimatedLuma in 0.45f..0.68f -> SceneEnvironment.WALL
            else -> SceneEnvironment.STREET
        }

        if (forced) {
            lastScene = rawScene
            sceneStableCount = 4
        } else if (rawScene == lastScene) {
            sceneStableCount = min(sceneStableCount + 1, 10)
        } else {
            sceneStableCount--
            if (sceneStableCount <= 0) {
                lastScene = rawScene
                sceneStableCount = 2
            }
        }

        val sceneConfidence = (0.64f + sceneStableCount * 0.034f).coerceIn(0.62f, 0.98f)
        val matchedIds = PoseCatalog.matchPosesForScene(lastScene, allPoses, limit = 5).map { it.id }

        val pose = activePose
        var alignment = 0f
        var eyeAligned = false

        if (pose != null) {
            val spec = pose.vectorSpec
            val targetX = (spec.targetCenterX + transform.offsetX).let { if (transform.isMirrored) 1f - it else it }
            val targetEyeY = (spec.eyeLineY + transform.offsetY).coerceIn(0.14f, 0.72f)

            val levelFactor = (1f - (abs(telemetry.rollDegrees) / 14f)).coerceIn(0f, 1f)
            val steadyFactor = if (telemetry.isSteady) 1f else 0.35f
            val hardwareFocusFactor = if (afLocked) 1f else 0.55f
            val hardwareAeFactor = if (aeConverged) 1f else 0.65f

            val rawAlignment = if (meta.faceCenterX != null && meta.faceCenterY != null) {
                val dx = abs(meta.faceCenterX - targetX)
                val dy = abs(meta.faceCenterY - targetEyeY)
                val xMatch = (1f - dx / 0.32f).coerceIn(0f, 1f)
                val yMatch = (1f - dy / 0.26f).coerceIn(0f, 1f)
                eyeAligned = dy < 0.10f && telemetry.isSteady
                (xMatch * 0.36f + yMatch * 0.34f + levelFactor * 0.15f + steadyFactor * 0.15f).coerceIn(0f, 1f)
            } else {
                // Non-face / back-view / scenic framing alignment via hardware AF/AE + horizon level + steadiness
                eyeAligned = telemetry.isLevel && telemetry.isSteady && afLocked
                (levelFactor * 0.38f + steadyFactor * 0.30f + hardwareFocusFactor * 0.18f + hardwareAeFactor * 0.14f)
                    .coerceIn(0f, 1f)
            }

            smoothedAlignment = smoothedAlignment * 0.65f + rawAlignment * 0.35f
            alignment = smoothedAlignment
        } else {
            smoothedAlignment = 0f
        }

        val lightingAdvice = when {
            aeFlashRequired || estimatedLuma < 0.22f -> "Low light — try Direct Flash or Torch fill"
            warmthRatio > 1.38f -> "Warm indoor light — try Warm Espresso or Soft Window"
            estimatedLuma > 0.74f && pitch > 8f -> "Bright sky ahead — keep HDR Auto active"
            else -> null
        }

        onSnapshot(
            SceneAnalysisSnapshot(
                detectedScene = lastScene,
                sceneConfidence = sceneConfidence,
                recommendedPoseIds = matchedIds,
                alignmentScore = alignment,
                eyeLineAligned = eyeAligned,
                subjectMotionLevel = if (telemetry.isSteady) 0.04f else 0.45f,
                lightingAdvice = lightingAdvice,
                isPointedDown = isStandby,
                isLowLight = estimatedLuma < 0.22f,
                averageLuma = estimatedLuma
            )
        )
    }
}
