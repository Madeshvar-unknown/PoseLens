package com.example.data

import com.example.model.NormalizedPoint
import com.example.model.PoseStroke
import com.example.model.PoseVectorSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Generates delicate, continuous-line fashion-illustration silhouette contours (flowing hair,
 * sculpted garment sleeves, shirt/jacket hem, relaxed hands, wide trousers/skirt, and shoes)
 * in normalized 0..1 coordinates so every pose renders resolution-independently with editorial clarity.
 */
object PoseSilhouetteBuilder {

    private fun pt(x: Float, y: Float) =
        NormalizedPoint(x.coerceIn(0.02f, 0.98f), y.coerceIn(0.02f, 0.98f))

    fun oval(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        tiltDeg: Float = 0f,
        steps: Int = 20
    ): List<NormalizedPoint> {
        val rad = tiltDeg * PI.toFloat() / 180f
        val cosT = cos(rad)
        val sinT = sin(rad)
        return (0 until steps).map { i ->
            val a = (i.toFloat() / steps) * 2f * PI.toFloat()
            val dx = rx * cos(a)
            val dy = ry * sin(a)
            pt(cx + dx * cosT - dy * sinT, cy + dx * sinT + dy * cosT)
        }
    }

    fun arc(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        startDeg: Float,
        endDeg: Float,
        steps: Int = 14
    ): List<NormalizedPoint> {
        return (0..steps).map { i ->
            val deg = startDeg + (endDeg - startDeg) * (i.toFloat() / steps)
            val a = deg * PI.toFloat() / 180f
            pt(cx + rx * cos(a), cy + ry * sin(a))
        }
    }

    fun line(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        dashed: Boolean = false,
        env: Boolean = false,
        weight: Float = 0.7f
    ): PoseStroke {
        return PoseStroke(
            points = listOf(pt(x1, y1), pt(x2, y2)),
            closed = false,
            strokeWeight = weight,
            dashed = dashed,
            isEnvironmentHint = env
        )
    }

    private fun unitPerp(p1: Pair<Float, Float>, p2: Pair<Float, Float>): Pair<Float, Float> {
        val dx = p2.first - p1.first
        val dy = p2.second - p1.second
        val len = hypot(dx, dy).coerceAtLeast(0.001f)
        return (-dy / len) to (dx / len)
    }

    private fun lerp(a: Pair<Float, Float>, b: Pair<Float, Float>, t: Float): Pair<Float, Float> {
        return (a.first + (b.first - a.first) * t) to (a.second + (b.second - a.second) * t)
    }

