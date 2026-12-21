package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.AspectRatioMode
import com.example.model.GuideMode
import com.example.model.GuideTransform
import com.example.model.PoseItem
import com.example.model.PoseStroke
import com.example.model.PoseVectorSpec
import com.example.model.SensorTelemetry
import com.example.ui.theme.CrispOffWhite
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SignalAmber
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Clean, calm full-bleed viewfinder overlay rendering:
 * 1. Aspect-ratio framing crop mattes (4:5, 9:16, 3:4, 1:1) + whisper-thin 3x3 Rule-of-Thirds grid
 * 2. Photo Ghost Preview (translucent exact-pose photograph with pinch/drag/3D mirror)
 * 3. Delicate fashion-illustration Wireframe Contour with smooth stroke-reveal & 3D flip
 * 4. Subtle Horizon Level bar (auto-fades unless tilting or snapping cleanly at 0 degrees)
 * 5. Optional Scene-Aware Radar pulse on manual scene match
 */
@Composable
fun ViewfinderGuideOverlay(
    pose: PoseItem?,
    guideMode: GuideMode,
    transform: GuideTransform,
    aspectRatio: AspectRatioMode,
    sensorTelemetry: SensorTelemetry,
    sceneRadarNonce: Int,
    isThermalStandby: Boolean,
    isDimmed: Boolean,
    modifier: Modifier = Modifier
) {
    // Smooth 3D card-flip across vertical axis when user mirrors the pose
    val mirrorRotationY by animateFloatAsState(
        targetValue = if (transform.isMirrored) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pose_mirror_flip"
    )

    // Fast stroke-reveal morphing whenever pose changes
    val strokeReveal = remember { Animatable(1f) }
    LaunchedEffect(pose?.id) {
        if (pose != null) {
            strokeReveal.snapTo(0f)
            strokeReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
    }

    // Scene radar sweep pulse (only runs when explicitly triggered)
    val radarProgress = remember { Animatable(-0.2f) }
    LaunchedEffect(sceneRadarNonce) {
        if (sceneRadarNonce > 0) {
            radarProgress.snapTo(-0.15f)
            radarProgress.animateTo(
                targetValue = 1.15f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
        }
    }

    // Minimal dampened horizon level — only prominent when phone is noticeably tilted
    val horizonAngle by animateFloatAsState(
        targetValue = if (sensorTelemetry.isLevel) 0f else sensorTelemetry.rollDegrees,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow),
        label = "horizon_angle"
    )
    val horizonColor by animateColorAsState(
        targetValue = if (sensorTelemetry.isLevel) ElectricLime else CrispOffWhite.copy(alpha = 0.7f),
        animationSpec = tween(200),
        label = "horizon_color"
    )
    val horizonAlpha by animateFloatAsState(
        targetValue = when {
            isThermalStandby || isDimmed -> 0f
            abs(sensorTelemetry.rollDegrees) > 2.2f -> 0.58f
            sensorTelemetry.isLevel -> 0.34f
            else -> 0.40f
        },
        animationSpec = tween(280),
        label = "horizon_alpha"
    )

    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val canvasWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val canvasHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val frameRect = computeAspectFrame(Size(canvasWidthPx, canvasHeightPx), aspectRatio.ratio)

        // Layer 0 (Photo Ghost Mode): Semi-transparent sample reference photo inside aspect crop frame
        val sampleRes = pose?.samplePhotoRes
        if (pose != null && guideMode == GuideMode.GHOST && sampleRes != null) {
            val frameWidthDp = with(density) { frameRect.width.toDp() }
            val frameHeightDp = with(density) { frameRect.height.toDp() }
            Box(
                modifier = Modifier
                    .offset { IntOffset(frameRect.left.roundToInt(), frameRect.top.roundToInt()) }
                    .size(width = frameWidthDp, height = frameHeightDp)
                    .clipToBounds()
            ) {
                Image(
                    painter = painterResource(id = sampleRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = (transform.opacity * 0.72f * strokeReveal.value).coerceIn(0.06f, 0.68f)
                            rotationY = mirrorRotationY
                            scaleX = transform.scale
                            scaleY = transform.scale
                            translationX = (if (transform.isMirrored) -transform.offsetX else transform.offsetX) * frameRect.width
                            translationY = transform.offsetY * frameRect.height
                            cameraDistance = 14f * density.density
                        }
                )
            }
        }

        // Layer 1: Aspect Ratio Crop Matte + Clean 3x3 Rule-of-Thirds Grid + Minimal Horizon + Radar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rect = computeAspectFrame(size, aspectRatio.ratio)

            drawAspectLetterbox(rect)

            if (pose != null) {
                drawRuleOfThirdsGrid(rect, alpha = if (isDimmed) 0.10f else 0.19f)
            }

            if (horizonAlpha > 0.02f) {
                drawHorizonLevel(
                    center = Offset(rect.center.x, rect.center.y),
                    rollDegrees = horizonAngle,
                    isLevel = sensorTelemetry.isLevel,
                    color = horizonColor.copy(alpha = horizonAlpha)
                )
            }

            val rp = radarProgress.value
            if (rp in -0.1f..1.1f) {
                val scanY = rect.top + rect.height * rp
                val bandHeight = 42.dp.toPx()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ElectricLime.copy(alpha = 0.18f),
                            ElectricLime.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        startY = scanY - bandHeight,
                        endY = scanY + 6.dp.toPx()
                    ),
                    topLeft = Offset(rect.left, (scanY - bandHeight).coerceAtLeast(rect.top)),
                    size = Size(rect.width, bandHeight + 6.dp.toPx())
                )
                drawLine(
                    color = ElectricLime.copy(alpha = 0.80f),
                    start = Offset(rect.left, scanY),
                    end = Offset(rect.right, scanY),
                    strokeWidth = 1.4.dp.toPx()
                )
            }
        }

        // Layer 2: Delicate Fashion-Illustration Pose Contour (supports 3D mirror flip & scale/pan)
        if (pose != null) {
            val hasPhotoGhost = guideMode == GuideMode.GHOST && sampleRes != null
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = mirrorRotationY
                        cameraDistance = 14f * this.density
                    }
            ) {
                val rect = computeAspectFrame(size, aspectRatio.ratio)
                drawPoseVectorSpec(
                    spec = pose.vectorSpec,
                    boundsLeft = rect.left,
                    boundsTop = rect.top,
                    boundsWidth = rect.width,
                    boundsHeight = rect.height,
                    guideMode = guideMode,
                    suppressVectorGhostFill = hasPhotoGhost,
                    color = CrispOffWhite,
                    opacity = if (hasPhotoGhost) transform.opacity * 0.45f else transform.opacity,
                    scale = transform.scale,
                    offsetX = if (transform.isMirrored) -transform.offsetX else transform.offsetX,
                    offsetY = transform.offsetY,
                    revealFraction = strokeReveal.value,
                    baseStrokeDp = 1.45f
                )
            }
        }
    }
}

