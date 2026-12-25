package com.example.ui.camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.ui.components.computeAspectFrame
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.camera.CameraImagingEngine
import com.example.camera.PhotoCapturePipeline
import com.example.model.FlashModeOption
import com.example.model.HdrModeOption
import com.example.ui.components.CameraToolsTray
import com.example.ui.components.DualCoachingHudPill
import com.example.ui.components.EditorialLookStripPanel
import com.example.ui.components.FilmstripPoseScrubber
import com.example.ui.components.InlinePoseOpacityBar
import com.example.ui.components.MinimalTopBar
import com.example.ui.components.PoseLibraryDrawerOverlay
import com.example.ui.components.PrimaryShutterActionRow
import com.example.ui.components.ProImagingControlPanel
import com.example.ui.components.QuickEvSliderPill
import com.example.ui.components.ShotListSheetOverlay
import com.example.ui.components.TapFocusReticleOverlay
import com.example.ui.components.ViewfinderGuideOverlay
import com.example.ui.theme.CrispOffWhite
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.HudBorderSubtle
import com.example.ui.theme.HudPillScrim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.WarmGrayPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Full-bleed, ultra-clean Situational Pose Camera Screen.
 * - Rock-solid CameraX SurfaceView (PERFORMANCE) + non-ZSL ImageCapture pipeline (zero Gralloc3 errors)
 * - Manual mechanical shutter + optional countdown timer (zero auto-capture surprises)
 * - Uncluttered viewfinder with collapsible Camera Tools Tray, Editorial Film Looks, and 56-Pose Library
 */