    /**
     * Builds a sculpted, tubular garment sleeve + tapered forearm + delicate hand contour
     * from shoulder -> elbow -> hand (eliminating bare stick-figure lines).
     */
    private fun buildArmContour(
        shoulder: Pair<Float, Float>,
        elbow: Pair<Float, Float>,
        hand: Pair<Float, Float>,
        scale: Float,
        isLeft: Boolean
    ): List<PoseStroke> {
        val result = mutableListOf<PoseStroke>()
        val upperW = (0.025f * scale).coerceIn(0.011f, 0.036f)
        val cuffW = (0.022f * scale).coerceIn(0.010f, 0.030f)
        val wristW = (0.012f * scale).coerceIn(0.006f, 0.018f)

        val (ux, uy) = unitPerp(shoulder, elbow)
        val (fx, fy) = unitPerp(elbow, hand)

        // Ensure outward side matches left vs right consistently
        val sign = if (isLeft) -1f else 1f
        val sleeveEnd = lerp(shoulder, elbow, 0.74f)

        val outerShoulder = pt(shoulder.first + ux * upperW * sign, shoulder.second + uy * upperW * sign)
        val outerSleeve = pt(sleeveEnd.first + ux * cuffW * sign, sleeveEnd.second + uy * cuffW * sign)
        val innerSleeve = pt(sleeveEnd.first - ux * cuffW * 0.85f * sign, sleeveEnd.second - uy * cuffW * 0.85f * sign)
        val innerArmpit = pt(
            lerp(shoulder, elbow, 0.30f).first - ux * upperW * 0.9f * sign,
            lerp(shoulder, elbow, 0.30f).second - uy * upperW * 0.9f * sign
        )

        // Draped shirt/jacket sleeve silhouette + cuff line
        result += PoseStroke(
            points = listOf(outerShoulder, outerSleeve, innerSleeve, innerArmpit),
            closed = false,
            strokeWeight = 0.95f
        )

        // Forearm contour (outer & inner edges tapering toward wrist + relaxed hand loop)
        val foreStart = lerp(shoulder, elbow, 0.70f)
        val midFore = lerp(elbow, hand, 0.52f)
        val wrist = lerp(elbow, hand, 0.86f)
        val armW = (0.015f * scale).coerceIn(0.007f, 0.022f)

        val foreOuter = listOf(
            pt(foreStart.first + ux * armW * sign, foreStart.second + uy * armW * sign),
            pt(elbow.first + (ux + fx) * 0.5f * armW * sign, elbow.second + (uy + fy) * 0.5f * armW * sign),
            pt(midFore.first + fx * (armW * 0.82f) * sign, midFore.second + fy * (armW * 0.82f) * sign),
            pt(wrist.first + fx * wristW * sign, wrist.second + fy * wristW * sign),
            pt(hand.first + fx * (wristW * 0.65f) * sign, hand.second + fy * (wristW * 0.65f) * sign),
            pt(hand.first, hand.second),
            pt(hand.first - fx * (wristW * 0.55f) * sign, hand.second - fy * (wristW * 0.55f) * sign),
            pt(wrist.first - fx * wristW * 0.85f * sign, wrist.second - fy * wristW * 0.85f * sign),
            pt(midFore.first - fx * (armW * 0.75f) * sign, midFore.second - fy * (armW * 0.75f) * sign),
            pt(elbow.first - (ux + fx) * 0.5f * (armW * 0.8f) * sign, elbow.second - (uy + fy) * 0.5f * (armW * 0.8f) * sign),
            pt(foreStart.first - ux * (armW * 0.85f) * sign, foreStart.second - uy * (armW * 0.85f) * sign)
        )
        result += PoseStroke(points = foreOuter, closed = false, strokeWeight = 0.86f)
        return result
    }

    /**
     * Builds tailored wide-leg trouser / editorial leg silhouette + minimalist shoe contour.
     */
    private fun buildLegContour(
        hip: Pair<Float, Float>,
        innerPelvis: Pair<Float, Float>,
        knee: Pair<Float, Float>,
        foot: Pair<Float, Float>,
        scale: Float,
        isLeft: Boolean
    ): List<PoseStroke> {
        val result = mutableListOf<PoseStroke>()
        val thighW = (0.032f * scale).coerceIn(0.014f, 0.046f)
        val kneeW = (0.026f * scale).coerceIn(0.011f, 0.036f)
        val ankleW = (0.020f * scale).coerceIn(0.009f, 0.028f)

        val (tx, ty) = unitPerp(hip, knee)
        val (cx, cy) = unitPerp(knee, foot)
        val sign = if (isLeft) -1f else 1f
        val ankle = lerp(knee, foot, 0.88f)

        // Outer trouser / leg line
        val outerLeg = listOf(
            pt(hip.first, hip.second),
            pt(lerp(hip, knee, 0.5f).first + tx * thighW * 0.55f * sign, lerp(hip, knee, 0.5f).second + ty * thighW * 0.55f * sign),
            pt(knee.first + (tx + cx) * 0.5f * kneeW * sign, knee.second + (ty + cy) * 0.5f * kneeW * sign),
            pt(ankle.first + cx * ankleW * sign, ankle.second + cy * ankleW * sign)
        )
        // Inner trouser / leg line
        val innerLeg = listOf(
            pt(innerPelvis.first, innerPelvis.second),
            pt(knee.first - (tx + cx) * 0.5f * (kneeW * 0.82f) * sign, knee.second - (ty + cy) * 0.5f * (kneeW * 0.82f) * sign),
            pt(ankle.first - cx * (ankleW * 0.82f) * sign, ankle.second - cy * (ankleW * 0.82f) * sign)
        )
        // Trouser hem cuff
        val hemLine = listOf(
            outerLeg.last(),
            pt(ankle.first, ankle.second + 0.006f * scale),
            innerLeg.last()
        )
        // Minimalist editorial shoe / boot contour
        val shoeTipX = foot.first + (if (isLeft) -0.020f else 0.020f) * scale
        val shoeContour = listOf(
            pt(ankle.first + cx * (ankleW * 0.6f) * sign, ankle.second + cy * (ankleW * 0.6f) * sign),
            pt(shoeTipX, foot.second + 0.012f * scale),
            pt(foot.first, foot.second + 0.018f * scale),
            pt(ankle.first - cx * (ankleW * 0.55f) * sign, ankle.second - cy * (ankleW * 0.55f) * sign)
        )

        result += PoseStroke(outerLeg, closed = false, strokeWeight = 0.96f)
        result += PoseStroke(innerLeg, closed = false, strokeWeight = 0.88f)
        result += PoseStroke(hemLine, closed = false, strokeWeight = 0.80f)
        result += PoseStroke(shoeContour, closed = false, strokeWeight = 0.85f)
        return result
    }