/**
 * Compact vector preview renderer for custom poses, Pose Library detail comparison,
 * and outline badges.
 */
@Composable
fun PoseThumbnailVector(
    spec: PoseVectorSpec,
    tint: Color = CrispOffWhite,
    guideMode: GuideMode = GuideMode.WIREFRAME,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawPoseVectorSpec(
            spec = spec,
            boundsLeft = 0f,
            boundsTop = 0f,
            boundsWidth = size.width,
            boundsHeight = size.height,
            guideMode = guideMode,
            suppressVectorGhostFill = false,
            color = tint,
            opacity = 0.94f,
            scale = 1f,
            offsetX = 0f,
            offsetY = 0f,
            revealFraction = 1f,
            baseStrokeDp = 1.25f
        )
    }
}

private data class FrameRect(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
) {
    val right: Float get() = left + width
    val bottom: Float get() = top + height
    val center: Offset get() = Offset(left + width * 0.5f, top + height * 0.5f)
}

private fun computeAspectFrame(canvasSize: Size, targetRatio: Float): FrameRect {
    if (targetRatio <= 9f / 16f + 0.02f) {
        return FrameRect(0f, 0f, canvasSize.width, canvasSize.height)
    }
    val w = canvasSize.width
    val h = canvasSize.height
    val currentRatio = w / h.coerceAtLeast(1f)
    return if (currentRatio > targetRatio) {
        val fw = h * targetRatio
        FrameRect((w - fw) * 0.5f, 0f, fw, h)
    } else {
        val fh = w / targetRatio
        // Bias slightly upward so bottom camera control deck sits cleanly over the lower matte
        val top = ((h - fh) * 0.34f).coerceAtLeast(0f)
        FrameRect(0f, top, w, fh)
    }
}

