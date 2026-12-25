package com.example.model

import androidx.compose.runtime.Immutable

enum class PoseCategory(val label: String, val shortLabel: String) {
    SOLO_STREET("Solo Casual & Everyday Street", "Street"),
    EDITORIAL("Editorial & High-Contrast Fashion", "Editorial"),
    CAFE_INDOOR("Café, Indoor & Seated Lifestyle", "Café"),
    TRAVEL_SCENIC("Travel, Architecture & Scenic", "Travel"),
    COUPLES("Couples & Intimate Candid", "Couples"),
    GROUPS("Friends & Small Groups", "Groups"),
    SELFIES_MIRROR("Selfies, Mirror & Close-Up Portraits", "Selfie")
}

enum class SceneEnvironment(val displayName: String) {
    STREET("Street / Crosswalk"),
    WALL("Minimal Wall"),
    CAFE_TABLE("Café / Indoor"),
    STAIRS("Staircase"),
    ARCHITECTURE("Archway / Lines"),
    SCENIC_OPEN("Open Horizon"),
    MIRROR("Mirror / Indoor"),
    CLOSE_UP("Close Portrait"),
    LOW_LIGHT("Night / Flash")
}

enum class LensHint(val label: String, val targetZoomRatio: Float) {
    ULTRA_WIDE_05X("0.5x", 0.6f),
    NATURAL_1X("1x", 1.0f),
    PORTRAIT_2X("2x", 2.0f),
    TELE_3X("3x", 3.0f)
}

enum class GuideMode(val label: String) {
    WIREFRAME("Wireframe"),
    GHOST("Ghost")
}

enum class AspectRatioMode(val label: String, val ratio: Float) {
    PORTRAIT_4_5("4:5", 4f / 5f),
    VERTICAL_9_16("9:16", 9f / 16f),
    CLASSIC_3_4("3:4", 3f / 4f),
    SQUARE_1_1("1:1", 1f)
}

enum class FlashModeOption(val label: String) {
    OFF("Off"),
    AUTO("Auto"),
    ON("Flash"),
    TORCH("Torch"),
    SCREEN_FILL("Soft Fill")
}

enum class HdrModeOption(val label: String) {
    AUTO("HDR Auto"),
    ON("HDR On"),
    OFF("HDR Off")
}

enum class WhiteBalancePreset(val label: String, val shortLabel: String, val kelvin: Int) {
    AUTO("Auto AWB", "AWB", 5200),
    DAYLIGHT("Daylight", "5500K", 5500),
    CLOUDY("Cloudy", "6500K", 6500),
    TUNGSTEN("Tungsten", "3200K", 3200),
    SHADE("Shade", "7500K", 7500)
}

@Immutable
data class FocusReticleState(
    val xNormalized: Float,
    val yNormalized: Float,
    val isFaceAutoWeighted: Boolean = false,
    val nonce: Int = 0
)

enum class TimerOption(val label: String, val seconds: Int) {
    OFF("Off", 0),
    SEC_3("3s", 3),
    SEC_5("5s", 5),
    SEC_10("10s", 10)
}

@Immutable
data class NormalizedPoint(
    val x: Float,
    val y: Float
)

@Immutable
data class PoseStroke(
    val points: List<NormalizedPoint>,
    val closed: Boolean = false,
    val strokeWeight: Float = 1f,
    val dashed: Boolean = false,
    val isEnvironmentHint: Boolean = false,
    val isMotionPath: Boolean = false
)

@Immutable
data class PoseVectorSpec(
    val strokes: List<PoseStroke>,
    val ghostPolygons: List<List<NormalizedPoint>> = emptyList(),
    val eyeLineY: Float = 0.28f,
    val targetCenterX: Float = 0.5f,
    val targetCenterY: Float = 0.54f,
    val targetBoxWidth: Float = 0.42f,
    val targetBoxHeight: Float = 0.64f,
    val lightingAngleDeg: Float = 35f,
    val referenceAspect: Float? = null
)

@Immutable
data class PoseItem(
    val id: String,
    val number: Int,
    val title: String,
    val category: PoseCategory,
    val subjectCue: String,
    val photographerCue: String,
    val lightingCue: String? = null,
    val tags: List<String>,
    val vibe: String,
    val scenes: List<SceneEnvironment>,
    val recommendedLookId: String,
    val lensHint: LensHint = LensHint.NATURAL_1X,
    val isKineticBurst: Boolean = false,
    val creatorCredit: String = "PoseLens Core",
    val difficulty: String = "Effortless",
    val vectorSpec: PoseVectorSpec,
    @androidx.annotation.DrawableRes val samplePhotoRes: Int? = null,
    val isCustom: Boolean = false
)

@Immutable
data class ShotListPack(
    val id: String,
    val title: String,
    val subtitle: String,
    val poseIds: List<String>,
    val isCustom: Boolean = false
)

@Immutable
data class GuideTransform(
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val isMirrored: Boolean = false,
    val opacity: Float = 0.72f
)

@Immutable
data class SceneAnalysisSnapshot(
    val detectedScene: SceneEnvironment = SceneEnvironment.STREET,
    val sceneConfidence: Float = 0f,
    val recommendedPoseIds: List<String> = emptyList(),
    val alignmentScore: Float = 0f, // 0f..1f
    val eyeLineAligned: Boolean = false,
    val subjectMotionLevel: Float = 0f, // 0f..1f
    val lightingAdvice: String? = null,
    val isPointedDown: Boolean = false,
    val isLowLight: Boolean = false,
    val averageLuma: Float = 0.5f
)

@Immutable
data class SensorTelemetry(
    val quarterTurns: Int = 0,
    val rollDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val isLevel: Boolean = false,
    val isSteady: Boolean = true,
    val isPointedAtGround: Boolean = false
)