    /**
     * Builds a fashion-illustration editorial figure silhouette (flowing hair + head,
     * sculpted neckline, draped garment torso & hem fold, sleeves & forearms, tailored trousers & shoes).
     */
    fun editorialFigure(
        headX: Float = 0.50f,
        headY: Float = 0.24f,
        headRx: Float = 0.055f,
        headRy: Float = 0.068f,
        headTilt: Float = 0f,
        shoulderL: Pair<Float, Float> = 0.38f to 0.35f,
        shoulderR: Pair<Float, Float> = 0.62f to 0.35f,
        elbowL: Pair<Float, Float> = 0.34f to 0.49f,
        handL: Pair<Float, Float> = 0.37f to 0.60f,
        elbowR: Pair<Float, Float> = 0.66f to 0.49f,
        handR: Pair<Float, Float> = 0.63f to 0.60f,
        waistL: Pair<Float, Float> = 0.42f to 0.53f,
        waistR: Pair<Float, Float> = 0.58f to 0.53f,
        hipL: Pair<Float, Float> = 0.40f to 0.62f,
        hipR: Pair<Float, Float> = 0.60f to 0.62f,
        kneeL: Pair<Float, Float>? = 0.41f to 0.76f,
        footL: Pair<Float, Float>? = 0.40f to 0.90f,
        kneeR: Pair<Float, Float>? = 0.59f to 0.76f,
        footR: Pair<Float, Float>? = 0.60f to 0.90f,
        showLegs: Boolean = true,
        gazeDir: Float = 0f, // -1 left, 0 center, +1 right
        extraStrokes: List<PoseStroke> = emptyList(),
        lightingAngleDeg: Float = 35f
    ): PoseVectorSpec {
        val strokes = mutableListOf<PoseStroke>()
        val ghosts = mutableListOf<List<NormalizedPoint>>()
        val figScale = (headRx / 0.055f).coerceIn(0.45f, 1.45f)

        // 1. Face oval & soft flowing hair crown/strands framing face & shoulders
        val headPts = oval(headX, headY, headRx * 0.92f, headRy * 0.95f, headTilt, steps = 20)
        strokes += PoseStroke(headPts, closed = true, strokeWeight = 0.96f)
        ghosts += headPts

        // Flowing hair silhouette curving smoothly over crown and down past cheeks
        val hairCrown = arc(headX, headY - headRy * 0.06f, headRx * 1.18f, headRy * 1.12f, 195f, 345f, steps = 14)
        val hairLeft = listOf(
            hairCrown.first(),
            pt(headX - headRx * 1.24f, headY + headRy * 0.48f),
            pt(headX - headRx * 1.05f, headY + headRy * 1.18f),
            pt(headX - headRx * 1.18f, headY + headRy * 1.62f)
        )
        val hairRight = listOf(
            hairCrown.last(),
            pt(headX + headRx * 1.24f, headY + headRy * 0.48f),
            pt(headX + headRx * 1.05f, headY + headRy * 1.18f),
            pt(headX + headRx * 1.18f, headY + headRy * 1.62f)
        )
        strokes += PoseStroke(hairCrown, closed = false, strokeWeight = 0.92f)
        strokes += PoseStroke(hairLeft, closed = false, strokeWeight = 0.78f)
        strokes += PoseStroke(hairRight, closed = false, strokeWeight = 0.78f)

        // Subtle gaze direction tick
        if (gazeDir != 0f) {
            val gx = headX + gazeDir * headRx * 0.48f
            strokes += PoseStroke(
                points = listOf(
                    pt(gx, headY - headRy * 0.08f),
                    pt(gx + gazeDir * headRx * 0.36f, headY + headRy * 0.04f)
                ),
                strokeWeight = 0.65f
            )
        }

        // 2. Neck, Collarbone & Garment Neckline Curve
        val neckY = headY + headRy * 0.88f
        val midShoulderX = (shoulderL.first + shoulderR.first) * 0.5f
        val midShoulderY = (shoulderL.second + shoulderR.second) * 0.5f
        val neckHalfW = headRx * 0.38f

        strokes += PoseStroke(
            points = listOf(
                pt(headX - neckHalfW, neckY),
                pt(midShoulderX - neckHalfW * 1.35f, midShoulderY - 0.008f * figScale),
                pt(shoulderL.first, shoulderL.second)
            ),
            strokeWeight = 0.96f
        )
        strokes += PoseStroke(
            points = listOf(
                pt(headX + neckHalfW, neckY),
                pt(midShoulderX + neckHalfW * 1.35f, midShoulderY - 0.008f * figScale),
                pt(shoulderR.first, shoulderR.second)
            ),
            strokeWeight = 0.96f
        )
        // Soft crew/draped neckline curve
        strokes += PoseStroke(
            points = listOf(
                pt(midShoulderX - neckHalfW * 1.35f, midShoulderY - 0.004f * figScale),
                pt(midShoulderX, midShoulderY + 0.022f * figScale),
                pt(midShoulderX + neckHalfW * 1.35f, midShoulderY - 0.004f * figScale)
            ),
            strokeWeight = 0.78f
        )

        // 3. Draped Editorial Top / Coat Silhouette + Organic Hem Wave
        val torsoPoly = listOf(
            pt(shoulderL.first, shoulderL.second),
            pt(waistL.first, waistL.second),
            pt(hipL.first, hipL.second),
            pt(hipR.first, hipR.second),
            pt(waistR.first, waistR.second),
            pt(shoulderR.first, shoulderR.second)
        )
        val armpitL = lerp(shoulderL, waistL, 0.28f)
        val armpitR = lerp(shoulderR, waistR, 0.28f)
        strokes += PoseStroke(
            points = listOf(
                pt(armpitL.first, armpitL.second),
                pt(waistL.first, waistL.second),
                pt(hipL.first, hipL.second)
            ),
            strokeWeight = 0.96f
        )
        strokes += PoseStroke(
            points = listOf(
                pt(armpitR.first, armpitR.second),
                pt(waistR.first, waistR.second),
                pt(hipR.first, hipR.second)
            ),
            strokeWeight = 0.96f
        )
        // Organic curved top hem & subtle waist crease
        val midHipX = (hipL.first + hipR.first) * 0.5f
        val midHipY = (hipL.second + hipR.second) * 0.5f
        strokes += PoseStroke(
            points = listOf(
                pt(hipL.first, hipL.second),
                pt(hipL.first + (midHipX - hipL.first) * 0.45f, midHipY + 0.011f * figScale),
                pt(midHipX, midHipY + 0.005f * figScale),
                pt(hipR.first - (hipR.first - midHipX) * 0.45f, midHipY + 0.012f * figScale),
                pt(hipR.first, hipR.second)
            ),
            strokeWeight = 0.84f
        )
        ghosts += torsoPoly

        // 4. Sculpted Sleeves, Forearms & Relaxed Hands
        strokes += buildArmContour(shoulderL, elbowL, handL, figScale, isLeft = true)
        strokes += buildArmContour(shoulderR, elbowR, handR, figScale, isLeft = false)

        // 5. Tailored Editorial Trousers / Legs & Minimalist Shoes
        if (showLegs && kneeL != null && footL != null && kneeR != null && footR != null) {
            val pelvisCenter = midHipX to (midHipY + 0.042f * figScale)
            strokes += buildLegContour(hipL, pelvisCenter, kneeL, footL, figScale, isLeft = true)
            strokes += buildLegContour(hipR, pelvisCenter, kneeR, footR, figScale, isLeft = false)
            ghosts += listOf(
                pt(hipL.first, hipL.second),
                pt(hipR.first, hipR.second),
                pt(kneeR.first, kneeR.second),
                pt(footR.first, footR.second),
                pt(footL.first, footL.second),
                pt(kneeL.first, kneeL.second)
            )
        }

        strokes += extraStrokes

        // Compute normalized bounding box for alignment engine
        val allBodyPts = ghosts.flatten()
        val minX = allBodyPts.minOfOrNull { it.x } ?: 0.3f
        val maxX = allBodyPts.maxOfOrNull { it.x } ?: 0.7f
        val minY = allBodyPts.minOfOrNull { it.y } ?: 0.2f
        val maxY = allBodyPts.maxOfOrNull { it.y } ?: 0.85f

        return PoseVectorSpec(
            strokes = strokes,
            ghostPolygons = ghosts,
            eyeLineY = (headY - headRy * 0.08f).coerceIn(0.14f, 0.55f),
            targetCenterX = (minX + maxX) * 0.5f,
            targetCenterY = (minY + maxY) * 0.5f,
            targetBoxWidth = (maxX - minX).coerceIn(0.18f, 0.82f),
            targetBoxHeight = (maxY - minY).coerceIn(0.24f, 0.84f),
            lightingAngleDeg = lightingAngleDeg
        )
    }