private fun DrawScope.drawRuleOfThirdsGrid(frame: FrameRect, alpha: Float) {
    val gridColor = CrispOffWhite.copy(alpha = alpha)
    val strokeW = 0.75.dp.toPx()
    val x1 = frame.left + frame.width / 3f
    val x2 = frame.left + frame.width * 2f / 3f
    val y1 = frame.top + frame.height / 3f
    val y2 = frame.top + frame.height * 2f / 3f

    drawLine(gridColor, Offset(x1, frame.top), Offset(x1, frame.bottom), strokeWidth = strokeW)
    drawLine(gridColor, Offset(x2, frame.top), Offset(x2, frame.bottom), strokeWidth = strokeW)
    drawLine(gridColor, Offset(frame.left, y1), Offset(frame.right, y1), strokeWidth = strokeW)
    drawLine(gridColor, Offset(frame.left, y2), Offset(frame.right, y2), strokeWidth = strokeW)
}

private fun DrawScope.drawAspectLetterbox(frame: FrameRect) {
    val matte = ObsidianBlack.copy(alpha = 0.62f)
    if (frame.top > 1f) {
        drawRect(matte, Offset.Zero, Size(size.width, frame.top))
    }
    if (frame.bottom < size.height - 1f) {
        drawRect(matte, Offset(0f, frame.bottom), Size(size.width, size.height - frame.bottom))
    }
    if (frame.left > 1f) {
        drawRect(matte, Offset(0f, frame.top), Size(frame.left, frame.height))
    }
    if (frame.right < size.width - 1f) {
        drawRect(matte, Offset(frame.right, frame.top), Size(size.width - frame.right, frame.height))
    }
    // Crisp 0.5dp border around crop window if letterboxed
    if (frame.top > 1f || frame.left > 1f) {
        drawRect(
            color = CrispOffWhite.copy(alpha = 0.16f),
            topLeft = Offset(frame.left, frame.top),
            size = Size(frame.width, frame.height),
            style = Stroke(width = 0.8.dp.toPx())
        )
    }
}

private fun DrawScope.drawCornerBrackets(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    color: Color,
    strokePx: Float
) {
    val len = 18.dp.toPx()
    // Top-left
    drawLine(color, Offset(left, top + len), Offset(left, top), strokePx, StrokeCap.Square)
    drawLine(color, Offset(left, top), Offset(left + len, top), strokePx, StrokeCap.Square)
    // Top-right
    drawLine(color, Offset(right - len, top), Offset(right, top), strokePx, StrokeCap.Square)
    drawLine(color, Offset(right, top), Offset(right, top + len), strokePx, StrokeCap.Square)
    // Bottom-left
    drawLine(color, Offset(left, bottom - len), Offset(left, bottom), strokePx, StrokeCap.Square)
    drawLine(color, Offset(left, bottom), Offset(left + len, bottom), strokePx, StrokeCap.Square)
    // Bottom-right
    drawLine(color, Offset(right - len, bottom), Offset(right, bottom), strokePx, StrokeCap.Square)
    drawLine(color, Offset(right, bottom - len), Offset(right, bottom), strokePx, StrokeCap.Square)
}

