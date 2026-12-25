package com.example.data

import com.example.R
import com.example.data.PoseSilhouetteBuilder.arc
import com.example.data.PoseSilhouetteBuilder.closeUpBust
import com.example.data.PoseSilhouetteBuilder.combineSpecs
import com.example.data.PoseSilhouetteBuilder.editorialFigure
import com.example.data.PoseSilhouetteBuilder.line
import com.example.data.PoseSilhouetteBuilder.motionCurve
import com.example.data.PoseSilhouetteBuilder.oval
import com.example.data.PoseSilhouetteBuilder.propRect
import com.example.model.LensHint
import com.example.model.NormalizedPoint
import com.example.model.PoseCategory
import com.example.model.PoseItem
import com.example.model.PoseStroke
import com.example.model.SceneEnvironment
import com.example.model.ShotListPack

/**
 * Complete offline-first curated library of 56 poses across 7 categories, plus pre-built
 * Mini-Session Shot Lists. Completely decoupled from the camera engine for modular expansion.
 */
object PoseCatalog {

    val defaultShotLists: List<ShotListPack> = listOf(
        ShotListPack(
            id = "pack_quick_cafe",
            title = "Quick Café Set",
            subtitle = "4 effortless indoor & table frames",
            poseIds = listOf("pose_17", "pose_18", "pose_19", "pose_22")
        ),
        ShotListPack(
            id = "pack_solo_travel",
            title = "Solo Travel 5-Shot Pack",
            subtitle = "Tripod & auto-shutter friendly scenic set",
            poseIds = listOf("pose_25", "pose_26", "pose_27", "pose_28", "pose_31")
        ),
        ShotListPack(
            id = "pack_street_editorial",
            title = "Street Editorial Sprint",
            subtitle = "5 crisp urban looks in under 2 minutes",
            poseIds = listOf("pose_01", "pose_03", "pose_09", "pose_11", "pose_12")
        ),
        ShotListPack(
            id = "pack_couple_golden",
            title = "Golden Hour Couples",
            subtitle = "4 candid, natural connection shots",
            poseIds = listOf("pose_34", "pose_33", "pose_36", "pose_39")
        ),
        ShotListPack(
            id = "pack_camera_shy",
            title = "Camera-Shy Essentials",
            subtitle = "4 zero-awkwardness look-away frames",
            poseIds = listOf("pose_04", "pose_06", "pose_17", "pose_53")
        )
    )