    /**
     * Combines two or more figures (for couples & groups) plus environment hints into one spec.
     */
    fun combineSpecs(
        specs: List<PoseVectorSpec>,
        extraStrokes: List<PoseStroke> = emptyList(),
        lightingAngleDeg: Float = 35f
    ): PoseVectorSpec {
        val allStrokes = specs.flatMap { it.strokes } + extraStrokes
        val allGhosts = specs.flatMap { it.ghostPolygons }
        val pts = allGhosts.flatten()
        val minX = pts.minOfOrNull { it.x } ?: 0.2f
        val maxX = pts.maxOfOrNull { it.x } ?: 0.8f
        val minY = pts.minOfOrNull { it.y } ?: 0.2f
        val maxY = pts.maxOfOrNull { it.y } ?: 0.85f
        val avgEye = specs.map { it.eyeLineY }.average().toFloat()
        return PoseVectorSpec(
            strokes = allStrokes,
            ghostPolygons = allGhosts,
            eyeLineY = avgEye.coerceIn(0.16f, 0.52f),
            targetCenterX = (minX + maxX) * 0.5f,
            targetCenterY = (minY + maxY) * 0.5f,
            targetBoxWidth = (maxX - minX).coerceIn(0.25f, 0.86f),
            targetBoxHeight = (maxY - minY).coerceIn(0.28f, 0.84f),
            lightingAngleDeg = lightingAngleDeg
        )
    }