private fun DrawScope.drawHorizonLevel(
    center: Offset,
    rollDegrees: Float,
    isLevel: Boolean,
    color: Color
) {
    val wingLen = 22.dp.toPx()
    val gap = 14.dp.toPx()
    val strokeW = if (isLevel) 1.8.dp.toPx() else 1.2.dp.toPx()

    // Fixed reference ticks
    drawLine(
        color = CrispOffWhite.copy(alpha = 0.28f),
        start = Offset(center.x - gap - wingLen - 8.dp.toPx(), center.y),
        end = Offset(center.x - gap - wingLen - 2.dp.toPx(), center.y),
        strokeWidth = 1.dp.toPx()
    )
    drawLine(
        color = CrispOffWhite.copy(alpha = 0.28f),
        start = Offset(center.x + gap + wingLen + 2.dp.toPx(), center.y),
        end = Offset(center.x + gap + wingLen + 8.dp.toPx(), center.y),
        strokeWidth = 1.dp.toPx()
    )

    // Rotating dampened horizon wings
    rotate(degrees = -rollDegrees, pivot = center) {
        if (isLevel) {
            drawLine(
                color = color,
                start = Offset(center.x - gap - wingLen, center.y),
                end = Offset(center.x + gap + wingLen, center.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        } else {
            drawLine(
                color = color,
                start = Offset(center.x - gap - wingLen, center.y),
                end = Offset(center.x - gap, center.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(center.x + gap, center.y),
                end = Offset(center.x + gap + wingLen, center.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawPoseVectorSpec(
    spec: PoseVectorSpec,
    boundsLeft: Float,
    boundsTop: Float,
    boundsWidth: Float,
    boundsHeight: Float,
    guideMode: GuideMode,
    suppressVectorGhostFill: Boolean,
    color: Color,
    opacity: Float,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    revealFraction: Float,
    baseStrokeDp: Float
) {
    fun mapPt(nx: Float, ny: Float): Offset {
        val sx = 0.5f + (nx - 0.5f) * scale + offsetX
        val sy = 0.5f + (ny - 0.5f) * scale + offsetY
        return Offset(
            x = boundsLeft + sx * boundsWidth,
            y = boundsTop + sy * boundsHeight
        )
    }

    // Vector Ghost Fallback (used for custom extracted poses with no bundled sample photo)
    if (guideMode == GuideMode.GHOST && !suppressVectorGhostFill && spec.ghostPolygons.isNotEmpty()) {
        val rad = spec.lightingAngleDeg * PI.toFloat() / 180f
        val start = Offset(
            boundsLeft + boundsWidth * (0.5f - 0.45f * cos(rad)),
            boundsTop + boundsHeight * (0.5f - 0.45f * sin(rad))
        )
        val end = Offset(
            boundsLeft + boundsWidth * (0.5f + 0.45f * cos(rad)),
            boundsTop + boundsHeight * (0.5f + 0.45f * sin(rad))
        )
        val ghostBrush = Brush.linearGradient(
            colors = listOf(
                color.copy(alpha = (opacity * 0.42f * revealFraction).coerceIn(0f, 0.46f)),
                color.copy(alpha = (opacity * 0.14f * revealFraction).coerceIn(0f, 0.22f))
            ),
            start = start,
            end = end
        )
        spec.ghostPolygons.forEach { poly ->
            if (poly.size >= 3) {
                val path = Path()
                val first = mapPt(poly[0].x, poly[0].y)
                path.moveTo(first.x, first.y)
                for (i in 1 until poly.size) {
                    val p = mapPt(poly[i].x, poly[i].y)
                    path.lineTo(p.x, p.y)
                }
                path.close()
                drawPath(path = path, brush = ghostBrush)
            }
        }
    }

    // Wireframe Fashion-Illustration Contour Strokes
    val totalStrokes = spec.strokes.size.coerceAtLeast(1)
    spec.strokes.forEachIndexed { idx, stroke ->
        if (stroke.points.size < 2) return@forEachIndexed
        val strokeStart = (idx.toFloat() / totalStrokes) * 0.42f
        val localReveal = ((revealFraction - strokeStart) / 0.58f).coerceIn(0f, 1f)
        if (localReveal <= 0.01f) return@forEachIndexed

        val strokeAlpha = when {
            stroke.isMotionPath -> opacity * 0.65f
            stroke.isEnvironmentHint -> opacity * 0.42f
            guideMode == GuideMode.GHOST -> opacity * 0.65f
            else -> opacity
        } * localReveal

        val strokeColor = if (stroke.isMotionPath) SignalAmber.copy(alpha = strokeAlpha) else color.copy(alpha = strokeAlpha)
        val widthPx = (baseStrokeDp * stroke.strokeWeight).dp.toPx()
        val dash = if (stroke.dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) else null

        drawSmoothStroke(
            stroke = stroke,
            mapPt = ::mapPt,
            reveal = localReveal,
            color = strokeColor,
            strokeWidthPx = widthPx,
            pathEffect = dash
        )
    }
}

private fun DrawScope.drawSmoothStroke(
    stroke: PoseStroke,
    mapPt: (Float, Float) -> Offset,
    reveal: Float,
    color: Color,
    strokeWidthPx: Float,
    pathEffect: PathEffect?
) {
    val mapped = stroke.points.map { mapPt(it.x, it.y) }
    val countToDraw = min(mapped.size, maxOf(2, (mapped.size * reveal).toInt() + 1))

    val path = Path()
    path.moveTo(mapped[0].x, mapped[0].y)

    if (countToDraw == 2) {
        val p0 = mapped[0]
        val p1 = mapped[1]
        val lx = p0.x + (p1.x - p0.x) * reveal
        val ly = p0.y + (p1.y - p0.y) * reveal
        path.lineTo(lx, ly)
    } else {
        for (i in 1 until countToDraw - 1) {
            val midX = (mapped[i].x + mapped[i + 1].x) * 0.5f
            val midY = (mapped[i].y + mapped[i + 1].y) * 0.5f
            path.quadraticTo(mapped[i].x, mapped[i].y, midX, midY)
        }
        val last = mapped[countToDraw - 1]
        path.lineTo(last.x, last.y)
        if (stroke.closed && reveal >= 0.96f) {
            path.close()
        }
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = pathEffect
        )
    )
}