@Composable
fun CameraScreen(
    viewModel: CameraViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val composeHaptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Runtime Camera Permission (least-privilege CAMERA only; MediaStore & Photo Picker need zero storage permissions)
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Zero-Permission Android Photo Picker for "Bring Your Own Reference" custom pose extraction
    val referencePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.extractCustomPoseFromGallery(uri)
        }
    }

    // Lifecycle-bound sensor tracker & safe countdown cancellation on pause
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.horizonTracker.start()
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.horizonTracker.stop()
                    viewModel.cancelActiveCountdown()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.horizonTracker.stop()
            viewModel.cancelActiveCountdown()
        }
    }

    // Dedicated single-thread capture executor
    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose {
            try {
                captureExecutor.shutdown()
            } catch (_: Throwable) {
            }
        }
    }

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var cameraUnavailable by remember { mutableStateOf(false) }

    val turns = uiState.sensorTelemetry.quarterTurns
    LaunchedEffect(imageCaptureRef, turns) {
        imageCaptureRef?.targetRotation = turns
    }

    // Screen-fill flash peak burst overlay for front camera Soft Fill
    var frontFillBurstPeak by remember { mutableStateOf(false) }

    // Cached CameraX provider & extensions manager (avoids repeated async initialization across lens/HDR switches)
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var extensionsManagerRef by remember { mutableStateOf<ExtensionsManager?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraProviderRef?.unbindAll()
            } catch (_: Throwable) {
            }
        }
    }

    LaunchedEffect(hasCameraPermission, uiState.isFrontCamera, uiState.hdrMode, previewViewRef) {
        val pv = previewViewRef ?: return@LaunchedEffect
        if (!hasCameraPermission) return@LaunchedEffect

        try {
            val mainExecutor = ContextCompat.getMainExecutor(context)
            val cameraProvider = cameraProviderRef ?: suspendCancellableCoroutine<ProcessCameraProvider> { cont ->
                val future = ProcessCameraProvider.getInstance(context)
                future.addListener({
                    try {
                        if (cont.isActive) cont.resume(future.get())
                    } catch (_: Throwable) {
                        if (cont.isActive) cont.cancel()
                    }
                }, mainExecutor)
            }.also { cameraProviderRef = it }

            val extensionsManager = extensionsManagerRef ?: try {
                suspendCancellableCoroutine<ExtensionsManager?> { cont ->
                    val extFuture = ExtensionsManager.getInstanceAsync(context, cameraProvider)
                    extFuture.addListener({
                        try {
                            if (cont.isActive) cont.resume(extFuture.get())
                        } catch (_: Throwable) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }, mainExecutor)
                }.also { extensionsManagerRef = it }
            } catch (_: Throwable) {
                null
            }

            val baseSelector = if (uiState.isFrontCamera) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }

            val (resolvedSelector, vendorHdrActive) =
                CameraImagingEngine.resolveExtensionCameraSelector(
                    extensionsManager = extensionsManager,
                    baseSelector = baseSelector,
                    hdrMode = uiState.hdrMode
                )

            val preBindInfo = try {
                cameraProvider.getCameraInfo(resolvedSelector)
            } catch (_: Throwable) {
                null
            }

            val previewBuilder = Preview.Builder()
            CameraImagingEngine.configurePreviewIspAndTelemetry(
                previewBuilder = previewBuilder,
                cameraInfo = preBindInfo,
                vendorExtensionActive = vendorHdrActive,
                isFrontCamera = uiState.isFrontCamera,
                onMetadata = { meta -> viewModel.visionAnalyzer.onCameraMetadata(meta) }
            )
            val previewUseCase = previewBuilder.build().also {
                it.surfaceProvider = pv.surfaceProvider
            }

            // Rock-solid non-ZSL ImageCapture (prevents ZslControlImpl & Gralloc3 unlock errors)
            val flashInt = mapCameraXFlashMode(uiState.flashMode, uiState.isFrontCamera)
            val captureUseCase = CameraImagingEngine.buildOptimalImageCapture(flashInt)

            cameraProvider.unbindAll()
            val finalCamera = try {
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    resolvedSelector,
                    previewUseCase,
                    captureUseCase
                )
            } catch (_: Throwable) {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    baseSelector,
                    previewUseCase,
                    captureUseCase
                )
            }

            boundCamera = finalCamera
            imageCaptureRef = captureUseCase
            cameraUnavailable = false
            viewModel.updateHardwareCapabilities(vendorHdrActive = vendorHdrActive)
        } catch (_: Throwable) {
            cameraUnavailable = true
        }
    }

    // Synchronize real hardware Flash Mode & Continuous Torch Fill
    LaunchedEffect(boundCamera, imageCaptureRef, uiState.flashMode, uiState.isFrontCamera) {
        try {
            imageCaptureRef?.flashMode = mapCameraXFlashMode(uiState.flashMode, uiState.isFrontCamera)
            boundCamera?.cameraControl?.enableTorch(uiState.isTorchActive)
        } catch (_: Throwable) {
        }
    }

    // Synchronize hardware Zoom Ratio
    LaunchedEffect(boundCamera, uiState.activeZoomRatio) {
        val cam = boundCamera ?: return@LaunchedEffect
        val zoomState = cam.cameraInfo.zoomState.value
        val minZ = zoomState?.minZoomRatio ?: 1f
        val maxZ = zoomState?.maxZoomRatio ?: 4f
        try {
            cam.cameraControl.setZoomRatio(uiState.activeZoomRatio.coerceIn(minZ, maxZ))
        } catch (_: Throwable) {
        }
    }

    // Synchronize hardware White Balance (AWB preset + AWB lock)
    LaunchedEffect(boundCamera, uiState.wbPreset, uiState.isWbLocked) {
        CameraImagingEngine.applyHardwareWhiteBalance(
            camera = boundCamera,
            preset = uiState.wbPreset,
            lockAwb = uiState.isWbLocked
        )
    }

    // Synchronize hardware Manual EV Compensation
    LaunchedEffect(boundCamera, uiState.evCompensationStops) {
        CameraImagingEngine.applyHardwareExposureCompensation(
            camera = boundCamera,
            evStops = uiState.evCompensationStops
        )
    }

    // Map the fitted guide's eye position into PreviewView coordinates.
    fun meteringTarget(): Offset {
        val state = viewModel.uiState.value
        val spec = state.activePose?.vectorSpec ?: return Offset(0.5f, 0.5f)
        val rotation = state.sensorTelemetry.quarterTurns
        val ratio = if (rotation % 2 == 0) state.aspectRatio.ratio else 1f / state.aspectRatio.ratio
        val aspect = spec.referenceAspect ?: ratio
        val t = state.guideTransform
        val x = (spec.targetCenterX - 0.5f) * minOf(1f, aspect / ratio) * t.scale *
            (if (t.isMirrored) -1f else 1f) + t.offsetX
        val y = (spec.eyeLineY - 0.5f) * minOf(1f, ratio / aspect) * t.scale + t.offsetY
        return Offset(0.5f, 0.5f) + when (rotation) {
            1 -> Offset(-y, x)
            2 -> Offset(-x, -y)
            3 -> Offset(y, -x)
            else -> Offset(x, y)
        }
    }

    // Face-Weighted AE/AF Metering when pose changes
    LaunchedEffect(boundCamera, previewViewRef, uiState.selectedPoseId, turns, uiState.aspectRatio) {
        if (uiState.activePose == null) return@LaunchedEffect
        delay(260L)
        val eye = meteringTarget()
        CameraImagingEngine.triggerWeightedMetering(
            camera = boundCamera,
            previewView = previewViewRef,
            xNormalized = eye.x,
            yNormalized = eye.y,
            autoCancelSeconds = 6L
        )
    }

    // Handle ViewModel events (Haptics + Safe Capture Pipeline)
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CameraEvent.Haptic -> performPrecisionHaptic(context, composeHaptics, event.cue)
                is CameraEvent.TriggerCapture -> {
                    val ic = imageCaptureRef
                    if (ic == null) {
                        viewModel.onCaptureCompleted(com.example.camera.CaptureResult(null))
                    } else {
                        scope.launch {
                            try {
                                val st = viewModel.uiState.value
                                if (st.flashMode == FlashModeOption.ON || st.flashMode == FlashModeOption.AUTO) {
                                    val eye = meteringTarget()
                                    CameraImagingEngine.triggerWeightedMetering(
                                        camera = boundCamera,
                                        previewView = previewViewRef,
                                        xNormalized = eye.x,
                                        yNormalized = eye.y,
                                        autoCancelSeconds = 4L
                                    )
                                    delay(110L)
                                }

                                if (st.isFrontCamera && st.flashMode == FlashModeOption.SCREEN_FILL) {
                                    frontFillBurstPeak = true
                                    delay(90L)
                                }

                                val isKinetic = st.activePose?.isKineticBurst == true
                                val (capturedBmp, framesCount) = if (isKinetic) {
                                    PhotoCapturePipeline.captureCandidBurstAndSelectBest(
                                        imageCapture = ic,
                                        executor = captureExecutor,
                                        mirrorHorizontally = st.isFrontCamera,
                                        frameCount = 3
                                    )
                                } else {
                                    PhotoCapturePipeline.captureSingleFrame(
                                        imageCapture = ic,
                                        executor = captureExecutor,
                                        mirrorHorizontally = st.isFrontCamera
                                    ) to 1
                                }

                                frontFillBurstPeak = false

                                if (capturedBmp != null) {
                                    val result = PhotoCapturePipeline.processAndSaveBitmap(
                                        context = context,
                                        sourceBitmap = capturedBmp,
                                        aspectRatio = st.aspectRatio,
                                        look = st.activeLook,
                                        lookIntensity = st.lookIntensity,
                                        wbWarmthShift = st.wbWarmthShift,
                                        softwareHdrHighlightProtect = st.softwareHdrHighlightProtect,
                                        grainAndHalationEnabled = st.grainHalationEnabled,
                                        dualSaveEnabled = st.dualSaveEnabled,
                                        burstFramesEvaluated = framesCount
                                    )
                                    viewModel.onCaptureCompleted(result)
                                } else {
                                    viewModel.onCaptureCompleted(com.example.camera.CaptureResult(null))
                                }
                            } catch (_: Throwable) {
                                frontFillBurstPeak = false
                                viewModel.onCaptureCompleted(com.example.camera.CaptureResult(null))
                            }
                        }
                    }
                }
                is CameraEvent.ToastMessage -> Unit
            }
        }
    }

    // Gentle auto-dimming HUD alpha
    val hudAlpha by animateFloatAsState(
        targetValue = if (uiState.isHudDimmed) 0.32f else 1f,
        animationSpec = tween(durationMillis = if (uiState.isHudDimmed) 450 else 120),
        label = "hud_auto_dim"
    )

    val lensSwitchVeilAlpha by animateFloatAsState(
        targetValue = if (uiState.lensSwitchBlurActive) 0.78f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "lens_switch_veil"
    )

    var lookSwipeDragPx by remember { mutableFloatStateOf(0f) }

    val flyingArcProgress = remember { Animatable(0f) }
    LaunchedEffect(uiState.captureFlyingArcNonce) {
        if (uiState.captureFlyingArcNonce > 0) {
            flyingArcProgress.snapTo(0.01f)
            flyingArcProgress.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
            flyingArcProgress.snapTo(0f)
        }
    }

    val isPoseTransformed = uiState.activePose != null && (
        uiState.guideTransform.isMirrored ||
            abs(uiState.guideTransform.scale - 1f) > 0.03f ||
            abs(uiState.guideTransform.offsetX) > 0.02f ||
            abs(uiState.guideTransform.offsetY) > 0.02f
        )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val isExpandedWidth = maxWidth >= 600.dp

        if (!hasCameraPermission) {
            CameraPermissionPrompt(
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onOpenSettings = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                }
            )
        } else {
            // Give CameraX the actual crop window. Filling the entire tall
            // screen and adding a second crop would zoom the preview twice.
            val frame = computeAspectFrame(Size(maxWidth.value, maxHeight.value), uiState.aspectRatio.ratio)
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.PERFORMANCE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            previewViewRef = this
                        }
                    },
                    modifier = Modifier.offset(frame.left.dp, frame.top.dp).size(frame.width.dp, frame.height.dp)
                )

                if (lensSwitchVeilAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBlack.copy(alpha = lensSwitchVeilAlpha))
                    )
                }

                // Pure GPU-blended live Editorial Look & WB Warmth preview scrim
                if (!uiState.isHoldingRawCompare) {
                    val look = uiState.activeLook
                    if (look.id != "true_neutral") {
                        if (look.tintOverlayColor != Color.Transparent) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        look.tintOverlayColor.copy(
                                            alpha = (look.tintOverlayColor.alpha * uiState.lookIntensity * 1.35f).coerceIn(0f, 0.34f)
                                        )
                                    )
                            )
                        }
                        if (look.vignetteStrength > 0.05f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                ObsidianBlack.copy(alpha = look.vignetteStrength * uiState.lookIntensity * 0.48f)
                                            )
                                        )
                                    )
                            )
                        }
                    }
                    if (abs(uiState.wbWarmthShift) > 0.05f) {
                        val wbColor = if (uiState.wbWarmthShift > 0f) Color(0xFFFFB76B) else Color(0xFF7CB4FF)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(wbColor.copy(alpha = (abs(uiState.wbWarmthShift) * 0.14f).coerceIn(0f, 0.16f)))
                        )
                    }
                }
            }

            // 2. Interactive Viewfinder Gesture Layer (Tap-to-Focus, Long-Press Raw Compare, Pinch/Drag Pose)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(frame, uiState.selectedPoseId, uiState.isPoseLibraryOpen, uiState.isToolsTrayOpen, uiState.isLookStripOpen, uiState.isImagingControlsOpen) {
                        detectTapGestures(
                            onTap = { tapOffset ->
                                viewModel.onUserInteraction()
                                if (uiState.isLookStripOpen || uiState.isToolsTrayOpen || uiState.isImagingControlsOpen) {
                                    viewModel.dismissFloatingPanels()
                                } else {
                                    val nx = (tapOffset.x / size.width.coerceAtLeast(1)).coerceIn(0.06f, 0.94f)
                                    val ny = (tapOffset.y / size.height.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                                    CameraImagingEngine.triggerWeightedMetering(
                                        camera = boundCamera,
                                        previewView = previewViewRef,
                                        xNormalized = (tapOffset.x - frame.left.dp.toPx()) / frame.width.dp.toPx(),
                                        yNormalized = (tapOffset.y - frame.top.dp.toPx()) / frame.height.dp.toPx()
                                    )
                                    viewModel.onTapToFocus(nx, ny)
                                }
                            },
                            onPress = {
                                viewModel.onUserInteraction()
                                val holdJob = scope.launch {
                                    delay(450L)
                                    viewModel.setHoldRawCompare(true)
                                }
                                tryAwaitRelease()
                                holdJob.cancel()
                                if (viewModel.uiState.value.isHoldingRawCompare) {
                                    viewModel.setHoldRawCompare(false)
                                }
                            }
                        )
                    }
                    .pointerInput(uiState.selectedPoseId, turns, uiState.aspectRatio) {
                        if (uiState.selectedPoseId != null) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val pixelFrame = computeAspectFrame(
                                    Size(size.width.toFloat(), size.height.toFloat()),
                                    uiState.aspectRatio.ratio
                                )
                                val (dx, dy) = pixelFrame.guidePan(pan, turns)
                                if (abs(zoom - 1f) > 0.004f || abs(dx) > 0.002f || abs(dy) > 0.002f) {
                                    viewModel.updateGuideTransform(zoom, dx, dy)
                                }
                            }
                        }
                    }
            )

            // 3. Upper-Viewfinder Swipe-to-Preview Editorial Looks Zone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 54.dp)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (lookSwipeDragPx > 90f) {
                                    viewModel.stepEditorialLook(-1)
                                } else if (lookSwipeDragPx < -90f) {
                                    viewModel.stepEditorialLook(+1)
                                }
                                lookSwipeDragPx = 0f
                            },
                            onDragCancel = { lookSwipeDragPx = 0f },
                            onHorizontalDrag = { _, dragAmount ->
                                viewModel.onUserInteraction()
                                lookSwipeDragPx += dragAmount
                            }
                        )
                    }
            )

            // Split-Screen Curtain indicator while swiping between editorial looks
            if (abs(lookSwipeDragPx) > 14f) {
                val fraction = (abs(lookSwipeDragPx) / 360f).coerceIn(0f, 1f)
                val curtainFromLeft = lookSwipeDragPx > 0f
                val previewIdx = run {
                    val cur = uiState.looks.indexOfFirst { it.id == uiState.selectedLookId }.coerceAtLeast(0)
                    val delta = if (curtainFromLeft) -1 else 1
                    (cur + delta + uiState.looks.size) % uiState.looks.size
                }
                val incomingLook = uiState.looks[previewIdx]
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .align(if (curtainFromLeft) Alignment.CenterStart else Alignment.CenterEnd)
                            .background(incomingLook.swatchPrimary.copy(alpha = 0.16f))
                    )
                    Surface(
                        color = HudPillScrim,
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, ElectricLime.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 72.dp)
                    ) {
                        Text(
                            text = incomingLook.name.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = CrispOffWhite,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 4. Clean Full-Bleed Vector Pose Guide, Photo Ghost, 3x3 Grid & Minimal Horizon
            ViewfinderGuideOverlay(
                pose = uiState.activePose,
                guideMode = uiState.guideMode,
                transform = uiState.guideTransform,
                aspectRatio = uiState.aspectRatio,
                sensorTelemetry = uiState.sensorTelemetry,
                sceneRadarNonce = uiState.sceneRadarNonce,
                isThermalStandby = uiState.isThermalStandby,
                isDimmed = uiState.isHudDimmed
            )

            // 5. Precision Tap-to-Focus Reticle
            TapFocusReticleOverlay(reticle = uiState.focusReticle)

            // 6. Soft Screen-Fill Light Ring for Front Camera
            if (uiState.isFrontCamera && uiState.flashMode == FlashModeOption.SCREEN_FILL) {
                val fillAlpha = if (frontFillBurstPeak) 0.92f else 0.34f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = if (frontFillBurstPeak) 48.dp else 18.dp,
                            color = Color(0xFFFFF4E0).copy(alpha = fillAlpha)
                        )
                )
            }

            // 7. 60ms Crisp Mechanical Shutter Black-Out Blink
            AnimatedVisibility(
                visible = uiState.shutterFlashActive,
                enter = fadeIn(tween(25)),
                exit = fadeOut(tween(55))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBlack.copy(alpha = 0.85f))
                )
            }

            // 8. Large Ultra-Thin Center Countdown Numerals (when Timer is active)
            AnimatedVisibility(
                visible = uiState.countdownRemaining > 0,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Text(
                    text = uiState.countdownRemaining.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = CrispOffWhite.copy(alpha = 0.88f)
                )
            }

            // 9. Parabolic Arc Captured Photo Flying to Bottom-Left Gallery Thumb
            val arcT = flyingArcProgress.value
            if (arcT > 0.01f && uiState.lastCapturedUri != null) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()
                val startX = widthPx * 0.5f
                val startY = heightPx * 0.45f
                val endX = widthPx * 0.14f
                val endY = heightPx * 0.90f
                val ctrlX = widthPx * 0.22f
                val ctrlY = heightPx * 0.36f
                val inv = 1f - arcT
                val curX = inv * inv * startX + 2 * inv * arcT * ctrlX + arcT * arcT * endX
                val curY = inv * inv * startY + 2 * inv * arcT * ctrlY + arcT * arcT * endY
                val thumbScale = 1.5f * (1f - arcT * 0.65f)

                AsyncImage(
                    model = uiState.lastCapturedUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset { IntOffset((curX - 36).roundToInt(), (curY - 45).roundToInt()) }
                        .size(72.dp, 90.dp)
                        .scale(thumbScale)
                        .alpha(1f - arcT * 0.25f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.2.dp, CrispOffWhite, RoundedCornerShape(10.dp))
                )
            }

            // 10. TOP HUD: Minimal Single-Row Bar + Top Pro Mode Panel + Optional Toast / Quick EV / Collapsible Tips
            val isProModeCustomized = uiState.hdrMode != HdrModeOption.OFF ||
                uiState.isWbLocked ||
                abs(uiState.evCompensationStops) > 0.05f ||
                abs(uiState.wbWarmthShift) > 0.05f

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .widthIn(max = if (isExpandedWidth) 600.dp else 1000.dp)
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MinimalTopBar(
                    flashMode = uiState.flashMode,
                    aspectRatio = uiState.aspectRatio,
                    activeZoomRatio = uiState.activeZoomRatio,
                    timerOption = uiState.timerOption,
                    activeLook = uiState.activeLook,
                    isToolsTrayOpen = uiState.isToolsTrayOpen,
                    isImagingControlsOpen = uiState.isImagingControlsOpen,
                    isProModeActive = isProModeCustomized,
                    isLookStripOpen = uiState.isLookStripOpen,
                    hudAlpha = hudAlpha,
                    onCycleFlash = viewModel::cycleFlashMode,
                    onToggleProMode = { viewModel.setImagingControlsOpen(!uiState.isImagingControlsOpen) },
                    onToggleToolsTray = { viewModel.setToolsTrayOpen(!uiState.isToolsTrayOpen) },
                    onToggleLookStrip = { viewModel.setLookStripOpen(!uiState.isLookStripOpen) },
                    onOpenPoseLibrary = { viewModel.setPoseLibraryOpen(true) }
                )

                // Pro Mode Drawer anchored cleanly ABOVE right underneath the Top Bar
                ProImagingControlPanel(
                    visible = uiState.isImagingControlsOpen,
                    hdrMode = uiState.hdrMode,
                    isVendorHdrActive = uiState.isVendorHdrActive,
                    wbPreset = uiState.wbPreset,
                    wbWarmthShift = uiState.wbWarmthShift,
                    isWbLocked = uiState.isWbLocked,
                    evStops = uiState.evCompensationStops,
                    onSelectHdr = viewModel::setHdrMode,
                    onSelectWbPreset = viewModel::selectWbPreset,
                    onWbWarmthChange = viewModel::updateWbWarmthShift,
                    onToggleWbLock = viewModel::toggleWbLock,
                    onEvChange = viewModel::updateEvCompensation,
                    onReset = viewModel::resetImagingControls,
                    onClose = { viewModel.setImagingControlsOpen(false) },
                    modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                )

                // Contextual Reset Pose pill (only when pose is moved/scaled/flipped and Pro tray is closed)
                AnimatedVisibility(
                    visible = isPoseTransformed && !uiState.isImagingControlsOpen,
                    enter = fadeIn(tween(140)),
                    exit = fadeOut(tween(140))
                ) {
                    Surface(
                        onClick = viewModel::resetGuideTransform,
                        color = HudPillScrim,
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, SignalAmber.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .testTag("top_reset_pose_button")
                    ) {
                        Text(
                            text = "Reset pose",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalAmber,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                val topBadgeText = when {
                    uiState.isHoldingRawCompare -> stringResource(R.string.label_holding_raw)
                    uiState.isBurstCapturing -> stringResource(R.string.label_burst_capturing)
                    uiState.lookBannerName != null -> uiState.lookBannerName!!.uppercase()
                    uiState.statusToast != null -> uiState.statusToast
                    else -> null
                }

                AnimatedVisibility(
                    visible = topBadgeText != null && !uiState.isImagingControlsOpen,
                    enter = fadeIn(tween(140)),
                    exit = fadeOut(tween(180))
                ) {
                    Surface(
                        color = HudPillScrim,
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, HudBorderSubtle),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = topBadgeText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispOffWhite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

                // Inline Tap-to-Focus Quick EV Slider
                QuickEvSliderPill(
                    visible = uiState.showQuickEvSlider && !uiState.isImagingControlsOpen,
                    evStops = uiState.evCompensationStops,
                    onEvChange = viewModel::updateEvCompensation,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // Optional Collapsible Coaching Pill & Active Shot List Indicator
                if ((uiState.coachingEnabled || uiState.activeShotList != null) &&
                    !uiState.isLookStripOpen &&
                    !uiState.isImagingControlsOpen &&
                    !uiState.isToolsTrayOpen
                ) {
                    DualCoachingHudPill(
                        pose = uiState.activePose,
                        coachingEnabled = uiState.coachingEnabled,
                        activeShotList = uiState.activeShotList,
                        activeShotListIndex = uiState.activeShotListIndex,
                        hudAlpha = hudAlpha,
                        onDismissCoaching = viewModel::toggleCoaching,
                        onExitShotList = viewModel::exitShotList,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // 11. CLEAN BOTTOM CONTROL DECK (3 focused rows — no sidebar, no category clutter!)
            val anyBottomTrayOpen = uiState.isToolsTrayOpen || uiState.isLookStripOpen
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = if (isExpandedWidth) 600.dp else 1000.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ObsidianBlack.copy(alpha = 0.70f),
                                ObsidianBlack.copy(alpha = 0.94f)
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(top = 12.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Mutually exclusive bottom expandable trays
                CameraToolsTray(
                    visible = uiState.isToolsTrayOpen,
                    aspectRatio = uiState.aspectRatio,
                    activeZoomRatio = uiState.activeZoomRatio,
                    timerOption = uiState.timerOption,
                    coachingEnabled = uiState.coachingEnabled,
                    hasActiveShotList = uiState.activeShotList != null,
                    isSceneMatchActive = uiState.isSceneMatchActive,
                    onSelectAspectRatio = viewModel::setAspectRatio,
                    onSelectZoom = viewModel::setZoomRatio,
                    onSelectTimer = viewModel::setTimerOption,
                    onToggleCoaching = viewModel::toggleCoaching,
                    onOpenShotLists = { viewModel.setShotListSheetOpen(true) },
                    onTriggerSceneMatch = {
                        viewModel.setToolsTrayOpen(false)
                        viewModel.triggerSceneAutoMatch()
                    }
                )

                EditorialLookStripPanel(
                    visible = uiState.isLookStripOpen,
                    looks = uiState.looks,
                    selectedLookId = uiState.selectedLookId,
                    intensity = uiState.lookIntensity,
                    autoMatchLook = uiState.autoMatchLook,
                    grainHalationEnabled = uiState.grainHalationEnabled,
                    dualSaveEnabled = uiState.dualSaveEnabled,
                    onSelectLook = { viewModel.selectLook(it, showBanner = false) },
                    onIntensityChange = viewModel::updateLookIntensity,
                    onToggleAutoMatch = viewModel::toggleAutoMatchLook,
                    onToggleGrainHalation = viewModel::toggleGrainAndHalation,
                    onToggleDualSave = viewModel::toggleDualSave
                )

                // Row 1: Compact Active Pose Pill + Outline/Photo + Flip + Slim Opacity Slider
                InlinePoseOpacityBar(
                    visible = uiState.activePose != null && !anyBottomTrayOpen,
                    activePose = uiState.activePose,
                    transform = uiState.guideTransform,
                    guideMode = uiState.guideMode,
                    hudAlpha = hudAlpha,
                    onOpacityChange = viewModel::updateGuideOpacity,
                    onToggleGuideMode = viewModel::toggleGuideMode,
                    onToggleMirror = viewModel::toggleMirrorPose,
                    onOpenPoseLibrary = { viewModel.setPoseLibraryOpen(true) }
                )

                // Row 2: Clean Sample-Photo Pose Scrubber
                FilmstripPoseScrubber(
                    poses = uiState.carouselPoses,
                    selectedPoseId = uiState.selectedPoseId,
                    guideMode = uiState.guideMode,
                    isSceneMatchActive = uiState.isSceneMatchActive,
                    detectedScene = uiState.sceneSnapshot.detectedScene,
                    hudAlpha = hudAlpha,
                    onSelectPose = { viewModel.selectPose(it, fromUserScrub = true) },
                    onTriggerSceneMatch = viewModel::triggerSceneAutoMatch
                )

                // Row 3: Symmetric Primary Action Row (Gallery | Manual Shutter | Flip Camera)
                PrimaryShutterActionRow(
                    lastCapturedUri = uiState.lastCapturedUri,
                    capturePopNonce = uiState.captureFlyingArcNonce,
                    countdownRemaining = uiState.countdownRemaining,
                    timerTotalSeconds = uiState.timerOption.seconds,
                    isCapturing = uiState.isCapturing,
                    onOpenGallery = { openNativeGallery(context, uiState.lastCapturedUri) },
                    onShutterClick = { viewModel.requestCapture(bypassTimer = false) },
                    onFlipCamera = viewModel::flipCameraLens
                )
            }

            if (cameraUnavailable) {
                Surface(
                    color = HudPillScrim,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, SignalAmber),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp)
                ) {
                    Text(
                        text = stringResource(R.string.camera_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispOffWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // 12. Pose Library Drawer Overlay (All 56 unique-photo poses, categories, search, favorites, import)
            PoseLibraryDrawerOverlay(
                visible = uiState.isPoseLibraryOpen,
                allPoses = uiState.allPoses,
                selectedPoseId = uiState.selectedPoseId,
                favoritePoseIds = uiState.favoritePoseIds,
                recentPoseIds = uiState.recentPoseIds,
                isExtractingCustomPose = uiState.isExtractingCustomPose,
                onSelectPose = { viewModel.selectPose(it, fromUserScrub = true) },
                onToggleFavorite = viewModel::toggleFavoritePose,
                onLaunchReferencePicker = {
                    referencePhotoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onOpenShotLists = {
                    viewModel.setPoseLibraryOpen(false)
                    viewModel.setShotListSheetOpen(true)
                },
                onDismiss = { viewModel.setPoseLibraryOpen(false) }
            )

            // 13. Mini-Session Shot Lists Sheet Overlay
            ShotListSheetOverlay(
                visible = uiState.isShotListSheetOpen,
                shotLists = uiState.shotLists,
                allPoses = uiState.allPoses,
                activePackId = uiState.activeShotList?.id,
                favoritePoseIds = uiState.favoritePoseIds,
                onStartPack = viewModel::startShotList,
                onCreateCustomPack = viewModel::createCustomShotList,
                onDismiss = { viewModel.setShotListSheetOpen(false) }
            )
        }
    }
}

@Composable
private fun CameraPermissionPrompt(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianElevated,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(0.8.dp, HudBorderSubtle),
            modifier = Modifier.widthIn(max = 400.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = ElectricLime.copy(alpha = 0.14f),
                    shape = CircleShape,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = ElectricLime,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.camera_permission_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrispOffWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.camera_permission_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGrayPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricLime,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("grant_camera_permission_button")
                ) {
                    Text(
                        text = stringResource(R.string.camera_permission_grant),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    border = BorderStroke(0.8.dp, HudBorderSubtle),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = stringResource(R.string.camera_permission_settings),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmGrayPrimary
                    )
                }
            }
        }
    }
}

private fun mapCameraXFlashMode(option: FlashModeOption, isFront: Boolean): Int {
    if (isFront) return ImageCapture.FLASH_MODE_OFF
    return when (option) {
        FlashModeOption.ON -> ImageCapture.FLASH_MODE_ON
        FlashModeOption.AUTO -> ImageCapture.FLASH_MODE_AUTO
        FlashModeOption.OFF, FlashModeOption.TORCH, FlashModeOption.SCREEN_FILL -> ImageCapture.FLASH_MODE_OFF
    }
}

private fun openNativeGallery(context: Context, lastUri: Uri?) {
    val intent = if (lastUri != null) {
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(lastUri, "image/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    } else {
        Intent(Intent.ACTION_VIEW, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    }
    try {
        context.startActivity(intent)
    } catch (_: Throwable) {
    }
}

@SuppressLint("MissingPermission")
private fun performPrecisionHaptic(
    context: Context,
    composeHaptics: androidx.compose.ui.hapticfeedback.HapticFeedback,
    cue: HapticCue
) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator != null && vibrator.hasVibrator() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = when (cue) {
                HapticCue.POSE_DETENT -> VibrationEffect.createOneShot(10L, 65)
                HapticCue.HORIZON_LEVEL -> VibrationEffect.createOneShot(14L, 90)
                HapticCue.ALIGNMENT_LOCK -> VibrationEffect.createWaveform(longArrayOf(0, 18, 35, 22), intArrayOf(0, 140, 0, 210), -1)
                HapticCue.SHUTTER_RELEASE -> VibrationEffect.createOneShot(24L, 185)
                HapticCue.LIGHT_TICK -> VibrationEffect.createOneShot(8L, 50)
            }
            vibrator.vibrate(effect)
            return
        }
    } catch (_: Throwable) {
    }
    composeHaptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
}