    /**
     * Editorial close-up bust silhouette with flowing hair waves, jawline contour, collarbone,
     * and sculpted shoulder drape.
     */
    fun closeUpBust(
        headX: Float = 0.50f,
        headY: Float = 0.34f,
        headRx: Float = 0.115f,
        headRy: Float = 0.145f,
        headTilt: Float = 0f,
        shoulderL: Pair<Float, Float> = 0.24f to 0.64f,
        shoulderR: Pair<Float, Float> = 0.76f to 0.64f,
        gazeDir: Float = 0f,
        extraStrokes: List<PoseStroke> = emptyList(),
        lightingAngleDeg: Float = 40f
    ): PoseVectorSpec {
        val headPts = oval(headX, headY, headRx * 0.94f, headRy * 0.96f, headTilt, steps = 24)
        val hairCrown = arc(headX, headY - headRy * 0.06f, headRx * 1.18f, headRy * 1.12f, 192f, 348f, steps = 16)
        val neckBottomY = headY + headRy * 1.18f
        val shoulders = listOf(
            pt(shoulderL.first, 0.90f),
            pt(shoulderL.first, shoulderL.second),
            pt(headX - headRx * 0.42f, neckBottomY),
            pt(headX + headRx * 0.42f, neckBottomY),
            pt(shoulderR.first, shoulderR.second),
            pt(shoulderR.first, 0.90f)
        )
        val strokes = mutableListOf(
            PoseStroke(headPts, closed = true, strokeWeight = 1.0f),
            PoseStroke(hairCrown, closed = false, strokeWeight = 0.94f),
            // Flowing hair strands framing cheeks & collar
            PoseStroke(
                points = listOf(
                    hairCrown.first(),
                    pt(headX - headRx * 1.24f, headY + headRy * 0.46f),
                    pt(headX - headRx * 1.08f, headY + headRy * 1.18f),
                    pt(headX - headRx * 1.18f, (headY + headRy * 1.72f).coerceAtMost(0.82f))
                ),
                strokeWeight = 0.80f
            ),
            PoseStroke(
                points = listOf(
                    hairCrown.last(),
                    pt(headX + headRx * 1.24f, headY + headRy * 0.46f),
                    pt(headX + headRx * 1.08f, headY + headRy * 1.18f),
                    pt(headX + headRx * 1.18f, (headY + headRy * 1.72f).coerceAtMost(0.82f))
                ),
                strokeWeight = 0.80f
            ),
            // Left neck & shoulder drape
            PoseStroke(
                points = listOf(
                    pt(shoulderL.first - 0.02f, 0.90f),
                    pt(shoulderL.first, shoulderL.second),
                    pt(headX - headRx * 0.42f, neckBottomY),
                    pt(headX - headRx * 0.36f, headY + headRy * 0.88f)
                ),
                strokeWeight = 0.98f
            ),
            // Right neck & shoulder drape
            PoseStroke(
                points = listOf(
                    pt(shoulderR.first + 0.02f, 0.90f),
                    pt(shoulderR.first, shoulderR.second),
                    pt(headX + headRx * 0.42f, neckBottomY),
                    pt(headX + headRx * 0.36f, headY + headRy * 0.88f)
                ),
                strokeWeight = 0.98f
            ),
            // Soft collarbone & garment neckline
            PoseStroke(
                points = listOf(
                    pt(headX - headRx * 0.62f, neckBottomY + 0.028f),
                    pt(headX, neckBottomY + 0.068f),
                    pt(headX + headRx * 0.62f, neckBottomY + 0.028f)
                ),
                strokeWeight = 0.76f
            )
        )
        if (gazeDir != 0f) {
            strokes += PoseStroke(
                points = listOf(
                    pt(headX + gazeDir * headRx * 0.3f, headY - headRy * 0.08f),
                    pt(headX + gazeDir * headRx * 0.72f, headY + headRy * 0.04f)
                ),
                strokeWeight = 0.72f
            )
        }
        strokes += extraStrokes
        return PoseVectorSpec(
            strokes = strokes,
            ghostPolygons = listOf(headPts, shoulders),
            eyeLineY = (headY - headRy * 0.1f).coerceIn(0.18f, 0.48f),
            targetCenterX = headX,
            targetCenterY = 0.52f,
            targetBoxWidth = (shoulderR.first - shoulderL.first).coerceIn(0.38f, 0.80f),
            targetBoxHeight = 0.66f,
            lightingAngleDeg = lightingAngleDeg
        )
    }

    fun propRect(x: Float, y: Float, w: Float, h: Float, dashed: Boolean = false): PoseStroke {
        return PoseStroke(
            points = listOf(pt(x, y), pt(x + w, y), pt(x + w, y + h), pt(x, y + h)),
            closed = true,
            strokeWeight = 0.72f,
            dashed = dashed,
            isEnvironmentHint = true
        )
    }

    fun motionCurve(points: List<Pair<Float, Float>>): PoseStroke {
        return PoseStroke(
            points = points.map { pt(it.first, it.second) },
            closed = false,
            strokeWeight = 0.78f,
            dashed = true,
            isMotionPath = true
        )
    }
}