    private val rawPoses: List<PoseItem> = listOf(
        // =========================================================================
        // CATEGORY 1: SOLO CASUAL & EVERYDAY STREET (1..8)
        // =========================================================================
        PoseItem(
            id = "pose_01", number = 1,
            title = "The Mid-Stride Walk",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Walk naturally toward the lens, let your jacket swing, look 30° past the camera.",
            photographerCue = "Step back 6 ft, hold camera at waist height, shoot mid-step.",
            lightingCue = "Face open shade for even movement tones",
            tags = listOf("candid", "walking", "street", "relaxed", "outfit"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.21f, headTilt = 4f, gazeDir = 1f,
                shoulderL = 0.39f to 0.32f, shoulderR = 0.61f to 0.33f,
                elbowL = 0.34f to 0.45f, handL = 0.39f to 0.56f,
                elbowR = 0.66f to 0.46f, handR = 0.62f to 0.57f,
                waistL = 0.43f to 0.50f, waistR = 0.57f to 0.50f,
                hipL = 0.41f to 0.59f, hipR = 0.58f to 0.59f,
                kneeL = 0.43f to 0.75f, footL = 0.46f to 0.90f,
                kneeR = 0.59f to 0.72f, footR = 0.64f to 0.85f,
                extraStrokes = listOf(
                    motionCurve(listOf(0.32f to 0.88f, 0.50f to 0.92f, 0.68f to 0.88f))
                )
            )
        ),
        PoseItem(
            id = "pose_02", number = 2,
            title = "The Crosswalk Glance",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Walk across the frame, pause mid-step and glance back over your near shoulder.",
            photographerCue = "Frame wide along street lines at chest height; catch the head turn.",
            tags = listOf("candid", "street", "crosswalk", "walking", "glance"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET),
            recommendedLookId = "silver_street",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.56f, headY = 0.22f, headTilt = -8f, gazeDir = -1f,
                shoulderL = 0.46f to 0.33f, shoulderR = 0.64f to 0.34f,
                elbowL = 0.41f to 0.46f, handL = 0.47f to 0.57f,
                elbowR = 0.69f to 0.46f, handR = 0.66f to 0.58f,
                waistL = 0.48f to 0.50f, waistR = 0.61f to 0.50f,
                hipL = 0.46f to 0.59f, hipR = 0.61f to 0.59f,
                kneeL = 0.39f to 0.74f, footL = 0.33f to 0.88f,
                kneeR = 0.63f to 0.75f, footR = 0.68f to 0.89f,
                extraStrokes = listOf(
                    line(0.12f, 0.89f, 0.88f, 0.89f, dashed = true, env = true),
                    motionCurve(listOf(0.46f to 0.22f, 0.52f to 0.18f))
                )
            )
        ),
        PoseItem(
            id = "pose_03", number = 3,
            title = "The Casual Wall Lean",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Rest upper back on the wall, bend one knee with foot flat against it, hands loose in pockets.",
            photographerCue = "Stand 5 ft away at chest level; keep vertical wall lines straight.",
            tags = listOf("wall", "relaxed", "minimal", "street", "casual"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.STREET),
            recommendedLookId = "muted_fuji",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.46f, headY = 0.22f, headTilt = 5f, gazeDir = 1f,
                shoulderL = 0.36f to 0.33f, shoulderR = 0.56f to 0.34f,
                elbowL = 0.33f to 0.47f, handL = 0.40f to 0.59f,
                elbowR = 0.60f to 0.48f, handR = 0.55f to 0.60f,
                waistL = 0.40f to 0.51f, waistR = 0.54f to 0.51f,
                hipL = 0.41f to 0.60f, hipR = 0.56f to 0.60f,
                kneeL = 0.44f to 0.76f, footL = 0.46f to 0.90f,
                kneeR = 0.58f to 0.71f, footR = 0.46f to 0.79f,
                extraStrokes = listOf(line(0.32f, 0.14f, 0.32f, 0.91f, dashed = true, env = true))
            )
        ),
        PoseItem(
            id = "pose_04", number = 4,
            title = "The Collar / Sleeve Adjust",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Stand at a 45° angle, look down naturally while adjusting your cuff, watch, or jacket lapel.",
            photographerCue = "Zoom to 2x portrait at chest height for an effortless candid crop.",
            tags = listOf("candid", "shy", "street", "minimal", "hands"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.WALL),
            recommendedLookId = "soft_daylight",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.24f, headTilt = 12f, gazeDir = -1f,
                shoulderL = 0.37f to 0.36f, shoulderR = 0.62f to 0.38f,
                elbowL = 0.31f to 0.52f, handL = 0.47f to 0.48f,
                elbowR = 0.67f to 0.53f, handR = 0.50f to 0.49f,
                waistL = 0.41f to 0.57f, waistR = 0.58f to 0.57f,
                hipL = 0.40f to 0.68f, hipR = 0.59f to 0.68f,
                showLegs = false
            )
        ),
        PoseItem(
            id = "pose_05", number = 5,
            title = "The Sidewalk Curb Sit",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Sit on a low ledge, stagger knees at different heights, rest elbows lightly on knees.",
            photographerCue = "Crouch down to subject's eye level; tilt lens slightly level.",
            tags = listOf("sitting", "street", "relaxed", "curb", "casual"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.STAIRS),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.31f, headTilt = -3f,
                shoulderL = 0.38f to 0.42f, shoulderR = 0.62f to 0.42f,
                elbowL = 0.37f to 0.58f, handL = 0.46f to 0.62f,
                elbowR = 0.63f to 0.58f, handR = 0.54f to 0.62f,
                waistL = 0.42f to 0.56f, waistR = 0.58f to 0.56f,
                hipL = 0.39f to 0.66f, hipR = 0.61f to 0.66f,
                kneeL = 0.35f to 0.60f, footL = 0.39f to 0.85f,
                kneeR = 0.65f to 0.68f, footR = 0.60f to 0.89f,
                extraStrokes = listOf(line(0.14f, 0.72f, 0.86f, 0.72f, dashed = true, env = true))
            )
        ),
        PoseItem(
            id = "pose_06", number = 6,
            title = "The Pocket Stroll (Back View)",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Walk away slowly with hands tucked in pockets; turn head slightly to show side profile.",
            photographerCue = "Hold at chest height centered on the alley or sidewalk leading lines.",
            tags = listOf("shy", "walking", "street", "back", "minimal"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "faded_cinema",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.51f, headY = 0.25f, headRx = 0.048f, headRy = 0.060f, gazeDir = 1f,
                shoulderL = 0.40f to 0.35f, shoulderR = 0.60f to 0.35f,
                elbowL = 0.37f to 0.48f, handL = 0.42f to 0.58f,
                elbowR = 0.63f to 0.48f, handR = 0.58f to 0.58f,
                waistL = 0.43f to 0.52f, waistR = 0.57f to 0.52f,
                hipL = 0.42f to 0.61f, hipR = 0.58f to 0.61f,
                kneeL = 0.44f to 0.76f, footL = 0.43f to 0.88f,
                kneeR = 0.56f to 0.74f, footR = 0.58f to 0.84f,
                extraStrokes = listOf(
                    line(0.14f, 0.90f, 0.42f, 0.42f, dashed = true, env = true),
                    line(0.86f, 0.90f, 0.58f, 0.42f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_07", number = 7,
            title = "The Railing Lean",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Rest one forearm sideways along the railing, cross ankles loosely, gaze past the edge.",
            photographerCue = "Angle slightly along the railing so it leads straight into the subject.",
            tags = listOf("relaxed", "street", "railing", "candid", "minimal"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "soft_daylight",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.48f, headY = 0.22f, headTilt = -5f, gazeDir = 1f,
                shoulderL = 0.37f to 0.34f, shoulderR = 0.58f to 0.32f,
                elbowL = 0.28f to 0.47f, handL = 0.42f to 0.48f,
                elbowR = 0.63f to 0.46f, handR = 0.58f to 0.57f,
                waistL = 0.42f to 0.51f, waistR = 0.56f to 0.50f,
                hipL = 0.43f to 0.61f, hipR = 0.57f to 0.60f,
                kneeL = 0.46f to 0.76f, footL = 0.54f to 0.89f,
                kneeR = 0.56f to 0.76f, footR = 0.47f to 0.90f,
                extraStrokes = listOf(line(0.12f, 0.48f, 0.88f, 0.48f, dashed = true, env = true))
            )
        ),
        PoseItem(
            id = "pose_08", number = 8,
            title = "The Unbothered Coffee Walk",
            category = PoseCategory.SOLO_STREET,
            subjectCue = "Hold coffee naturally at waist level while striding forward with a soft relaxed smile.",
            photographerCue = "Walk backward at matching pace at chest height; burst-capture mid-stride.",
            tags = listOf("candid", "coffee", "walking", "street", "relaxed"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.22f, gazeDir = 0.5f,
                shoulderL = 0.39f to 0.33f, shoulderR = 0.61f to 0.33f,
                elbowL = 0.34f to 0.47f, handL = 0.42f to 0.51f,
                elbowR = 0.66f to 0.47f, handR = 0.64f to 0.59f,
                waistL = 0.43f to 0.51f, waistR = 0.57f to 0.51f,
                hipL = 0.42f to 0.60f, hipR = 0.58f to 0.60f,
                kneeL = 0.44f to 0.76f, footL = 0.42f to 0.89f,
                kneeR = 0.57f to 0.74f, footR = 0.61f to 0.86f,
                extraStrokes = listOf(propRect(0.40f, 0.47f, 0.05f, 0.07f))
            )
        ),

        // =========================================================================
        // CATEGORY 2: EDITORIAL & HIGH-CONTRAST FASHION (9..16)
        // =========================================================================
        PoseItem(
            id = "pose_09", number = 9,
            title = "The Low-Angle Power Stance",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Plant feet shoulder-width apart, lengthen spine, drop shoulders, hold steady gaze.",
            photographerCue = "Drop camera to knee-to-waist height and tilt gently upward to elongate.",
            tags = listOf("confident", "editorial", "fashion", "low-angle", "minimal"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.ARCHITECTURE, SceneEnvironment.STREET),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.ULTRA_WIDE_05X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.18f, headRx = 0.050f, headRy = 0.062f,
                shoulderL = 0.37f to 0.29f, shoulderR = 0.63f to 0.29f,
                elbowL = 0.32f to 0.43f, handL = 0.36f to 0.56f,
                elbowR = 0.68f to 0.43f, handR = 0.64f to 0.56f,
                waistL = 0.42f to 0.47f, waistR = 0.58f to 0.47f,
                hipL = 0.40f to 0.56f, hipR = 0.60f to 0.56f,
                kneeL = 0.36f to 0.74f, footL = 0.31f to 0.92f,
                kneeR = 0.64f to 0.74f, footR = 0.69f to 0.92f
            )
        ),
        PoseItem(
            id = "pose_10", number = 10,
            title = "The Sharp Over-the-Shoulder",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Turn torso 75% away, drop chin gently toward your near shoulder, lock intense eyes on lens.",
            photographerCue = "Use 2x lens at eye level; align near shoulder along the diagonal.",
            tags = listOf("confident", "editorial", "portrait", "fashion"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.CLOSE_UP),
            recommendedLookId = "urban_mono",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = closeUpBust(
                headX = 0.46f, headY = 0.30f, headRx = 0.10f, headRy = 0.13f, headTilt = -8f, gazeDir = 1f,
                shoulderL = 0.24f to 0.57f, shoulderR = 0.74f to 0.68f,
                extraStrokes = listOf(
                    PoseStroke(
                        points = listOf(NormalizedPoint(0.26f, 0.57f), NormalizedPoint(0.45f, 0.54f), NormalizedPoint(0.72f, 0.70f)),
                        strokeWeight = 0.85f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_11", number = 11,
            title = "The Negative Space Frame",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Stand composed on the right vertical third; keep arms clean and posture architectural.",
            photographerCue = "Leave 60% clean wall space on the left; keep camera strictly level.",
            tags = listOf("minimal", "wall", "editorial", "architecture"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "silver_street",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.70f, headY = 0.27f, headRx = 0.044f, headRy = 0.056f, gazeDir = -1f,
                shoulderL = 0.62f to 0.36f, shoulderR = 0.78f to 0.36f,
                elbowL = 0.60f to 0.49f, handL = 0.62f to 0.60f,
                elbowR = 0.80f to 0.49f, handR = 0.78f to 0.60f,
                waistL = 0.64f to 0.52f, waistR = 0.76f to 0.52f,
                hipL = 0.63f to 0.61f, hipR = 0.77f to 0.61f,
                kneeL = 0.64f to 0.76f, footL = 0.64f to 0.90f,
                kneeR = 0.75f to 0.76f, footR = 0.76f to 0.90f,
                extraStrokes = listOf(
                    line(0.33f, 0.10f, 0.33f, 0.90f, dashed = true, env = true),
                    line(0.66f, 0.10f, 0.66f, 0.90f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_12", number = 12,
            title = "The Coat Drape",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Drape jacket over shoulders without sleeves, grip lapel with one hand, stand tall.",
            photographerCue = "Step back slightly at waist level; give room to show the coat silhouette.",
            tags = listOf("confident", "editorial", "fashion", "coat", "street"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.WALL, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.20f,
                shoulderL = 0.35f to 0.31f, shoulderR = 0.65f to 0.31f,
                elbowL = 0.30f to 0.49f, handL = 0.45f to 0.43f,
                elbowR = 0.70f to 0.50f, handR = 0.68f to 0.66f,
                waistL = 0.37f to 0.54f, waistR = 0.63f to 0.54f,
                hipL = 0.35f to 0.68f, hipR = 0.65f to 0.68f,
                kneeL = 0.43f to 0.79f, footL = 0.42f to 0.91f,
                kneeR = 0.57f to 0.79f, footR = 0.58f to 0.91f
            )
        ),
        PoseItem(
            id = "pose_13", number = 13,
            title = "The Asymmetric Lean",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Press one shoulder into a pillar or doorway and extend the opposite leg forward diagonally.",
            photographerCue = "Frame vertically using the doorway edge to anchor the diagonal posture.",
            tags = listOf("editorial", "confident", "wall", "architecture"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.ARCHITECTURE, SceneEnvironment.WALL),
            recommendedLookId = "deep_noir",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.39f, headY = 0.23f, headTilt = 9f, gazeDir = 1f,
                shoulderL = 0.30f to 0.34f, shoulderR = 0.50f to 0.32f,
                elbowL = 0.29f to 0.48f, handL = 0.36f to 0.59f,
                elbowR = 0.56f to 0.46f, handR = 0.53f to 0.58f,
                waistL = 0.38f to 0.51f, waistR = 0.52f to 0.50f,
                hipL = 0.41f to 0.60f, hipR = 0.56f to 0.59f,
                kneeL = 0.43f to 0.76f, footL = 0.44f to 0.90f,
                kneeR = 0.62f to 0.74f, footR = 0.71f to 0.89f,
                extraStrokes = listOf(line(0.28f, 0.10f, 0.28f, 0.92f, dashed = true, env = true))
            )
        ),
        PoseItem(
            id = "pose_14", number = 14,
            title = "The Motion Blur Turn",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Pivot torso sharply while keeping your head relatively steady so fabric flares out.",
            photographerCue = "Keep phone locked steady; let Candid Catch pick the sharpest face frame.",
            tags = listOf("candid", "editorial", "motion", "fashion"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.WALL, SceneEnvironment.LOW_LIGHT),
            recommendedLookId = "faded_cinema",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.22f, headTilt = -6f, gazeDir = 1f,
                shoulderL = 0.40f to 0.33f, shoulderR = 0.60f to 0.32f,
                elbowL = 0.30f to 0.44f, handL = 0.25f to 0.55f,
                elbowR = 0.70f to 0.44f, handR = 0.75f to 0.54f,
                waistL = 0.42f to 0.51f, waistR = 0.58f to 0.51f,
                hipL = 0.34f to 0.66f, hipR = 0.67f to 0.65f,
                kneeL = 0.43f to 0.78f, footL = 0.41f to 0.90f,
                kneeR = 0.58f to 0.78f, footR = 0.61f to 0.90f,
                extraStrokes = listOf(
                    motionCurve(listOf(0.24f to 0.64f, 0.50f to 0.70f, 0.76f to 0.62f)),
                    motionCurve(listOf(0.28f to 0.38f, 0.50f to 0.42f, 0.72f to 0.36f))
                )
            )
        ),
        PoseItem(
            id = "pose_15", number = 15,
            title = "The Stool Editorial",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Perch on the stool edge, hook one heel on the lower rung, angle torso sideways, lift chin slightly.",
            photographerCue = "Shoot at chest height on 2x lens so the stool geometry frames the legs.",
            tags = listOf("sitting", "editorial", "confident", "indoor"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.WALL),
            recommendedLookId = "urban_mono",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.48f, headY = 0.20f, headTilt = 4f, gazeDir = 1f,
                shoulderL = 0.38f to 0.31f, shoulderR = 0.59f to 0.32f,
                elbowL = 0.34f to 0.45f, handL = 0.42f to 0.56f,
                elbowR = 0.62f to 0.46f, handR = 0.58f to 0.58f,
                waistL = 0.41f to 0.48f, waistR = 0.55f to 0.48f,
                hipL = 0.40f to 0.57f, hipR = 0.57f to 0.57f,
                kneeL = 0.54f to 0.68f, footL = 0.46f to 0.80f,
                kneeR = 0.64f to 0.72f, footR = 0.62f to 0.90f,
                extraStrokes = listOf(
                    line(0.36f, 0.58f, 0.56f, 0.58f, env = true),
                    line(0.38f, 0.58f, 0.36f, 0.90f, dashed = true, env = true),
                    line(0.54f, 0.58f, 0.56f, 0.90f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_16", number = 16,
            title = "The Direct-Flash Snapshot",
            category = PoseCategory.EDITORIAL,
            subjectCue = "Stand close to a stark wall, relax into a slight slouch, bring one hand casually near shades or face.",
            photographerCue = "Switch flash ON, step 4 ft close, tilt phone slightly for raw night energy.",
            lightingCue = "Direct flash works best 1 ft from a matte wall",
            tags = listOf("flash", "night", "editorial", "confident", "wall"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.LOW_LIGHT, SceneEnvironment.WALL),
            recommendedLookId = "vintage_90s_flash",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.25f, headTilt = -9f,
                shoulderL = 0.36f to 0.37f, shoulderR = 0.64f to 0.39f,
                elbowL = 0.29f to 0.53f, handL = 0.41f to 0.34f,
                elbowR = 0.69f to 0.54f, handR = 0.64f to 0.68f,
                waistL = 0.41f to 0.59f, waistR = 0.59f to 0.59f,
                hipL = 0.40f to 0.72f, hipR = 0.60f to 0.72f,
                showLegs = false
            )
        ),

        // =========================================================================
        // CATEGORY 3: CAFÉ, INDOOR & SEATED LIFESTYLE (17..24)
        // =========================================================================
        PoseItem(
            id = "pose_17", number = 17,
            title = "The Window Light Gaze",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Turn torso gently toward the café window, let soft side light fall across your cheek, gaze out.",
            photographerCue = "Position parallel to the glass at table height; expose slightly for highlights.",
            lightingCue = "Place subject 45° to the window for sculptural falloff",
            tags = listOf("cafe", "sitting", "window", "shy", "relaxed", "minimal"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.CLOSE_UP),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.53f, headY = 0.28f, headRx = 0.072f, headRy = 0.090f, gazeDir = 1f,
                shoulderL = 0.38f to 0.42f, shoulderR = 0.65f to 0.43f,
                elbowL = 0.34f to 0.60f, handL = 0.46f to 0.68f,
                elbowR = 0.68f to 0.60f, handR = 0.58f to 0.68f,
                waistL = 0.41f to 0.65f, waistR = 0.62f to 0.65f,
                hipL = 0.40f to 0.73f, hipR = 0.63f to 0.73f,
                showLegs = false,
                extraStrokes = listOf(
                    line(0.12f, 0.72f, 0.88f, 0.72f, env = true),
                    line(0.84f, 0.10f, 0.84f, 0.72f, dashed = true, env = true)
                ),
                lightingAngleDeg = 10f
            )
        ),
        PoseItem(
            id = "pose_18", number = 18,
            title = "The Cup-in-Both-Hands",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Rest forearms lightly on the table, wrap both hands around the mug, soften your gaze to lens.",
            photographerCue = "Sit directly across at eye level; include the mug in the lower third.",
            tags = listOf("cafe", "sitting", "coffee", "relaxed", "candid"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "warm_espresso",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.27f, headRx = 0.074f, headRy = 0.092f,
                shoulderL = 0.34f to 0.42f, shoulderR = 0.66f to 0.42f,
                elbowL = 0.27f to 0.64f, handL = 0.45f to 0.68f,
                elbowR = 0.73f to 0.64f, handR = 0.55f to 0.68f,
                waistL = 0.39f to 0.66f, waistR = 0.61f to 0.66f,
                hipL = 0.38f to 0.74f, hipR = 0.62f to 0.74f,
                showLegs = false,
                extraStrokes = listOf(
                    line(0.10f, 0.73f, 0.90f, 0.73f, env = true),
                    propRect(0.45f, 0.62f, 0.10f, 0.11f)
                )
            )
        ),
        PoseItem(
            id = "pose_19", number = 19,
            title = "The Chin-Rest Candid",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Plant one elbow on the table, rest cheek gently on loose fingers—never press skin—look off-lens.",
            photographerCue = "Frame chest-up across the table; keep camera slightly lower than eyes.",
            tags = listOf("cafe", "sitting", "candid", "hands", "relaxed"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.CLOSE_UP),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.52f, headY = 0.29f, headRx = 0.075f, headRy = 0.094f, headTilt = -10f, gazeDir = -1f,
                shoulderL = 0.36f to 0.45f, shoulderR = 0.66f to 0.43f,
                elbowL = 0.36f to 0.71f, handL = 0.44f to 0.38f,
                elbowR = 0.70f to 0.63f, handR = 0.58f to 0.71f,
                waistL = 0.40f to 0.68f, waistR = 0.62f to 0.68f,
                hipL = 0.39f to 0.74f, hipR = 0.63f to 0.74f,
                showLegs = false,
                extraStrokes = listOf(line(0.10f, 0.74f, 0.90f, 0.74f, env = true))
            )
        ),
        PoseItem(
            id = "pose_20", number = 20,
            title = "The Overhead Table Reach",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Reach naturally for your pastry, cup, or notebook without looking up at the lens.",
            photographerCue = "Stand slightly above the table and tilt down 35° to capture the tabletop layout.",
            tags = listOf("cafe", "candid", "table", "shy", "hands"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "warm_espresso",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.23f, headRx = 0.068f, headRy = 0.082f, headTilt = 6f,
                shoulderL = 0.34f to 0.35f, shoulderR = 0.66f to 0.36f,
                elbowL = 0.31f to 0.52f, handL = 0.42f to 0.62f,
                elbowR = 0.69f to 0.52f, handR = 0.58f to 0.70f,
                waistL = 0.39f to 0.56f, waistR = 0.61f to 0.56f,
                hipL = 0.38f to 0.60f, hipR = 0.62f to 0.60f,
                showLegs = false,
                extraStrokes = listOf(
                    PoseStroke(oval(0.50f, 0.74f, 0.14f, 0.07f), closed = true, strokeWeight = 0.75f, isEnvironmentHint = true),
                    PoseStroke(oval(0.68f, 0.66f, 0.05f, 0.04f), closed = true, strokeWeight = 0.75f, isEnvironmentHint = true)
                )
            )
        ),
        PoseItem(
            id = "pose_21", number = 21,
            title = "The Relaxed Armchair Slouch",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Sink deep into the chair, drape one leg loosely over the other, stretch one arm along the back.",
            photographerCue = "Step back 5 ft at seated chest level to show the chair silhouette.",
            tags = listOf("sitting", "relaxed", "indoor", "lounge", "cafe"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.MIRROR),
            recommendedLookId = "warm_espresso",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.44f, headY = 0.28f, headTilt = 10f, gazeDir = 1f,
                shoulderL = 0.33f to 0.39f, shoulderR = 0.56f to 0.41f,
                elbowL = 0.26f to 0.52f, handL = 0.34f to 0.60f,
                elbowR = 0.68f to 0.38f, handR = 0.76f to 0.40f,
                waistL = 0.37f to 0.55f, waistR = 0.54f to 0.56f,
                hipL = 0.38f to 0.65f, hipR = 0.58f to 0.65f,
                kneeL = 0.52f to 0.73f, footL = 0.48f to 0.89f,
                kneeR = 0.62f to 0.66f, footR = 0.69f to 0.83f,
                extraStrokes = listOf(propRect(0.22f, 0.38f, 0.58f, 0.38f, dashed = true))
            )
        ),
        PoseItem(
            id = "pose_22", number = 22,
            title = "The Book / Menu Peek",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Hold an open book or menu at chest height; glance down naturally or peek just above the edge.",
            photographerCue = "Keep lens level with the top edge of the book on 2x focal length.",
            tags = listOf("cafe", "sitting", "shy", "candid", "minimal"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.CLOSE_UP),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.27f, headRx = 0.075f, headRy = 0.095f,
                shoulderL = 0.34f to 0.43f, shoulderR = 0.66f to 0.43f,
                elbowL = 0.29f to 0.60f, handL = 0.36f to 0.53f,
                elbowR = 0.71f to 0.60f, handR = 0.64f to 0.53f,
                waistL = 0.38f to 0.68f, waistR = 0.62f to 0.68f,
                hipL = 0.38f to 0.76f, hipR = 0.62f to 0.76f,
                showLegs = false,
                extraStrokes = listOf(
                    propRect(0.34f, 0.44f, 0.32f, 0.25f),
                    line(0.50f, 0.45f, 0.50f, 0.69f, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_23", number = 23,
            title = "The Floor Cross-Legged",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Sit cross-legged in a patch of sunlight, lean slightly forward, rest wrists effortlessly on knees.",
            photographerCue = "Get low to the floor with a slight downward tilt for warm intimacy.",
            tags = listOf("sitting", "relaxed", "indoor", "minimal", "sunlight"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.WALL),
            recommendedLookId = "soft_daylight",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.30f, headTilt = -4f,
                shoulderL = 0.38f to 0.42f, shoulderR = 0.62f to 0.42f,
                elbowL = 0.34f to 0.56f, handL = 0.35f to 0.68f,
                elbowR = 0.66f to 0.56f, handR = 0.65f to 0.68f,
                waistL = 0.42f to 0.58f, waistR = 0.58f to 0.58f,
                hipL = 0.39f to 0.68f, hipR = 0.61f to 0.68f,
                kneeL = 0.29f to 0.73f, footL = 0.54f to 0.78f,
                kneeR = 0.71f to 0.73f, footR = 0.46f to 0.78f
            )
        ),
        PoseItem(
            id = "pose_24", number = 24,
            title = "The Staircase Cascade",
            category = PoseCategory.CAFE_INDOOR,
            subjectCue = "Sit two steps up, pull one knee near your chest, extend the other leg two steps down.",
            photographerCue = "Shoot from 2–3 steps below to accentuate the clean diagonal leg line.",
            tags = listOf("stairs", "sitting", "editorial", "relaxed"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.STAIRS, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.45f, headY = 0.25f, headTilt = 5f,
                shoulderL = 0.35f to 0.36f, shoulderR = 0.56f to 0.37f,
                elbowL = 0.31f to 0.50f, handL = 0.39f to 0.55f,
                elbowR = 0.61f to 0.51f, handR = 0.56f to 0.63f,
                waistL = 0.38f to 0.52f, waistR = 0.53f to 0.52f,
                hipL = 0.37f to 0.61f, hipR = 0.55f to 0.61f,
                kneeL = 0.41f to 0.54f, footL = 0.44f to 0.72f,
                kneeR = 0.62f to 0.72f, footR = 0.68f to 0.90f,
                extraStrokes = listOf(
                    line(0.14f, 0.62f, 0.86f, 0.62f, dashed = true, env = true),
                    line(0.14f, 0.75f, 0.86f, 0.75f, dashed = true, env = true),
                    line(0.14f, 0.88f, 0.86f, 0.88f, dashed = true, env = true)
                )
            )
        ),

        // =========================================================================
        // CATEGORY 4: TRAVEL, ARCHITECTURE & SCENIC (25..32)
        // =========================================================================
        PoseItem(
            id = "pose_25", number = 25,
            title = "The Tiny Subject, Giant World",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Stand centered in the lower third with your back to the camera, taking in the view.",
            photographerCue = "Switch to 0.5x or 1x wide; keep horizon dead level in the lower-middle third.",
            tags = listOf("travel", "minimal", "scenic", "shy", "back", "architecture"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "faded_cinema",
            lensHint = LensHint.ULTRA_WIDE_05X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.60f, headRx = 0.028f, headRy = 0.036f,
                shoulderL = 0.45f to 0.66f, shoulderR = 0.55f to 0.66f,
                elbowL = 0.44f to 0.73f, handL = 0.45f to 0.79f,
                elbowR = 0.56f to 0.73f, handR = 0.55f to 0.79f,
                waistL = 0.46f to 0.74f, waistR = 0.54f to 0.74f,
                hipL = 0.46f to 0.78f, hipR = 0.54f to 0.78f,
                kneeL = 0.47f to 0.85f, footL = 0.47f to 0.92f,
                kneeR = 0.53f to 0.85f, footR = 0.53f to 0.92f,
                extraStrokes = listOf(
                    line(0.06f, 0.56f, 0.94f, 0.56f, dashed = true, env = true),
                    PoseStroke(
                        points = listOf(
                            NormalizedPoint(0.06f, 0.56f),
                            NormalizedPoint(0.28f, 0.34f),
                            NormalizedPoint(0.50f, 0.46f),
                            NormalizedPoint(0.74f, 0.28f),
                            NormalizedPoint(0.94f, 0.56f)
                        ),
                        strokeWeight = 0.65f,
                        dashed = true,
                        isEnvironmentHint = true
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_26", number = 26,
            title = "The Framing Archway",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Step cleanly into the center of the arch or doorway, keep posture relaxed and upright.",
            photographerCue = "Align the architectural arch symmetrically around the outer frame border.",
            tags = listOf("travel", "architecture", "minimal", "arch"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "silver_street",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.34f, headRx = 0.042f, headRy = 0.052f,
                shoulderL = 0.42f to 0.43f, shoulderR = 0.58f to 0.43f,
                elbowL = 0.40f to 0.54f, handL = 0.43f to 0.64f,
                elbowR = 0.60f to 0.54f, handR = 0.57f to 0.64f,
                waistL = 0.44f to 0.57f, waistR = 0.56f to 0.57f,
                hipL = 0.43f to 0.65f, hipR = 0.57f to 0.65f,
                kneeL = 0.45f to 0.78f, footL = 0.44f to 0.90f,
                kneeR = 0.55f to 0.78f, footR = 0.56f to 0.90f,
                extraStrokes = listOf(
                    PoseStroke(
                        points = listOf(NormalizedPoint(0.16f, 0.92f), NormalizedPoint(0.16f, 0.40f)) +
                            arc(0.50f, 0.40f, 0.34f, 0.28f, 180f, 360f) +
                            listOf(NormalizedPoint(0.84f, 0.40f), NormalizedPoint(0.84f, 0.92f)),
                        strokeWeight = 0.85f,
                        dashed = true,
                        isEnvironmentHint = true
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_27", number = 27,
            title = "The Balcony Horizon",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Rest forearms lightly on the balcony railing in three-quarter back view, gazing at the horizon.",
            photographerCue = "Stand 5 ft diagonally behind; keep the horizon line straight.",
            tags = listOf("travel", "scenic", "relaxed", "balcony", "shy"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "golden_sunset",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.45f, headY = 0.28f, headRx = 0.052f, headRy = 0.064f, gazeDir = 1f,
                shoulderL = 0.35f to 0.38f, shoulderR = 0.55f to 0.39f,
                elbowL = 0.36f to 0.51f, handL = 0.48f to 0.52f,
                elbowR = 0.58f to 0.51f, handR = 0.66f to 0.52f,
                waistL = 0.38f to 0.55f, waistR = 0.52f to 0.55f,
                hipL = 0.37f to 0.64f, hipR = 0.53f to 0.64f,
                kneeL = 0.39f to 0.78f, footL = 0.39f to 0.90f,
                kneeR = 0.51f to 0.78f, footR = 0.52f to 0.90f,
                extraStrokes = listOf(
                    line(0.10f, 0.53f, 0.90f, 0.53f, env = true),
                    line(0.10f, 0.32f, 0.90f, 0.32f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_28", number = 28,
            title = "The Staircase Ascent",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Climb grand stairs naturally, trailing one hand lightly along the banister.",
            photographerCue = "Stay 5 steps below and slightly off-center; tilt up gently.",
            tags = listOf("stairs", "travel", "walking", "candid", "architecture"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STAIRS, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.52f, headY = 0.25f, headRx = 0.046f, headRy = 0.058f, gazeDir = -1f,
                shoulderL = 0.43f to 0.35f, shoulderR = 0.61f to 0.34f,
                elbowL = 0.39f to 0.47f, handL = 0.41f to 0.57f,
                elbowR = 0.67f to 0.45f, handR = 0.74f to 0.42f,
                waistL = 0.46f to 0.51f, waistR = 0.58f to 0.50f,
                hipL = 0.45f to 0.60f, hipR = 0.59f to 0.59f,
                kneeL = 0.44f to 0.72f, footL = 0.44f to 0.84f,
                kneeR = 0.59f to 0.77f, footR = 0.61f to 0.90f,
                extraStrokes = listOf(
                    line(0.76f, 0.16f, 0.72f, 0.90f, dashed = true, env = true),
                    line(0.16f, 0.84f, 0.72f, 0.84f, dashed = true, env = true),
                    line(0.18f, 0.74f, 0.73f, 0.74f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_29", number = 29,
            title = "The Golden Hour Silhouette",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Turn into crisp side profile against the low sun; lift chin slightly so jawline reads cleanly.",
            photographerCue = "Position sun directly behind subject; tap bright sky to expose dark silhouette.",
            lightingCue = "Backlight detected — expose for the sky",
            tags = listOf("golden hour", "sunset", "travel", "minimal", "silhouette"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "golden_sunset",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = closeUpBust(
                headX = 0.50f, headY = 0.35f, headRx = 0.105f, headRy = 0.135f, headTilt = -8f, gazeDir = 1f,
                shoulderL = 0.32f to 0.66f, shoulderR = 0.66f to 0.68f,
                extraStrokes = listOf(
                    PoseStroke(oval(0.66f, 0.36f, 0.12f, 0.12f), closed = true, strokeWeight = 0.7f, dashed = true, isEnvironmentHint = true)
                ),
                lightingAngleDeg = 180f
            )
        ),
        PoseItem(
            id = "pose_30", number = 30,
            title = "The Wind-in-Motion",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Face the coastal or hilltop breeze, lightly brush hair back, let sleeves and hem flow.",
            photographerCue = "Stand 6 ft back; use Candid Catch burst as the wind lifts clothing.",
            tags = listOf("travel", "candid", "scenic", "beach", "wind", "golden hour"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = editorialFigure(
                headX = 0.48f, headY = 0.22f, headTilt = -6f, gazeDir = 1f,
                shoulderL = 0.37f to 0.33f, shoulderR = 0.59f to 0.33f,
                elbowL = 0.28f to 0.42f, handL = 0.41f to 0.26f,
                elbowR = 0.65f to 0.47f, handR = 0.67f to 0.59f,
                waistL = 0.41f to 0.51f, waistR = 0.56f to 0.51f,
                hipL = 0.38f to 0.63f, hipR = 0.64f to 0.63f,
                kneeL = 0.43f to 0.77f, footL = 0.42f to 0.90f,
                kneeR = 0.56f to 0.77f, footR = 0.58f to 0.90f,
                extraStrokes = listOf(
                    motionCurve(listOf(0.55f to 0.22f, 0.68f to 0.20f, 0.78f to 0.25f)),
                    motionCurve(listOf(0.62f to 0.56f, 0.76f to 0.54f, 0.85f to 0.58f))
                )
            )
        ),
        PoseItem(
            id = "pose_31", number = 31,
            title = "The Road Leading Lines",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Stand slightly off-center along the road or boardwalk; relax shoulders and face the horizon.",
            photographerCue = "Lower camera slightly so road edges converge behind the subject into the distance.",
            tags = listOf("travel", "scenic", "minimal", "road", "leading lines"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.STREET),
            recommendedLookId = "muted_fuji",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.42f, headY = 0.36f, headRx = 0.038f, headRy = 0.048f,
                shoulderL = 0.35f to 0.44f, shoulderR = 0.49f to 0.44f,
                elbowL = 0.33f to 0.55f, handL = 0.35f to 0.64f,
                elbowR = 0.51f to 0.55f, handR = 0.49f to 0.64f,
                waistL = 0.37f to 0.57f, waistR = 0.47f to 0.57f,
                hipL = 0.36f to 0.64f, hipR = 0.48f to 0.64f,
                kneeL = 0.38f to 0.77f, footL = 0.37f to 0.89f,
                kneeR = 0.46f to 0.77f, footR = 0.47f to 0.89f,
                extraStrokes = listOf(
                    line(0.08f, 0.92f, 0.54f, 0.34f, dashed = true, env = true),
                    line(0.92f, 0.92f, 0.58f, 0.34f, dashed = true, env = true),
                    line(0.06f, 0.34f, 0.94f, 0.34f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_32", number = 32,
            title = "The Ledge Perch",
            category = PoseCategory.TRAVEL_SCENIC,
            subjectCue = "Sit sideways on a scenic wall or rock ledge, let legs dangle freely, look toward the horizon.",
            photographerCue = "Stand back to frame both the drop-off edge and expansive sky.",
            tags = listOf("travel", "sitting", "scenic", "relaxed", "golden hour"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.WALL),
            recommendedLookId = "golden_sunset",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.38f, headY = 0.30f, headRx = 0.048f, headRy = 0.060f, gazeDir = 1f,
                shoulderL = 0.30f to 0.40f, shoulderR = 0.46f to 0.40f,
                elbowL = 0.28f to 0.52f, handL = 0.34f to 0.62f,
                elbowR = 0.49f to 0.52f, handR = 0.48f to 0.62f,
                waistL = 0.33f to 0.55f, waistR = 0.45f to 0.55f,
                hipL = 0.34f to 0.63f, hipR = 0.48f to 0.63f,
                kneeL = 0.56f to 0.65f, footL = 0.58f to 0.84f,
                kneeR = 0.60f to 0.68f, footR = 0.65f to 0.86f,
                extraStrokes = listOf(
                    line(0.10f, 0.64f, 0.54f, 0.64f, env = true),
                    line(0.54f, 0.64f, 0.54f, 0.92f, dashed = true, env = true)
                )
            )
        ),

        // =========================================================================
        // CATEGORY 5: COUPLES & INTIMATE CANDID (33..40)
        // =========================================================================
        PoseItem(
            id = "pose_33", number = 33,
            title = "The Forehead Touch",
            category = PoseCategory.COUPLES,
            subjectCue = "Stand face-to-face close, rest foreheads lightly together, close eyes, hands on waist and chest.",
            photographerCue = "Shoot on 2x portrait at eye level; center the negative space between profiles.",
            tags = listOf("couples", "intimate", "candid", "golden hour", "relaxed"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.WALL, SceneEnvironment.CLOSE_UP),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.44f, headY = 0.25f, headRx = 0.056f, headRy = 0.070f, headTilt = 10f,
                        shoulderL = 0.28f to 0.38f, shoulderR = 0.44f to 0.37f,
                        elbowL = 0.29f to 0.54f, handL = 0.52f to 0.57f,
                        elbowR = 0.45f to 0.52f, handR = 0.56f to 0.50f,
                        waistL = 0.31f to 0.58f, waistR = 0.45f to 0.58f,
                        hipL = 0.30f to 0.72f, hipR = 0.46f to 0.72f,
                        showLegs = false
                    ),
                    editorialFigure(
                        headX = 0.56f, headY = 0.26f, headRx = 0.054f, headRy = 0.068f, headTilt = -10f,
                        shoulderL = 0.56f to 0.38f, shoulderR = 0.72f to 0.39f,
                        elbowL = 0.55f to 0.53f, handL = 0.44f to 0.48f,
                        elbowR = 0.70f to 0.55f, handR = 0.50f to 0.56f,
                        waistL = 0.55f to 0.59f, waistR = 0.69f to 0.59f,
                        hipL = 0.54f to 0.72f, hipR = 0.70f to 0.72f,
                        showLegs = false
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_34", number = 34,
            title = "The Walk & Pull-Back",
            category = PoseCategory.COUPLES,
            subjectCue = "Walk slightly ahead holding hands; glance back with a real laugh while pulling forward.",
            photographerCue = "Follow smoothly at chest level; let Candid Catch capture the peak laugh.",
            tags = listOf("couples", "candid", "walking", "street", "travel"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.38f, headY = 0.24f, headRx = 0.048f, headRy = 0.060f, gazeDir = 1f,
                        shoulderL = 0.29f to 0.34f, shoulderR = 0.47f to 0.35f,
                        elbowL = 0.25f to 0.47f, handL = 0.28f to 0.58f,
                        elbowR = 0.51f to 0.47f, handR = 0.52f to 0.55f,
                        waistL = 0.32f to 0.52f, waistR = 0.44f to 0.52f,
                        hipL = 0.31f to 0.61f, hipR = 0.45f to 0.61f,
                        kneeL = 0.30f to 0.76f, footL = 0.27f to 0.89f,
                        kneeR = 0.45f to 0.76f, footR = 0.47f to 0.88f
                    ),
                    editorialFigure(
                        headX = 0.65f, headY = 0.26f, headRx = 0.045f, headRy = 0.056f, gazeDir = -1f,
                        shoulderL = 0.57f to 0.36f, shoulderR = 0.73f to 0.36f,
                        elbowL = 0.54f to 0.48f, handL = 0.52f to 0.55f,
                        elbowR = 0.76f to 0.48f, handR = 0.74f to 0.59f,
                        waistL = 0.60f to 0.52f, waistR = 0.71f to 0.52f,
                        hipL = 0.59f to 0.61f, hipR = 0.72f to 0.61f,
                        kneeL = 0.58f to 0.75f, footL = 0.56f to 0.87f,
                        kneeR = 0.72f to 0.76f, footR = 0.75f to 0.89f
                    )
                ),
                extraStrokes = listOf(motionCurve(listOf(0.24f to 0.90f, 0.50f to 0.92f, 0.76f to 0.90f)))
            )
        ),
        PoseItem(
            id = "pose_35", number = 35,
            title = "The Shoulder Rest",
            category = PoseCategory.COUPLES,
            subjectCue = "Sit close on a bench, rest one head softly onto your partner's shoulder, angle legs together.",
            photographerCue = "Shoot at seated chest level on 2x lens; keep the bench line level.",
            tags = listOf("couples", "sitting", "relaxed", "bench", "intimate"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.SCENIC_OPEN, SceneEnvironment.STAIRS),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.42f, headY = 0.28f, headRx = 0.050f, headRy = 0.062f,
                        shoulderL = 0.31f to 0.39f, shoulderR = 0.51f to 0.40f,
                        elbowL = 0.28f to 0.53f, handL = 0.36f to 0.63f,
                        elbowR = 0.53f to 0.54f, handR = 0.50f to 0.64f,
                        waistL = 0.34f to 0.56f, waistR = 0.49f to 0.56f,
                        hipL = 0.33f to 0.66f, hipR = 0.50f to 0.66f,
                        kneeL = 0.37f to 0.76f, footL = 0.38f to 0.89f,
                        kneeR = 0.49f to 0.76f, footR = 0.49f to 0.89f
                    ),
                    editorialFigure(
                        headX = 0.54f, headY = 0.34f, headRx = 0.048f, headRy = 0.060f, headTilt = -18f,
                        shoulderL = 0.51f to 0.43f, shoulderR = 0.69f to 0.44f,
                        elbowL = 0.51f to 0.56f, handL = 0.47f to 0.64f,
                        elbowR = 0.72f to 0.56f, handR = 0.66f to 0.66f,
                        waistL = 0.53f to 0.58f, waistR = 0.67f to 0.58f,
                        hipL = 0.52f to 0.66f, hipR = 0.68f to 0.66f,
                        kneeL = 0.55f to 0.76f, footL = 0.56f to 0.89f,
                        kneeR = 0.66f to 0.76f, footR = 0.66f to 0.89f
                    )
                ),
                extraStrokes = listOf(line(0.18f, 0.68f, 0.82f, 0.68f, dashed = true, env = true))
            )
        ),
        PoseItem(
            id = "pose_36", number = 36,
            title = "The Back-Hug Sway",
            category = PoseCategory.COUPLES,
            subjectCue = "Embrace from behind with arms wrapped softly at the waist, cheeks close, gaze slightly off-lens.",
            photographerCue = "Step back 5 ft at chest height; gently prompt a slow sway for relaxed shoulders.",
            tags = listOf("couples", "intimate", "candid", "golden hour"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.WALL),
            recommendedLookId = "golden_sunset",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.46f, headY = 0.22f, headRx = 0.052f, headRy = 0.064f, headTilt = 6f,
                        shoulderL = 0.34f to 0.33f, shoulderR = 0.58f to 0.34f,
                        elbowL = 0.31f to 0.49f, handL = 0.50f to 0.55f,
                        elbowR = 0.62f to 0.49f, handR = 0.46f to 0.54f,
                        waistL = 0.38f to 0.53f, waistR = 0.55f to 0.53f,
                        hipL = 0.37f to 0.66f, hipR = 0.56f to 0.66f,
                        showLegs = false
                    ),
                    editorialFigure(
                        headX = 0.54f, headY = 0.28f, headRx = 0.050f, headRy = 0.062f, headTilt = -8f, gazeDir = 1f,
                        shoulderL = 0.42f to 0.39f, shoulderR = 0.64f to 0.40f,
                        elbowL = 0.40f to 0.52f, handL = 0.48f to 0.56f,
                        elbowR = 0.66f to 0.53f, handR = 0.56f to 0.58f,
                        waistL = 0.45f to 0.56f, waistR = 0.61f to 0.56f,
                        hipL = 0.44f to 0.69f, hipR = 0.62f to 0.69f,
                        showLegs = false
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_37", number = 37,
            title = "The Candid Whisper",
            category = PoseCategory.COUPLES,
            subjectCue = "Lean in and whisper something genuinely funny in your partner's ear to trigger a real laugh.",
            photographerCue = "Frame chest-up on 2x; trigger Candid Catch burst as the smile breaks.",
            tags = listOf("couples", "candid", "laughing", "intimate"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.CAFE_TABLE, SceneEnvironment.CLOSE_UP, SceneEnvironment.STREET),
            recommendedLookId = "soft_daylight",
            lensHint = LensHint.PORTRAIT_2X,
            isKineticBurst = true,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.42f, headY = 0.29f, headRx = 0.062f, headRy = 0.078f, headTilt = 16f, gazeDir = 1f,
                        shoulderL = 0.24f to 0.44f, shoulderR = 0.46f to 0.42f,
                        elbowL = 0.22f to 0.62f, handL = 0.36f to 0.66f,
                        elbowR = 0.47f to 0.58f, handR = 0.56f to 0.56f,
                        waistL = 0.27f to 0.68f, waistR = 0.46f to 0.68f,
                        hipL = 0.27f to 0.76f, hipR = 0.47f to 0.76f,
                        showLegs = false
                    ),
                    editorialFigure(
                        headX = 0.59f, headY = 0.27f, headRx = 0.060f, headRy = 0.076f, headTilt = -8f,
                        shoulderL = 0.50f to 0.42f, shoulderR = 0.74f to 0.43f,
                        elbowL = 0.50f to 0.59f, handL = 0.56f to 0.65f,
                        elbowR = 0.76f to 0.60f, handR = 0.67f to 0.68f,
                        waistL = 0.52f to 0.68f, waistR = 0.71f to 0.68f,
                        hipL = 0.51f to 0.76f, hipR = 0.72f to 0.76f,
                        showLegs = false
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_38", number = 38,
            title = "The Nose-to-Cheek",
            category = PoseCategory.COUPLES,
            subjectCue = "One partner gazes softly at the lens while the other nuzzles their cheek from the side.",
            photographerCue = "Move closer on 2x portrait lens; lock eye-line on the partner facing camera.",
            tags = listOf("couples", "intimate", "portrait", "close-up"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CLOSE_UP, SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = combineSpecs(
                listOf(
                    closeUpBust(
                        headX = 0.41f, headY = 0.33f, headRx = 0.088f, headRy = 0.112f, headTilt = 14f, gazeDir = 1f,
                        shoulderL = 0.16f to 0.65f, shoulderR = 0.48f to 0.62f
                    ),
                    closeUpBust(
                        headX = 0.59f, headY = 0.32f, headRx = 0.092f, headRy = 0.116f, headTilt = -4f,
                        shoulderL = 0.48f to 0.63f, shoulderR = 0.84f to 0.66f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_39", number = 39,
            title = "The Side-by-Side Stride",
            category = PoseCategory.COUPLES,
            subjectCue = "Walk arm-in-arm down the street, looking at each other mid-conversation instead of the lens.",
            photographerCue = "Walk 7 ft ahead at waist height; frame full outfits cleanly.",
            tags = listOf("couples", "walking", "candid", "street"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.39f, headY = 0.22f, headRx = 0.046f, headRy = 0.058f, gazeDir = 1f,
                        shoulderL = 0.30f to 0.33f, shoulderR = 0.48f to 0.33f,
                        elbowL = 0.27f to 0.46f, handL = 0.29f to 0.57f,
                        elbowR = 0.50f to 0.46f, handR = 0.49f to 0.55f,
                        waistL = 0.33f to 0.51f, waistR = 0.45f to 0.51f,
                        hipL = 0.32f to 0.60f, hipR = 0.46f to 0.60f,
                        kneeL = 0.33f to 0.76f, footL = 0.31f to 0.90f,
                        kneeR = 0.45f to 0.74f, footR = 0.47f to 0.86f
                    ),
                    editorialFigure(
                        headX = 0.61f, headY = 0.23f, headRx = 0.046f, headRy = 0.058f, gazeDir = -1f,
                        shoulderL = 0.52f to 0.34f, shoulderR = 0.70f to 0.34f,
                        elbowL = 0.50f to 0.46f, handL = 0.51f to 0.55f,
                        elbowR = 0.73f to 0.47f, handR = 0.71f to 0.58f,
                        waistL = 0.55f to 0.51f, waistR = 0.67f to 0.51f,
                        hipL = 0.54f to 0.60f, hipR = 0.68f to 0.60f,
                        kneeL = 0.55f to 0.75f, footL = 0.53f to 0.87f,
                        kneeR = 0.67f to 0.76f, footR = 0.69f to 0.90f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_40", number = 40,
            title = "The Mirror Two-Shot",
            category = PoseCategory.COUPLES,
            subjectCue = "Stand close before a full mirror; one holds phone at chest height while the other leans in.",
            photographerCue = "Keep phone strictly vertical so mirror edges stay straight.",
            tags = listOf("couples", "mirror", "relaxed", "outfit"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.MIRROR),
            recommendedLookId = "vintage_90s_flash",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.41f, headY = 0.24f, headRx = 0.048f, headRy = 0.060f,
                        shoulderL = 0.31f to 0.35f, shoulderR = 0.50f to 0.35f,
                        elbowL = 0.29f to 0.49f, handL = 0.39f to 0.42f,
                        elbowR = 0.52f to 0.48f, handR = 0.47f to 0.43f,
                        waistL = 0.34f to 0.52f, waistR = 0.47f to 0.52f,
                        hipL = 0.33f to 0.62f, hipR = 0.48f to 0.62f,
                        kneeL = 0.35f to 0.77f, footL = 0.34f to 0.90f,
                        kneeR = 0.46f to 0.77f, footR = 0.47f to 0.90f
                    ),
                    editorialFigure(
                        headX = 0.58f, headY = 0.27f, headRx = 0.046f, headRy = 0.058f, headTilt = -10f,
                        shoulderL = 0.50f to 0.37f, shoulderR = 0.68f to 0.38f,
                        elbowL = 0.49f to 0.50f, handL = 0.46f to 0.56f,
                        elbowR = 0.71f to 0.51f, handR = 0.68f to 0.61f,
                        waistL = 0.53f to 0.54f, waistR = 0.65f to 0.54f,
                        hipL = 0.52f to 0.63f, hipR = 0.66f to 0.63f,
                        kneeL = 0.54f to 0.77f, footL = 0.53f to 0.90f,
                        kneeR = 0.65f to 0.77f, footR = 0.67f to 0.90f
                    )
                ),
                extraStrokes = listOf(
                    propRect(0.14f, 0.08f, 0.72f, 0.84f, dashed = true),
                    propRect(0.40f, 0.37f, 0.06f, 0.10f)
                )
            )
        ),

        // =========================================================================
        // CATEGORY 6: FRIENDS & SMALL GROUPS (41..48)
        // =========================================================================
        PoseItem(
            id = "pose_41", number = 41,
            title = "The Staggered Triangle (3–4)",
            category = PoseCategory.GROUPS,
            subjectCue = "Stagger heights—one seated low, one leaning mid, one standing tall—forming clean triangles.",
            photographerCue = "Step back 7 ft at chest height; avoid flat horizontal head lines.",
            tags = listOf("group", "friends", "editorial", "confident"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.STAIRS, SceneEnvironment.STREET),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.50f, headY = 0.21f, headRx = 0.044f, headRy = 0.055f,
                        shoulderL = 0.41f to 0.31f, shoulderR = 0.59f to 0.31f,
                        elbowL = 0.39f to 0.44f, handL = 0.42f to 0.54f,
                        elbowR = 0.61f to 0.44f, handR = 0.58f to 0.54f,
                        waistL = 0.44f to 0.50f, waistR = 0.56f to 0.50f,
                        hipL = 0.43f to 0.60f, hipR = 0.57f to 0.60f,
                        kneeL = 0.45f to 0.76f, footL = 0.44f to 0.89f,
                        kneeR = 0.55f to 0.76f, footR = 0.56f to 0.89f
                    ),
                    editorialFigure(
                        headX = 0.28f, headY = 0.32f, headRx = 0.042f, headRy = 0.052f,
                        shoulderL = 0.20f to 0.42f, shoulderR = 0.36f to 0.42f,
                        elbowL = 0.18f to 0.54f, handL = 0.22f to 0.62f,
                        elbowR = 0.38f to 0.54f, handR = 0.35f to 0.63f,
                        waistL = 0.22f to 0.58f, waistR = 0.34f to 0.58f,
                        hipL = 0.21f to 0.67f, hipR = 0.35f to 0.67f,
                        kneeL = 0.23f to 0.79f, footL = 0.22f to 0.90f,
                        kneeR = 0.34f to 0.79f, footR = 0.35f to 0.90f
                    ),
                    editorialFigure(
                        headX = 0.72f, headY = 0.38f, headRx = 0.042f, headRy = 0.052f,
                        shoulderL = 0.64f to 0.48f, shoulderR = 0.80f to 0.48f,
                        elbowL = 0.62f to 0.60f, handL = 0.66f to 0.68f,
                        elbowR = 0.82f to 0.60f, handR = 0.78f to 0.68f,
                        waistL = 0.66f to 0.63f, waistR = 0.78f to 0.63f,
                        hipL = 0.65f to 0.71f, hipR = 0.79f to 0.71f,
                        kneeL = 0.63f to 0.78f, footL = 0.65f to 0.90f,
                        kneeR = 0.78f to 0.78f, footR = 0.77f to 0.90f
                    )
                ),
                extraStrokes = listOf(
                    PoseStroke(
                        points = listOf(NormalizedPoint(0.50f, 0.21f), NormalizedPoint(0.28f, 0.32f), NormalizedPoint(0.72f, 0.38f)),
                        closed = true, strokeWeight = 0.6f, dashed = true, isEnvironmentHint = true
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_42", number = 42,
            title = "The Shoulder-Link Walk",
            category = PoseCategory.GROUPS,
            subjectCue = "Walk abreast down a wide sidewalk with arms draped over shoulders, laughing mid-stride.",
            photographerCue = "Switch to 1x wide, walk ahead 8 ft, shoot continuous Candid Catch burst.",
            tags = listOf("group", "friends", "walking", "candid", "street"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.28f, headY = 0.25f, headRx = 0.042f, headRy = 0.054f,
                        shoulderL = 0.20f to 0.35f, shoulderR = 0.36f to 0.35f,
                        elbowL = 0.17f to 0.48f, handL = 0.19f to 0.58f,
                        elbowR = 0.42f to 0.36f, handR = 0.48f to 0.35f,
                        waistL = 0.22f to 0.52f, waistR = 0.34f to 0.52f,
                        hipL = 0.21f to 0.61f, hipR = 0.35f to 0.61f,
                        kneeL = 0.22f to 0.76f, footL = 0.20f to 0.89f,
                        kneeR = 0.34f to 0.74f, footR = 0.36f to 0.86f
                    ),
                    editorialFigure(
                        headX = 0.50f, headY = 0.24f, headRx = 0.042f, headRy = 0.054f,
                        shoulderL = 0.42f to 0.34f, shoulderR = 0.58f to 0.34f,
                        elbowL = 0.37f to 0.36f, handL = 0.32f to 0.35f,
                        elbowR = 0.63f to 0.36f, handR = 0.68f to 0.35f,
                        waistL = 0.44f to 0.51f, waistR = 0.56f to 0.51f,
                        hipL = 0.43f to 0.60f, hipR = 0.57f to 0.60f,
                        kneeL = 0.45f to 0.76f, footL = 0.43f to 0.89f,
                        kneeR = 0.55f to 0.74f, footR = 0.57f to 0.86f
                    ),
                    editorialFigure(
                        headX = 0.72f, headY = 0.25f, headRx = 0.042f, headRy = 0.054f,
                        shoulderL = 0.64f to 0.35f, shoulderR = 0.80f to 0.35f,
                        elbowL = 0.58f to 0.36f, handL = 0.52f to 0.35f,
                        elbowR = 0.83f to 0.48f, handR = 0.81f to 0.58f,
                        waistL = 0.66f to 0.52f, waistR = 0.78f to 0.52f,
                        hipL = 0.65f to 0.61f, hipR = 0.79f to 0.61f,
                        kneeL = 0.66f to 0.75f, footL = 0.64f to 0.87f,
                        kneeR = 0.78f to 0.76f, footR = 0.80f to 0.89f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_43", number = 43,
            title = "The High-Angle Huddle",
            category = PoseCategory.GROUPS,
            subjectCue = "Form a tight circle, lean heads inward together, and smile up toward the overhead lens.",
            photographerCue = "Raise phone high on 0.5x wide lens angled straight down into the huddle.",
            tags = listOf("group", "friends", "candid", "high-angle", "fun"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "vintage_90s_flash",
            lensHint = LensHint.ULTRA_WIDE_05X,
            vectorSpec = com.example.model.PoseVectorSpec(
                strokes = listOf(
                    PoseStroke(oval(0.50f, 0.28f, 0.085f, 0.095f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.28f, 0.46f, 0.085f, 0.095f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.72f, 0.46f, 0.085f, 0.095f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.50f, 0.66f, 0.085f, 0.095f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.50f, 0.47f, 0.34f, 0.34f), closed = true, strokeWeight = 0.7f, dashed = true, isEnvironmentHint = true)
                ),
                ghostPolygons = listOf(
                    oval(0.50f, 0.28f, 0.085f, 0.095f),
                    oval(0.28f, 0.46f, 0.085f, 0.095f),
                    oval(0.72f, 0.46f, 0.085f, 0.095f),
                    oval(0.50f, 0.66f, 0.085f, 0.095f)
                ),
                eyeLineY = 0.46f,
                targetCenterX = 0.50f,
                targetCenterY = 0.47f,
                targetBoxWidth = 0.64f,
                targetBoxHeight = 0.58f
            )
        ),
        PoseItem(
            id = "pose_44", number = 44,
            title = "The Staircase Tier",
            category = PoseCategory.GROUPS,
            subjectCue = "Spread casually across 3–4 steps—mix seated and standing, everyone angled slightly inward.",
            photographerCue = "Stand 6 ft back from the base of the steps; keep horizontal steps level.",
            tags = listOf("group", "friends", "stairs", "sitting", "relaxed"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.STAIRS, SceneEnvironment.ARCHITECTURE),
            recommendedLookId = "muted_fuji",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.35f, headY = 0.24f, headRx = 0.042f, headRy = 0.052f,
                        shoulderL = 0.27f to 0.34f, shoulderR = 0.43f to 0.34f,
                        elbowL = 0.25f to 0.47f, handL = 0.29f to 0.56f,
                        elbowR = 0.45f to 0.47f, handR = 0.42f to 0.56f,
                        waistL = 0.30f to 0.50f, waistR = 0.41f to 0.50f,
                        hipL = 0.29f to 0.58f, hipR = 0.42f to 0.58f,
                        kneeL = 0.31f to 0.68f, footL = 0.31f to 0.78f,
                        kneeR = 0.40f to 0.68f, footR = 0.41f to 0.78f
                    ),
                    editorialFigure(
                        headX = 0.62f, headY = 0.30f, headRx = 0.042f, headRy = 0.052f,
                        shoulderL = 0.54f to 0.40f, shoulderR = 0.70f to 0.40f,
                        elbowL = 0.52f to 0.52f, handL = 0.56f to 0.60f,
                        elbowR = 0.72f to 0.52f, handR = 0.68f to 0.60f,
                        waistL = 0.56f to 0.55f, waistR = 0.68f to 0.55f,
                        hipL = 0.55f to 0.64f, hipR = 0.69f to 0.64f,
                        kneeL = 0.56f to 0.74f, footL = 0.55f to 0.85f,
                        kneeR = 0.68f to 0.74f, footR = 0.69f to 0.85f
                    ),
                    editorialFigure(
                        headX = 0.47f, headY = 0.44f, headRx = 0.042f, headRy = 0.052f,
                        shoulderL = 0.39f to 0.54f, shoulderR = 0.55f to 0.54f,
                        elbowL = 0.37f to 0.66f, handL = 0.42f to 0.73f,
                        elbowR = 0.57f to 0.66f, handR = 0.52f to 0.73f,
                        waistL = 0.41f to 0.68f, waistR = 0.53f to 0.68f,
                        hipL = 0.40f to 0.76f, hipR = 0.54f to 0.76f,
                        kneeL = 0.41f to 0.82f, footL = 0.42f to 0.91f,
                        kneeR = 0.53f to 0.82f, footR = 0.52f to 0.91f
                    )
                ),
                extraStrokes = listOf(
                    line(0.14f, 0.58f, 0.86f, 0.58f, dashed = true, env = true),
                    line(0.14f, 0.72f, 0.86f, 0.72f, dashed = true, env = true),
                    line(0.14f, 0.86f, 0.86f, 0.86f, dashed = true, env = true)
                )
            )
        ),
        PoseItem(
            id = "pose_45", number = 45,
            title = "The Table Toast",
            category = PoseCategory.GROUPS,
            subjectCue = "Lean in slightly around the café or dinner table and raise glasses toward the center.",
            photographerCue = "Stand at the head of the table, angle gently down to include all glasses.",
            tags = listOf("group", "friends", "cafe", "sitting", "candid"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "warm_espresso",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.27f, headY = 0.30f, headRx = 0.052f, headRy = 0.064f, gazeDir = 1f,
                        shoulderL = 0.16f to 0.43f, shoulderR = 0.36f to 0.42f,
                        elbowL = 0.15f to 0.58f, handL = 0.24f to 0.66f,
                        elbowR = 0.39f to 0.55f, handR = 0.47f to 0.50f,
                        waistL = 0.18f to 0.65f, waistR = 0.35f to 0.65f,
                        hipL = 0.18f to 0.72f, hipR = 0.36f to 0.72f,
                        showLegs = false
                    ),
                    editorialFigure(
                        headX = 0.73f, headY = 0.30f, headRx = 0.052f, headRy = 0.064f, gazeDir = -1f,
                        shoulderL = 0.64f to 0.42f, shoulderR = 0.84f to 0.43f,
                        elbowL = 0.61f to 0.55f, handL = 0.53f to 0.50f,
                        elbowR = 0.85f to 0.58f, handR = 0.76f to 0.66f,
                        waistL = 0.65f to 0.65f, waistR = 0.82f to 0.65f,
                        hipL = 0.64f to 0.72f, hipR = 0.82f to 0.72f,
                        showLegs = false
                    )
                ),
                extraStrokes = listOf(
                    line(0.10f, 0.72f, 0.90f, 0.72f, env = true),
                    propRect(0.45f, 0.46f, 0.04f, 0.08f),
                    propRect(0.51f, 0.46f, 0.04f, 0.08f)
                )
            )
        ),
        PoseItem(
            id = "pose_46", number = 46,
            title = "The Back-to-Back Duo",
            category = PoseCategory.GROUPS,
            subjectCue = "Stand shoulder-to-shoulder or back-to-back, arms lightly crossed or tucked in pockets.",
            photographerCue = "Frame cleanly against a stark wall at waist height for editorial symmetry.",
            tags = listOf("group", "friends", "editorial", "confident", "wall"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.STREET),
            recommendedLookId = "urban_mono",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = combineSpecs(
                listOf(
                    editorialFigure(
                        headX = 0.41f, headY = 0.22f, headRx = 0.048f, headRy = 0.060f, gazeDir = -1f,
                        shoulderL = 0.31f to 0.33f, shoulderR = 0.49f to 0.33f,
                        elbowL = 0.28f to 0.46f, handL = 0.38f to 0.48f,
                        elbowR = 0.51f to 0.46f, handR = 0.42f to 0.48f,
                        waistL = 0.34f to 0.51f, waistR = 0.47f to 0.51f,
                        hipL = 0.33f to 0.61f, hipR = 0.48f to 0.61f,
                        kneeL = 0.35f to 0.76f, footL = 0.34f to 0.90f,
                        kneeR = 0.46f to 0.76f, footR = 0.47f to 0.90f
                    ),
                    editorialFigure(
                        headX = 0.59f, headY = 0.22f, headRx = 0.048f, headRy = 0.060f, gazeDir = 1f,
                        shoulderL = 0.51f to 0.33f, shoulderR = 0.69f to 0.33f,
                        elbowL = 0.49f to 0.46f, handL = 0.58f to 0.48f,
                        elbowR = 0.72f to 0.46f, handR = 0.62f to 0.48f,
                        waistL = 0.53f to 0.51f, waistR = 0.66f to 0.51f,
                        hipL = 0.52f to 0.61f, hipR = 0.67f to 0.61f,
                        kneeL = 0.54f to 0.76f, footL = 0.53f to 0.90f,
                        kneeR = 0.65f to 0.76f, footR = 0.66f to 0.90f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_47", number = 47,
            title = "The Candid Pile-In",
            category = PoseCategory.GROUPS,
            subjectCue = "Lean tightly into the center chest-up at playful angles—zero stiff upright shoulders.",
            photographerCue = "Fill the entire frame with faces at eye level; shoot rapid candid frames.",
            tags = listOf("group", "friends", "candid", "close-up"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.CLOSE_UP, SceneEnvironment.CAFE_TABLE, SceneEnvironment.LOW_LIGHT),
            recommendedLookId = "vintage_90s_flash",
            lensHint = LensHint.NATURAL_1X,
            isKineticBurst = true,
            vectorSpec = combineSpecs(
                listOf(
                    closeUpBust(
                        headX = 0.32f, headY = 0.38f, headRx = 0.082f, headRy = 0.104f, headTilt = 14f,
                        shoulderL = 0.12f to 0.68f, shoulderR = 0.44f to 0.66f
                    ),
                    closeUpBust(
                        headX = 0.52f, headY = 0.30f, headRx = 0.082f, headRy = 0.104f, headTilt = -4f,
                        shoulderL = 0.36f to 0.64f, shoulderR = 0.68f to 0.64f
                    ),
                    closeUpBust(
                        headX = 0.70f, headY = 0.41f, headRx = 0.082f, headRy = 0.104f, headTilt = -16f,
                        shoulderL = 0.56f to 0.68f, shoulderR = 0.88f to 0.70f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_48", number = 48,
            title = "The Low-Angle Sky Crew",
            category = PoseCategory.GROUPS,
            subjectCue = "Lean directly over the ground-level phone in a tight ring against the open sky.",
            photographerCue = "Set 3s timer or Auto-Shutter, place phone face-up on 0.5x wide lens.",
            tags = listOf("group", "friends", "low-angle", "sky", "fun"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.SCENIC_OPEN, SceneEnvironment.STREET),
            recommendedLookId = "cool_blue_hour",
            lensHint = LensHint.ULTRA_WIDE_05X,
            vectorSpec = com.example.model.PoseVectorSpec(
                strokes = listOf(
                    PoseStroke(oval(0.50f, 0.22f, 0.09f, 0.10f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.22f, 0.48f, 0.09f, 0.10f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.78f, 0.48f, 0.09f, 0.10f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.36f, 0.74f, 0.09f, 0.10f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.64f, 0.74f, 0.09f, 0.10f), closed = true, strokeWeight = 1.05f),
                    PoseStroke(oval(0.50f, 0.50f, 0.14f, 0.14f), closed = true, strokeWeight = 0.65f, dashed = true, isEnvironmentHint = true)
                ),
                ghostPolygons = listOf(
                    oval(0.50f, 0.22f, 0.09f, 0.10f),
                    oval(0.22f, 0.48f, 0.09f, 0.10f),
                    oval(0.78f, 0.48f, 0.09f, 0.10f),
                    oval(0.36f, 0.74f, 0.09f, 0.10f),
                    oval(0.64f, 0.74f, 0.09f, 0.10f)
                ),
                eyeLineY = 0.48f,
                targetCenterX = 0.50f,
                targetCenterY = 0.48f,
                targetBoxWidth = 0.76f,
                targetBoxHeight = 0.72f
            )
        ),

        // =========================================================================
        // CATEGORY 7: SELFIES, MIRROR & CLOSE-UP PORTRAITS (49..56)
        // =========================================================================
        PoseItem(
            id = "pose_49", number = 49,
            title = "The Natural Three-Quarter Selfie",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Turn face 25° sideways, extend chin subtly forward and down for a crisp natural jawline.",
            photographerCue = "Hold front camera slightly above eye level; align eyes on the upper-third line.",
            tags = listOf("selfie", "portrait", "minimal", "relaxed", "close-up"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CLOSE_UP, SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "soft_daylight",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = closeUpBust(
                headX = 0.52f, headY = 0.34f, headRx = 0.115f, headRy = 0.148f, headTilt = -6f, gazeDir = -1f,
                shoulderL = 0.22f to 0.68f, shoulderR = 0.76f to 0.64f
            )
        ),
        PoseItem(
            id = "pose_50", number = 50,
            title = "The Half-Face Mirror Frame",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Hold phone casually near lower cheek or chest, shift weight to back hip, angle front foot out.",
            photographerCue = "Keep phone vertical so the mirror frame stays parallel to screen edges.",
            tags = listOf("mirror", "selfie", "outfit", "minimal", "shy"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.MIRROR),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.50f, headY = 0.22f, headRx = 0.052f, headRy = 0.064f,
                shoulderL = 0.39f to 0.33f, shoulderR = 0.61f to 0.34f,
                elbowL = 0.34f to 0.46f, handL = 0.46f to 0.33f,
                elbowR = 0.66f to 0.48f, handR = 0.62f to 0.59f,
                waistL = 0.42f to 0.51f, waistR = 0.57f to 0.51f,
                hipL = 0.40f to 0.61f, hipR = 0.59f to 0.60f,
                kneeL = 0.42f to 0.76f, footL = 0.41f to 0.90f,
                kneeR = 0.59f to 0.75f, footR = 0.63f to 0.89f,
                extraStrokes = listOf(
                    propRect(0.45f, 0.24f, 0.07f, 0.12f),
                    propRect(0.15f, 0.08f, 0.70f, 0.84f, dashed = true)
                )
            )
        ),
        PoseItem(
            id = "pose_51", number = 51,
            title = "The Sunbeam Close-Up",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Let a diagonal stripe of window sunlight cross your eyes and cheekbone; keep expression calm.",
            photographerCue = "Tap the lit cheekbone to lock exposure so shadows drop into rich cinema depth.",
            lightingCue = "Angle cheekbone into the direct sun stripe",
            tags = listOf("selfie", "portrait", "sunlight", "golden hour", "editorial"),
            vibe = "Minimal",
            scenes = listOf(SceneEnvironment.CLOSE_UP, SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "golden_sunset",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = closeUpBust(
                headX = 0.50f, headY = 0.38f, headRx = 0.135f, headRy = 0.175f, headTilt = 5f,
                shoulderL = 0.20f to 0.74f, shoulderR = 0.80f to 0.74f,
                extraStrokes = listOf(
                    line(0.12f, 0.22f, 0.88f, 0.46f, dashed = true, env = true),
                    line(0.12f, 0.36f, 0.88f, 0.60f, dashed = true, env = true)
                ),
                lightingAngleDeg = 25f
            )
        ),
        PoseItem(
            id = "pose_52", number = 52,
            title = "The Hand-Near-Collarbone",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Rest one hand lightly near collarbone, neck, or hair—keep fingers softly curved, never flat.",
            photographerCue = "Frame tightly on 2x portrait at eye level; focus sharp on the near eye.",
            tags = listOf("selfie", "portrait", "hands", "editorial", "close-up"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.CLOSE_UP),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = closeUpBust(
                headX = 0.50f, headY = 0.33f, headRx = 0.115f, headRy = 0.145f, headTilt = -6f,
                shoulderL = 0.23f to 0.64f, shoulderR = 0.77f to 0.64f,
                extraStrokes = listOf(
                    PoseStroke(
                        points = listOf(
                            NormalizedPoint(0.28f, 0.86f),
                            NormalizedPoint(0.36f, 0.66f),
                            NormalizedPoint(0.44f, 0.53f),
                            NormalizedPoint(0.49f, 0.50f)
                        ),
                        strokeWeight = 0.95f
                    )
                )
            )
        ),
        PoseItem(
            id = "pose_53", number = 53,
            title = "The Looking-Down Introvert",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Cast eyes softly downward toward your coffee, hands, or shoes; exhale and drop shoulders.",
            photographerCue = "Hold slightly above eye level; give calm breathing room above the head.",
            tags = listOf("shy", "selfie", "portrait", "minimal", "relaxed", "candid"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.CLOSE_UP, SceneEnvironment.CAFE_TABLE),
            recommendedLookId = "soft_window_matte",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = closeUpBust(
                headX = 0.50f, headY = 0.38f, headRx = 0.112f, headRy = 0.142f, headTilt = 10f,
                shoulderL = 0.24f to 0.68f, shoulderR = 0.76f to 0.68f,
                extraStrokes = listOf(
                    PoseStroke(arc(0.46f, 0.40f, 0.025f, 0.014f, 0f, 180f), strokeWeight = 0.8f),
                    PoseStroke(arc(0.55f, 0.40f, 0.025f, 0.014f, 0f, 180f), strokeWeight = 0.8f)
                )
            )
        ),
        PoseItem(
            id = "pose_54", number = 54,
            title = "The Seated Mirror Outfit Check",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Sit on a low stool or floor before a mirror, raise one knee, hold phone effortlessly at knee level.",
            photographerCue = "Tilt mirror phone slightly back to keep legs elongated and centered.",
            tags = listOf("mirror", "sitting", "selfie", "outfit", "relaxed"),
            vibe = "Relaxed",
            scenes = listOf(SceneEnvironment.MIRROR),
            recommendedLookId = "warm_kodak",
            lensHint = LensHint.NATURAL_1X,
            vectorSpec = editorialFigure(
                headX = 0.46f, headY = 0.29f, headRx = 0.052f, headRy = 0.064f,
                shoulderL = 0.36f to 0.40f, shoulderR = 0.56f to 0.40f,
                elbowL = 0.31f to 0.54f, handL = 0.44f to 0.56f,
                elbowR = 0.61f to 0.54f, handR = 0.66f to 0.72f,
                waistL = 0.39f to 0.56f, waistR = 0.53f to 0.56f,
                hipL = 0.38f to 0.66f, hipR = 0.55f to 0.66f,
                kneeL = 0.45f to 0.58f, footL = 0.48f to 0.84f,
                kneeR = 0.66f to 0.74f, footR = 0.59f to 0.87f,
                extraStrokes = listOf(
                    propRect(0.42f, 0.48f, 0.06f, 0.11f),
                    propRect(0.14f, 0.10f, 0.72f, 0.82f, dashed = true)
                )
            )
        ),
        PoseItem(
            id = "pose_55", number = 55,
            title = "The Soft Shoulder Peek",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Lift near shoulder gently toward your chin, keep lips relaxed, give a soft direct gaze into lens.",
            photographerCue = "Shoot tight at eye level on 2x or front camera; keep background uncluttered.",
            tags = listOf("selfie", "portrait", "intimate", "confident", "close-up"),
            vibe = "Confident",
            scenes = listOf(SceneEnvironment.CLOSE_UP),
            recommendedLookId = "crisp_editorial",
            lensHint = LensHint.PORTRAIT_2X,
            vectorSpec = closeUpBust(
                headX = 0.52f, headY = 0.35f, headRx = 0.12f, headRy = 0.15f, headTilt = -11f,
                shoulderL = 0.25f to 0.52f, shoulderR = 0.77f to 0.68f
            )
        ),
        PoseItem(
            id = "pose_56", number = 56,
            title = "The Rear-Camera 0.5x Wide Selfie",
            category = PoseCategory.SELFIES_MIRROR,
            subjectCue = "Extend arm high with the ultra-wide lens slightly above head height; lean in with playful energy.",
            photographerCue = "Switch to 0.5x wide lens; let Auto-Shutter fire when your face centers in the ring.",
            tags = listOf("selfie", "wide", "candid", "street", "fun"),
            vibe = "Candid",
            scenes = listOf(SceneEnvironment.STREET, SceneEnvironment.LOW_LIGHT, SceneEnvironment.SCENIC_OPEN),
            recommendedLookId = "vintage_90s_flash",
            lensHint = LensHint.ULTRA_WIDE_05X,
            vectorSpec = closeUpBust(
                headX = 0.50f, headY = 0.38f, headRx = 0.145f, headRy = 0.175f, headTilt = 9f,
                shoulderL = 0.28f to 0.68f, shoulderR = 0.72f to 0.65f,
                extraStrokes = listOf(
                    PoseStroke(
                        points = listOf(NormalizedPoint(0.72f, 0.65f), NormalizedPoint(0.86f, 0.42f), NormalizedPoint(0.92f, 0.18f)),
                        strokeWeight = 0.9f
                    )
                )
            )
        )
    )

    private val featuredShowcaseIds: List<String> = listOf(
        "pose_02", // The Crosswalk Glance (street)
        "pose_24", // The Staircase Cascade (stairs)
        "pose_17", // The Window Light Gaze (cafe)
        "pose_27", // The Balcony Horizon (scenic sunset)
        "pose_44", // The Staircase Tier (group)
        "pose_09", // The Low-Angle Power Stance (editorial)
        "pose_26", // The Framing Archway (architecture)
        "pose_34", // The Walk & Pull-Back (couple)
        "pose_50", // The Half-Face Mirror Frame (mirror)
        "pose_51"  // The Sunbeam Close-Up (selfie portrait)
    )

    val poses: List<PoseItem> = rawPoses.map { pose ->
        pose.copy(
            samplePhotoRes = resolveSamplePhotoRes(pose),
            vectorSpec = ReferenceContours.forPose(pose.id, pose.vectorSpec)
        )
    }

    private fun resolveSamplePhotoRes(pose: PoseItem): Int = when (pose.id) {
        // Category 1: Solo Casual & Everyday Street (1..8)
        "pose_01" -> R.drawable.pose_01_stride_1796832245913
        "pose_02" -> R.drawable.img_pose_ref_street_1796807031163
        "pose_03" -> R.drawable.img_pose_ref_editorial_1796807031662
        "pose_04" -> R.drawable.pose_04_collar_1796832244513
        "pose_05" -> R.drawable.pose_05_curb_1796832247014
        "pose_06" -> R.drawable.pose_06_backstroll_1796832245690
        "pose_07" -> R.drawable.pose_07_railing_1796832247705
        "pose_08" -> R.drawable.pose_08_coffee_1796832249043

        // Category 2: Editorial & High-Contrast Fashion (9..16)
        "pose_09" -> R.drawable.pose_09_power_1796832275213
        "pose_10" -> R.drawable.pose_10_shoulder_1796832251220
        "pose_11" -> R.drawable.pose_11_negspace_1796832275280
        "pose_12" -> R.drawable.pose_12_coatdrape_1796832303585
        "pose_13" -> R.drawable.pose_13_asymlean_1796832278039
        "pose_14" -> R.drawable.pose_14_motionturn_1796832277499
        "pose_15" -> R.drawable.pose_15_stool_1796832277390
        "pose_16" -> R.drawable.pose_16_flashsnap_1796832277896

        // Category 3: Café, Indoor & Seated Lifestyle (17..24)
        "pose_17" -> R.drawable.pose_17_windowgaze_1796832280020
        "pose_18" -> R.drawable.pose_18_cuphands_1796832304305
        "pose_19" -> R.drawable.img_pose_ref_cafe_1796807032808
        "pose_20" -> R.drawable.pose_20_tablereach_1796832304906
        "pose_21" -> R.drawable.pose_21_armchair_1796832305946
        "pose_22" -> R.drawable.pose_22_bookpeek_1796832307642
        "pose_23" -> R.drawable.pose_23_floorcross_1796832309899
        "pose_24" -> R.drawable.img_pose_ref_stairs_1796807073706

        // Category 4: Travel, Architecture & Scenic (25..32)
        "pose_25" -> R.drawable.pose_25_giantworld_1796832308565
        "pose_26" -> R.drawable.img_pose_ref_archway_1796807070006
        "pose_27" -> R.drawable.img_pose_ref_travel_1796807032345
        "pose_28" -> R.drawable.pose_28_stairascent_1796832309572
        "pose_29" -> R.drawable.pose_29_silhouette_1796832335823
        "pose_30" -> R.drawable.pose_30_windmotion_1796832335248
        "pose_31" -> R.drawable.pose_31_roadlines_1796832337279
        "pose_32" -> R.drawable.pose_32_ledgeperch_1796832339039

        // Category 5: Couples & Intimate Storytelling (33..40)
        "pose_33" -> R.drawable.pose_33_forehead_1796832338143
        "pose_34" -> R.drawable.img_pose_ref_couples_1796807033189
        "pose_35" -> R.drawable.pose_35_shoulderrest_1796832338855
        "pose_36" -> R.drawable.pose_36_backhug_1796832338595
        "pose_37" -> R.drawable.pose_37_whisper_1796832339423
        "pose_38" -> R.drawable.pose_38_nosecheek_1796832408122
        "pose_39" -> R.drawable.pose_39_couplestride_1796832409274
        "pose_40" -> R.drawable.pose_40_mirrorduo_1796832410053

        // Category 6: Friends, Groups & Social Energy (41..48)
        "pose_41" -> R.drawable.pose_41_triangle_1796832409499
        "pose_42" -> R.drawable.pose_42_shoulderwalk_1796832410888
        "pose_43" -> R.drawable.pose_43_huddle_1796832411446
        "pose_44" -> R.drawable.img_pose_ref_groups_1796807035608
        "pose_45" -> R.drawable.pose_45_tabletoast_1796832412268
        "pose_46" -> R.drawable.pose_46_backtoback_1796832414795
        "pose_47" -> R.drawable.pose_47_pilein_1796832441820
        "pose_48" -> R.drawable.pose_48_skycrew_1796832443125

        // Category 7: Selfies, Mirror & Close-Up Portraits (49..56)
        "pose_49" -> R.drawable.pose_49_selfie34_1796832445279
        "pose_50" -> R.drawable.img_pose_ref_mirror_1796807071658
        "pose_51" -> R.drawable.pose_51_sunbeam_1796832444217
        "pose_52" -> R.drawable.img_pose_ref_selfie_1796807034671
        "pose_53" -> R.drawable.pose_53_lookdown_1796832446283
        "pose_54" -> R.drawable.pose_54_seatedmirror_1796832446441
        "pose_55" -> R.drawable.pose_55_shoulderpeek_1796832447517
        "pose_56" -> R.drawable.pose_56_wideselfie_1796832447183

        else -> R.drawable.img_pose_ref_street_1796807031163
    }

    fun featuredOrderedPoses(allPoses: List<PoseItem> = poses): List<PoseItem> {
        val custom = allPoses.filter { it.isCustom }
        val byIdMap = allPoses.associateBy { it.id }
        val featured = featuredShowcaseIds.mapNotNull { byIdMap[it] }
        val featuredSet = featured.map { it.id }.toSet()
        val remaining = allPoses.filter { !it.isCustom && it.id !in featuredSet }
        return custom + featured + remaining
    }

    fun byId(id: String): PoseItem? = poses.firstOrNull { it.id == id }

    fun byCategory(category: PoseCategory): List<PoseItem> = poses.filter { it.category == category }

    fun matchPosesForScene(scene: SceneEnvironment, allPoses: List<PoseItem> = poses, limit: Int = 5): List<PoseItem> {
        val primary = allPoses.filter { scene in it.scenes }
        return if (primary.size >= limit) {
            primary.take(limit)
        } else {
            (primary + allPoses.filter { it !in primary }).take(limit)
        }
    }
}
