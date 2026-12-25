package com.example.ui.camera

import android.app.Application
import android.net.Uri
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.camera.CaptureResult
import com.example.camera.HorizonSensorTracker
import com.example.camera.OnDeviceGeometryVisionAnalyzer
import com.example.camera.PhotoCapturePipeline
import com.example.camera.SceneVisionAnalyzer
import com.example.data.PoseCatalog
import com.example.data.PreferencesRepository
import com.example.model.AspectRatioMode
import com.example.model.EditorialLook
import com.example.model.EditorialLookCatalog
import com.example.model.FlashModeOption
import com.example.model.FocusReticleState
import com.example.model.GuideMode
import com.example.model.GuideTransform
import com.example.model.HdrModeOption
import com.example.model.LensHint
import com.example.model.PoseCategory
import com.example.model.PoseItem
import com.example.model.SceneAnalysisSnapshot
import com.example.model.SceneEnvironment
import com.example.model.SensorTelemetry
import com.example.model.ShotListPack
import com.example.model.TimerOption
import com.example.model.WhiteBalancePreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class HapticCue {
    POSE_DETENT,
    HORIZON_LEVEL,
    ALIGNMENT_LOCK,
    SHUTTER_RELEASE,
    LIGHT_TICK
}

sealed interface CameraEvent {
    data object TriggerCapture : CameraEvent
    data class Haptic(val cue: HapticCue) : CameraEvent
    data class ToastMessage(val text: String) : CameraEvent
}

data class CameraUiState(
    val allPoses: List<PoseItem> = PoseCatalog.poses,
    val selectedPoseId: String? = "pose_02", // null = Clean Mode
    val selectedCategory: PoseCategory? = null, // null when Auto-Match or All active
    val isSceneMatchActive: Boolean = false,
    val sceneRadarNonce: Int = 0,
    val isSceneScanning: Boolean = false,

    // Guide & Framing Controls
    val guideMode: GuideMode = GuideMode.WIREFRAME,
    val guideTransform: GuideTransform = GuideTransform(),
    val aspectRatio: AspectRatioMode = AspectRatioMode.PORTRAIT_4_5,
    val flashMode: FlashModeOption = FlashModeOption.OFF,
    val timerOption: TimerOption = TimerOption.OFF,
    val isFrontCamera: Boolean = false,
    val activeZoomRatio: Float = 1.0f,
    val coachingEnabled: Boolean = false,

    // Editorial Look Engine
    val looks: List<EditorialLook> = EditorialLookCatalog.looks,
    val selectedLookId: String = EditorialLookCatalog.NATURAL_COLOR,
    val lookIntensity: Float = 0.85f,
    val autoMatchLook: Boolean = false,
    val grainHalationEnabled: Boolean = false,
    val dualSaveEnabled: Boolean = false,
    val isHoldingRawCompare: Boolean = false,
    val lookBannerName: String? = null,

    // Real-Time Vision & Hardware Telemetry
    val sceneSnapshot: SceneAnalysisSnapshot = SceneAnalysisSnapshot(),
    val sensorTelemetry: SensorTelemetry = SensorTelemetry(),

    // Capture & Motion State
    val countdownRemaining: Int = 0,
    val isCapturing: Boolean = false,
    val isBurstCapturing: Boolean = false,
    val shutterFlashActive: Boolean = false,
    val lensSwitchBlurActive: Boolean = false,
    val lastCapturedUri: Uri? = null,
    val captureFlyingArcNonce: Int = 0,
    val statusToast: String? = null,

    // Pro Imaging Engine (HDR, WB, EV, Focus Metering)
    val hdrMode: HdrModeOption = HdrModeOption.AUTO,
    val isVendorHdrActive: Boolean = false,
    val wbPreset: WhiteBalancePreset = WhiteBalancePreset.AUTO,
    val wbWarmthShift: Float = 0f, // -1f..+1f fine Kelvin trim
    val isWbLocked: Boolean = false,
    val evCompensationStops: Float = 0f, // -2.0..+2.0 stops
    val focusReticle: FocusReticleState? = null,
    val showQuickEvSlider: Boolean = false,

    // Panels & Sheets (mutually exclusive trays for clean HUD)
    val isPoseLibraryOpen: Boolean = false,
    val isLookStripOpen: Boolean = false,
    val isToolsTrayOpen: Boolean = false,
    val isImagingControlsOpen: Boolean = false,
    val isShotListSheetOpen: Boolean = false,
    val isExtractingCustomPose: Boolean = false,

    // Mini-Session Shot Lists
    val shotLists: List<ShotListPack> = PoseCatalog.defaultShotLists,
    val activeShotList: ShotListPack? = null,
    val activeShotListIndex: Int = 0,

    // Bookmarks & Recents
    val favoritePoseIds: Set<String> = emptySet(),
    val recentPoseIds: List<String> = emptyList(),

    // Auto-Dimming HUD & Thermal Standby Guard
    val isHudDimmed: Boolean = false,
    val isThermalStandby: Boolean = false
) {
    val activePose: PoseItem?
        get() = selectedPoseId?.let { id -> allPoses.firstOrNull { it.id == id } }

    val activeLook: EditorialLook
        get() = EditorialLookCatalog.byId(selectedLookId)

    val isTorchActive: Boolean
        get() = flashMode == FlashModeOption.TORCH && !isFrontCamera

    val softwareHdrHighlightProtect: Boolean
        get() = !isVendorHdrActive && (
            hdrMode == HdrModeOption.ON ||
                (hdrMode == HdrModeOption.AUTO && sceneSnapshot.lightingAdvice?.contains("backlight", ignoreCase = true) == true)
            )

    val carouselPoses: List<PoseItem>
        get() = when {
            activeShotList != null -> activeShotList.poseIds.mapNotNull { id -> allPoses.firstOrNull { it.id == id } }
            isSceneMatchActive && sceneSnapshot.recommendedPoseIds.isNotEmpty() ->
                sceneSnapshot.recommendedPoseIds.mapNotNull { id -> allPoses.firstOrNull { it.id == id } }
            selectedCategory != null -> allPoses.filter { it.category == selectedCategory }
            else -> PoseCatalog.featuredOrderedPoses(allPoses)
        }

    val suggestedPoseLook: EditorialLook?
        get() {
            val pose = activePose ?: return null
            if (pose.recommendedLookId == selectedLookId) return null
            return EditorialLookCatalog.byId(pose.recommendedLookId)
        }
}

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application)
    val horizonTracker = HorizonSensorTracker(application)

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CameraEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<CameraEvent> = _events.asSharedFlow()

    private var lastInteractionElapsedMs: Long = SystemClock.elapsedRealtime()
    private var wasLevelPreviously: Boolean = false
    private var countdownJob: Job? = null
    private var lookBannerJob: Job? = null
    private var toastJob: Job? = null
    private var focusReticleJob: Job? = null

    val visionAnalyzer: SceneVisionAnalyzer = OnDeviceGeometryVisionAnalyzer { snapshot ->
        handleVisionSnapshot(snapshot)
    }

    init {
        observePersistedSettings()
        observeSensorTelemetry()
        startIdleAndThermalMonitor()
    }

    private fun observePersistedSettings() {
        viewModelScope.launch {
            repo.settingsFlow.collect { saved ->
                val mergedPoses = saved.customPoses + PoseCatalog.poses
                val mergedPacks = saved.customShotLists + PoseCatalog.defaultShotLists
                _uiState.update { state ->
                    val resolvedPoseId = when {
                        saved.lastPoseId == null -> state.selectedPoseId
                        saved.lastPoseId.isEmpty() -> null
                        mergedPoses.any { it.id == saved.lastPoseId } -> saved.lastPoseId
                        else -> "pose_01"
                    }
                    state.copy(
                        allPoses = mergedPoses,
                        selectedPoseId = resolvedPoseId,
                        favoritePoseIds = saved.favoritePoseIds,
                        recentPoseIds = saved.recentPoseIds,
                        aspectRatio = saved.aspectRatio,
                        guideMode = saved.guideMode,
                        coachingEnabled = saved.coachingEnabled,
                        selectedLookId = saved.selectedLookId,
                        lookIntensity = saved.lookIntensity,
                        autoMatchLook = saved.autoMatchLook,
                        grainHalationEnabled = saved.grainHalationEnabled,
                        dualSaveEnabled = saved.dualSaveEnabled,
                        shotLists = mergedPacks
                    )
                }
                pushVisionContext()
            }
        }
    }

    private fun observeSensorTelemetry() {
        viewModelScope.launch {
            horizonTracker.telemetry.collect { telemetry ->
                if (telemetry.isLevel && !wasLevelPreviously) {
                    _events.tryEmit(CameraEvent.Haptic(HapticCue.HORIZON_LEVEL))
                }
                wasLevelPreviously = telemetry.isLevel

                _uiState.update { state ->
                    val thermalStandby = telemetry.isPointedAtGround || state.isThermalStandby &&
                        (SystemClock.elapsedRealtime() - lastInteractionElapsedMs > 20_000L)
                    state.copy(
                        sensorTelemetry = telemetry,
                        isThermalStandby = thermalStandby
                    )
                }
                pushVisionContext()
            }
        }
    }

    private fun startIdleAndThermalMonitor() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val now = SystemClock.elapsedRealtime()
                val idleMs = now - lastInteractionElapsedMs
                val st = _uiState.value
                val anyOverlayOpen = st.isPoseLibraryOpen || st.isLookStripOpen ||
                    st.isToolsTrayOpen || st.isImagingControlsOpen || st.isShotListSheetOpen ||
                    st.showQuickEvSlider || st.countdownRemaining > 0

                val shouldDim = !anyOverlayOpen && idleMs >= 3200L
                val shouldStandby = !anyOverlayOpen && (idleMs >= 20_000L || st.sensorTelemetry.isPointedAtGround)

                if (st.isHudDimmed != shouldDim || st.isThermalStandby != shouldStandby) {
                    _uiState.update { it.copy(isHudDimmed = shouldDim, isThermalStandby = shouldStandby) }
                    pushVisionContext()
                }
            }
        }
    }

    fun onUserInteraction() {
        lastInteractionElapsedMs = SystemClock.elapsedRealtime()
        val st = _uiState.value
        if (st.isHudDimmed || st.isThermalStandby) {
            _uiState.update { it.copy(isHudDimmed = false, isThermalStandby = false) }
            pushVisionContext()
        }
    }

    private fun pushVisionContext() {
        val st = _uiState.value
        visionAnalyzer.updateContext(
            activePose = st.activePose,
            transform = st.guideTransform,
            allPoses = st.allPoses,
            sensorTelemetry = st.sensorTelemetry,
            isStandbyOrDownward = st.isThermalStandby || st.isPoseLibraryOpen,
            isFrontCamera = st.isFrontCamera
        )
    }

    private fun handleVisionSnapshot(snapshot: SceneAnalysisSnapshot) {
        val prev = _uiState.value.sceneSnapshot
        val changed = prev.detectedScene != snapshot.detectedScene ||
            prev.lightingAdvice != snapshot.lightingAdvice ||
            prev.isLowLight != snapshot.isLowLight ||
            _uiState.value.isSceneScanning
        if (!changed) return

        _uiState.update {
            it.copy(
                sceneSnapshot = snapshot,
                isSceneScanning = false
            )
        }
    }

    // ---- Pose Selection & Scene Matching ----

    fun selectPose(poseId: String?, fromUserScrub: Boolean = true) {
        onUserInteraction()
        val current = _uiState.value
        if (current.selectedPoseId == poseId) return

        val pose = poseId?.let { id -> current.allPoses.firstOrNull { it.id == id } }
        val nextLookId = if (current.autoMatchLook && pose != null) pose.recommendedLookId else current.selectedLookId

        _uiState.update {
            it.copy(
                selectedPoseId = poseId,
                selectedLookId = nextLookId,
                guideTransform = GuideTransform(opacity = it.guideTransform.opacity),
                isPoseLibraryOpen = false
            )
        }
        pushVisionContext()

        if (fromUserScrub) {
            _events.tryEmit(CameraEvent.Haptic(HapticCue.POSE_DETENT))
        }
        viewModelScope.launch {
            repo.saveLastPoseId(poseId)
            if (poseId != null) repo.recordRecentPose(poseId)
            if (nextLookId != current.selectedLookId) {
                repo.updateCameraSetting(selectedLookId = nextLookId)
                showLookBanner(EditorialLookCatalog.byId(nextLookId).name)
            }
        }
    }

    fun selectCategory(category: PoseCategory?) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update {
            it.copy(
                selectedCategory = category,
                isSceneMatchActive = false,
                activeShotList = null
            )
        }
    }

    fun triggerSceneAutoMatch() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { state ->
            val currentRecs = state.sceneSnapshot.recommendedPoseIds
            val firstRecommended = currentRecs.firstOrNull()
                ?: PoseCatalog.matchPosesForScene(state.sceneSnapshot.detectedScene, state.allPoses).firstOrNull()?.id
            state.copy(
                isSceneMatchActive = true,
                selectedCategory = null,
                activeShotList = null,
                isSceneScanning = true,
                sceneRadarNonce = state.sceneRadarNonce + 1,
                selectedPoseId = firstRecommended ?: state.selectedPoseId
            )
        }
        visionAnalyzer.triggerImmediateSceneScan()
        pushVisionContext()
    }

    fun toggleFavoritePose(poseId: String) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        viewModelScope.launch { repo.toggleFavorite(poseId) }
    }

    // ---- Top Bar & Camera Hardware Controls ----

    fun cycleFlashMode() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { state ->
            val options = if (state.isFrontCamera) {
                listOf(FlashModeOption.OFF, FlashModeOption.SCREEN_FILL)
            } else {
                listOf(FlashModeOption.OFF, FlashModeOption.AUTO, FlashModeOption.ON, FlashModeOption.TORCH)
            }
            val nextIdx = (options.indexOf(state.flashMode) + 1) % options.size
            val next = options[nextIdx]
            showStatusToast("Flash: ${next.label}")
            state.copy(flashMode = next)
        }
    }

    // ---- Pro Imaging Controls (HDR, White Balance, EV, Focus Metering) ----

    fun setHdrMode(mode: HdrModeOption) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { it.copy(hdrMode = mode) }
        showStatusToast(mode.label)
    }

    fun cycleHdrMode() {
        val list = HdrModeOption.entries
        val next = list[(list.indexOf(_uiState.value.hdrMode) + 1) % list.size]
        setHdrMode(next)
    }

    fun updateHardwareCapabilities(vendorHdrActive: Boolean) {
        _uiState.update {
            it.copy(isVendorHdrActive = vendorHdrActive)
        }
    }

    fun selectWbPreset(preset: WhiteBalancePreset) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { it.copy(wbPreset = preset) }
    }

    fun updateWbWarmthShift(shift: Float) {
        onUserInteraction()
        _uiState.update { it.copy(wbWarmthShift = shift.coerceIn(-1f, 1f)) }
    }

    fun toggleWbLock() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        val next = !_uiState.value.isWbLocked
        _uiState.update { it.copy(isWbLocked = next) }
        showStatusToast(if (next) "WB Locked for consistent shoot" else "AWB Tracking")
    }

    fun updateEvCompensation(stops: Float) {
        onUserInteraction()
        _uiState.update { it.copy(evCompensationStops = stops.coerceIn(-2.0f, 2.0f)) }
    }

    fun resetImagingControls() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update {
            it.copy(
                wbPreset = WhiteBalancePreset.AUTO,
                wbWarmthShift = 0f,
                isWbLocked = false,
                evCompensationStops = 0f
            )
        }
    }

    fun onTapToFocus(xNorm: Float, yNorm: Float) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        focusReticleJob?.cancel()
        _uiState.update { state ->
            state.copy(
                focusReticle = FocusReticleState(
                    xNormalized = xNorm.coerceIn(0.06f, 0.94f),
                    yNormalized = yNorm.coerceIn(0.08f, 0.92f),
                    isFaceAutoWeighted = false,
                    nonce = (state.focusReticle?.nonce ?: 0) + 1
                ),
                showQuickEvSlider = true,
                isLookStripOpen = false,
                isToolsTrayOpen = false,
                isImagingControlsOpen = false
            )
        }
        focusReticleJob = viewModelScope.launch {
            delay(3200L)
            _uiState.update { it.copy(focusReticle = null, showQuickEvSlider = false) }
        }
    }

    fun setImagingControlsOpen(open: Boolean) {
        onUserInteraction()
        _uiState.update {
            it.copy(
                isImagingControlsOpen = open,
                isLookStripOpen = if (open) false else it.isLookStripOpen,
                isToolsTrayOpen = if (open) false else it.isToolsTrayOpen,
                showQuickEvSlider = if (open) false else it.showQuickEvSlider
            )
        }
    }

    fun cycleAspectRatio() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        val modes = AspectRatioMode.entries
        val next = modes[(modes.indexOf(_uiState.value.aspectRatio) + 1) % modes.size]
        _uiState.update { it.copy(aspectRatio = next) }
        viewModelScope.launch { repo.updateCameraSetting(aspectRatio = next) }
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { it.copy(aspectRatio = mode) }
        viewModelScope.launch { repo.updateCameraSetting(aspectRatio = mode) }
    }

    fun toggleCoaching() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        val next = !_uiState.value.coachingEnabled
        _uiState.update { it.copy(coachingEnabled = next) }
        viewModelScope.launch { repo.updateCameraSetting(coachingEnabled = next) }
    }

    fun setTimerOption(option: TimerOption) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { it.copy(timerOption = option) }
    }

    fun cycleTimer() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        val opts = TimerOption.entries
        val next = opts[(opts.indexOf(_uiState.value.timerOption) + 1) % opts.size]
        _uiState.update { it.copy(timerOption = next) }
    }

    fun setZoomRatio(zoom: Float) {
        onUserInteraction()
        _uiState.update { it.copy(activeZoomRatio = zoom.coerceIn(0.5f, 4.0f)) }
    }

    fun applyPoseLensHint(hint: LensHint) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { it.copy(activeZoomRatio = hint.targetZoomRatio) }
    }

    fun flipCameraLens() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        viewModelScope.launch {
            _uiState.update { state ->
                val nextFront = !state.isFrontCamera
                val nextFlash = if (nextFront && (state.flashMode == FlashModeOption.ON || state.flashMode == FlashModeOption.TORCH)) {
                    FlashModeOption.SCREEN_FILL
                } else if (!nextFront && state.flashMode == FlashModeOption.SCREEN_FILL) {
                    FlashModeOption.OFF
                } else state.flashMode
                state.copy(
                    lensSwitchBlurActive = true,
                    isFrontCamera = nextFront,
                    flashMode = nextFlash,
                    activeZoomRatio = 1.0f
                )
            }
            pushVisionContext()
            delay(260L)
            _uiState.update { it.copy(lensSwitchBlurActive = false) }
        }
    }

    // ---- Dual-Mode Visual Guides & Transforms ----

    fun toggleGuideMode() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        val next = if (_uiState.value.guideMode == GuideMode.WIREFRAME) GuideMode.GHOST else GuideMode.WIREFRAME
        _uiState.update { it.copy(guideMode = next) }
        viewModelScope.launch { repo.updateCameraSetting(guideMode = next) }
    }

    fun toggleMirrorPose() {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
        _uiState.update { state ->
            state.copy(guideTransform = state.guideTransform.copy(isMirrored = !state.guideTransform.isMirrored))
        }
        pushVisionContext()
    }

    fun updateGuideOpacity(opacity: Float) {
        onUserInteraction()
        _uiState.update { state ->
            state.copy(guideTransform = state.guideTransform.copy(opacity = opacity.coerceIn(0.10f, 0.80f)))
        }
    }

    fun updateGuideTransform(scaleDelta: Float, dxNormalized: Float, dyNormalized: Float) {
        onUserInteraction()
        _uiState.update { state ->
            val cur = state.guideTransform
            state.copy(
                guideTransform = cur.copy(
                    scale = (cur.scale * scaleDelta).coerceIn(0.65f, 1.65f),
                    offsetX = (cur.offsetX + dxNormalized).coerceIn(-0.32f, 0.32f),
                    offsetY = (cur.offsetY + dyNormalized).coerceIn(-0.30f, 0.30f)
                )
            )
        }
        pushVisionContext()
    }

    fun resetGuideTransform() {
        onUserInteraction()
        _uiState.update { state ->
            state.copy(guideTransform = GuideTransform(opacity = state.guideTransform.opacity))
        }
        pushVisionContext()
    }

    // ---- Editorial Filter & Smart Look Engine ----

    fun selectLook(lookId: String, showBanner: Boolean = true) {
        onUserInteraction()
        _events.tryEmit(CameraEvent.Haptic(HapticCue.POSE_DETENT))
        val look = EditorialLookCatalog.byId(lookId)
        _uiState.update { it.copy(selectedLookId = look.id) }
        if (showBanner) showLookBanner(look.name)
        viewModelScope.launch { repo.updateCameraSetting(selectedLookId = look.id) }
    }

    fun stepEditorialLook(direction: Int) {
        val list = _uiState.value.looks
        val curIdx = list.indexOfFirst { it.id == _uiState.value.selectedLookId }.coerceAtLeast(0)
        val nextIdx = (curIdx + direction + list.size) % list.size
        selectLook(list[nextIdx].id, showBanner = true)
    }

    fun updateLookIntensity(intensity: Float) {
        onUserInteraction()
        val clamped = intensity.coerceIn(0f, 1f)
        _uiState.update { it.copy(lookIntensity = clamped) }
        viewModelScope.launch { repo.updateCameraSetting(lookIntensity = clamped) }
    }

    fun toggleAutoMatchLook() {
        onUserInteraction()
        val next = !_uiState.value.autoMatchLook
        val poseLook = _uiState.value.activePose?.recommendedLookId
        _uiState.update {
            it.copy(
                autoMatchLook = next,
                selectedLookId = if (next && poseLook != null) poseLook else it.selectedLookId
            )
        }
        viewModelScope.launch {
            repo.updateCameraSetting(
                autoMatchLook = next,
                selectedLookId = if (next && poseLook != null) poseLook else null
            )
        }
    }

    fun toggleGrainAndHalation() {
        onUserInteraction()
        val next = !_uiState.value.grainHalationEnabled
        _uiState.update { it.copy(grainHalationEnabled = next) }
        viewModelScope.launch { repo.updateCameraSetting(grainHalationEnabled = next) }
    }

    fun toggleDualSave() {
        onUserInteraction()
        val next = !_uiState.value.dualSaveEnabled
        _uiState.update { it.copy(dualSaveEnabled = next) }
        viewModelScope.launch { repo.updateCameraSetting(dualSaveEnabled = next) }
    }

    fun setHoldRawCompare(holding: Boolean) {
        if (holding) onUserInteraction()
        _uiState.update { it.copy(isHoldingRawCompare = holding) }
    }

    private fun showLookBanner(name: String) {
        lookBannerJob?.cancel()
        _uiState.update { it.copy(lookBannerName = name) }
        lookBannerJob = viewModelScope.launch {
            delay(1300L)
            _uiState.update { it.copy(lookBannerName = null) }
        }
    }

    // ---- Drawers & Sheets ----

    fun setPoseLibraryOpen(open: Boolean) {
        onUserInteraction()
        _uiState.update {
            it.copy(
                isPoseLibraryOpen = open,
                isLookStripOpen = if (open) false else it.isLookStripOpen,
                isToolsTrayOpen = if (open) false else it.isToolsTrayOpen,
                isImagingControlsOpen = if (open) false else it.isImagingControlsOpen,
                isShotListSheetOpen = if (open) false else it.isShotListSheetOpen
            )
        }
        pushVisionContext()
    }

    fun setLookStripOpen(open: Boolean) {
        onUserInteraction()
        _uiState.update {
            it.copy(
                isLookStripOpen = open,
                isToolsTrayOpen = if (open) false else it.isToolsTrayOpen,
                isImagingControlsOpen = if (open) false else it.isImagingControlsOpen
            )
        }
    }

    fun setToolsTrayOpen(open: Boolean) {
        onUserInteraction()
        _uiState.update {
            it.copy(
                isToolsTrayOpen = open,
                isLookStripOpen = if (open) false else it.isLookStripOpen,
                isImagingControlsOpen = if (open) false else it.isImagingControlsOpen
            )
        }
    }

    fun setShotListSheetOpen(open: Boolean) {
        onUserInteraction()
        _uiState.update {
            it.copy(
                isShotListSheetOpen = open,
                isToolsTrayOpen = if (open) false else it.isToolsTrayOpen
            )
        }
    }

    fun dismissFloatingPanels() {
        onUserInteraction()
        _uiState.update {
            it.copy(
                isLookStripOpen = false,
                isToolsTrayOpen = false,
                isImagingControlsOpen = false,
                showQuickEvSlider = false
            )
        }
    }

    fun cancelActiveCountdown() {
        countdownJob?.cancel()
        if (_uiState.value.countdownRemaining > 0) {
            _uiState.update { it.copy(countdownRemaining = 0) }
        }
    }

    // ---- Mini-Session Shot Lists ----

    fun startShotList(pack: ShotListPack) {
        onUserInteraction()
        val firstPoseId = pack.poseIds.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                activeShotList = pack,
                activeShotListIndex = 0,
                isShotListSheetOpen = false,
                isPoseLibraryOpen = false,
                isSceneMatchActive = false,
                selectedCategory = null,
                selectedPoseId = firstPoseId
            )
        }
        pushVisionContext()
        showStatusToast("${pack.title} started (${pack.poseIds.size} shots)")
    }

    fun exitShotList() {
        onUserInteraction()
        _uiState.update { it.copy(activeShotList = null, activeShotListIndex = 0) }
    }

    fun createCustomShotList(title: String, poseIds: List<String>) {
        if (poseIds.isEmpty()) return
        val pack = ShotListPack(
            id = "custom_pack_${UUID.randomUUID().toString().take(6)}",
            title = title.ifBlank { "Custom Shot Pack" },
            subtitle = "${poseIds.size} queued poses",
            poseIds = poseIds,
            isCustom = true
        )
        viewModelScope.launch {
            repo.saveCustomShotList(pack)
            startShotList(pack)
        }
    }

    // ---- Custom Pose Extraction ("Bring Your Own Reference") ----

    fun extractCustomPoseFromGallery(uri: Uri) {
        onUserInteraction()
        viewModelScope.launch {
            _uiState.update { it.copy(isExtractingCustomPose = true) }
            val spec = PhotoCapturePipeline.extractPoseFromPhotoUri(getApplication(), uri)
            if (spec != null) {
                val customCount = _uiState.value.allPoses.count { it.isCustom } + 1
                val newPose = PoseItem(
                    id = "custom_${UUID.randomUUID().toString().take(8)}",
                    number = 100 + customCount,
                    title = "Custom Reference #$customCount",
                    category = PoseCategory.EDITORIAL,
                    subjectCue = "Align your silhouette and shoulders inside your imported reference guide.",
                    photographerCue = "Match framing scale and keep horizon level with your reference.",
                    tags = listOf("custom", "reference", "extracted"),
                    vibe = "Minimal",
                    scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.STREET),
                    recommendedLookId = _uiState.value.selectedLookId,
                    lensHint = LensHint.NATURAL_1X,
                    creatorCredit = "Your Reference",
                    vectorSpec = spec,
                    isCustom = true
                )
                repo.saveCustomPose(newPose)
                _uiState.update { state ->
                    state.copy(
                        isExtractingCustomPose = false,
                        isPoseLibraryOpen = false,
                        selectedPoseId = newPose.id
                    )
                }
                pushVisionContext()
                showStatusToast("Extracted custom outline")
            } else {
                _uiState.update { it.copy(isExtractingCustomPose = false) }
                showStatusToast("Could not extract clear silhouette")
            }
        }
    }

    // ---- Shutter, Countdown & Capture Lifecycle ----

    fun requestCapture(bypassTimer: Boolean = false) {
        onUserInteraction()
        val st = _uiState.value
        if (st.isCapturing) return

        if (st.countdownRemaining > 0) {
            // Cancel active countdown on second tap
            countdownJob?.cancel()
            _uiState.update { it.copy(countdownRemaining = 0) }
            return
        }

        val timerSec = if (bypassTimer) 0 else st.timerOption.seconds
        if (timerSec > 0) {
            countdownJob?.cancel()
            countdownJob = viewModelScope.launch {
                for (sec in timerSec downTo 1) {
                    _uiState.update { it.copy(countdownRemaining = sec) }
                    _events.tryEmit(CameraEvent.Haptic(HapticCue.LIGHT_TICK))
                    delay(1000L)
                }
                _uiState.update { it.copy(countdownRemaining = 0) }
                fireCaptureNow()
            }
        } else {
            fireCaptureNow()
        }
    }

    private fun fireCaptureNow() {
        val isKinetic = _uiState.value.activePose?.isKineticBurst == true
        _events.tryEmit(CameraEvent.Haptic(HapticCue.SHUTTER_RELEASE))
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCapturing = true,
                    isBurstCapturing = isKinetic,
                    shutterFlashActive = true
                )
            }
            _events.emit(CameraEvent.TriggerCapture)
            delay(75L)
            _uiState.update { it.copy(shutterFlashActive = false) }
        }
    }

    fun onCaptureCompleted(result: CaptureResult) {
        val st = _uiState.value
        val activePack = st.activeShotList
        val shouldAdvancePack = activePack != null && result.savedUri != null

        var nextPack = activePack
        var nextPackIdx = st.activeShotListIndex
        var nextPoseId = st.selectedPoseId
        var toastMsg = when {
            result.savedUri == null -> "Capture failed — check camera state"
            result.burstFramesEvaluated > 1 && result.usedDualSave ->
                "Candid Catch best of ${result.burstFramesEvaluated} • Saved Look + Raw"
            result.burstFramesEvaluated > 1 ->
                "Candid Catch picked sharpest of ${result.burstFramesEvaluated} frames"
            result.usedDualSave -> "Saved Graded + Clean Original"
            else -> "Saved to Gallery"
        }

        if (shouldAdvancePack && activePack != null) {
            if (st.activeShotListIndex + 1 < activePack.poseIds.size) {
                nextPackIdx = st.activeShotListIndex + 1
                nextPoseId = activePack.poseIds[nextPackIdx]
                val nextPoseTitle = st.allPoses.firstOrNull { it.id == nextPoseId }?.title
                toastMsg = "Shot ${nextPackIdx}/${activePack.poseIds.size} saved → ${nextPoseTitle ?: "Next Pose"}"
            } else {
                nextPack = null
                nextPackIdx = 0
                toastMsg = "${activePack.title} complete!"
            }
        }

        _uiState.update {
            it.copy(
                isCapturing = false,
                isBurstCapturing = false,
                lastCapturedUri = result.savedUri ?: it.lastCapturedUri,
                captureFlyingArcNonce = if (result.savedUri != null) it.captureFlyingArcNonce + 1 else it.captureFlyingArcNonce,
                activeShotList = nextPack,
                activeShotListIndex = nextPackIdx,
                selectedPoseId = nextPoseId
            )
        }
        pushVisionContext()
        showStatusToast(toastMsg)
    }

    private fun showStatusToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(statusToast = message) }
        toastJob = viewModelScope.launch {
            delay(2200L)
            _uiState.update { it.copy(statusToast = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        horizonTracker.stop()
    }
}
