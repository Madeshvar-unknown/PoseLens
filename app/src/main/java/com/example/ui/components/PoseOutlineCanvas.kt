package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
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
import kotlin.math.sin

/**
 * Clean, calm full-bleed viewfinder overlay rendering:
 * 1. Aspect-ratio framing crop mattes (4:5, 9:16, 3:4, 1:1) + whisper-thin 3x3 Rule-of-Thirds grid
 * 2. Clipped reference subject with stronger photo opacity in Ghost mode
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

    val turns = sensorTelemetry.quarterTurns
    val sideways = turns % 2 == 1
    Box(modifier = modifier.fillMaxSize()) {
        // Layer 1: Aspect Ratio Crop Matte + Clean 3x3 Rule-of-Thirds Grid + Minimal Horizon + Radar
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rect = computeAspectFrame(size, aspectRatio.ratio)

            drawAspectLetterbox(rect)

            if (pose != null) {
                drawRuleOfThirdsGrid(rect, alpha = if (isDimmed) 0.10f else 0.19f)
            }

            if (horizonAlpha > 0.02f) {
                rotate(turns * 90f, rect.center) {
                    drawHorizonLevel(
                        center = Offset(rect.center.x, rect.center.y),
                        rollDegrees = horizonAngle,
                        isLevel = sensorTelemetry.isLevel,
                        color = horizonColor.copy(alpha = horizonAlpha)
                    )
                }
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
            val spec = pose.vectorSpec
            val photo = if (guideMode == GuideMode.GHOST) pose.samplePhotoRes?.let { painterResource(it) } else null
            val reference = remember(spec) {
                spec.referenceAspect?.let { ReferenceGuide(spec, it) }
            }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val center = computeAspectFrame(size, aspectRatio.ratio).center
                        transformOrigin = TransformOrigin(0.5f, center.y / size.height.coerceAtLeast(1f))
                        rotationY = if (sideways) 0f else mirrorRotationY
                        rotationX = if (sideways) -mirrorRotationY else 0f
                        cameraDistance = 14f * this.density
                    }
            ) {
                val frame = computeAspectFrame(size, aspectRatio.ratio)
                clipRect(frame.left, frame.top, frame.right, frame.bottom) {
                    rotate(turns * 90f, frame.center) {
                        val rect = frame.oriented(turns)
                        // Both layers mirror together. Keep pan in screen coordinates.
                        val panX = if (transform.isMirrored) -transform.offsetX else transform.offsetX
                        if (reference != null) {
                            drawReferenceGuide(reference, photo, rect, transform, panX, guideMode, strokeReveal.value)
                        } else {
                            drawPoseVectorSpec(
                                spec = pose.vectorSpec,
                                boundsLeft = rect.left,
                                boundsTop = rect.top,
                                boundsWidth = rect.width,
                                boundsHeight = rect.height,
                                guideMode = guideMode,
                                color = CrispOffWhite,
                                opacity = transform.opacity,
                                scale = transform.scale,
                                offsetX = panX,
                                offsetY = transform.offsetY,
                                revealFraction = strokeReveal.value,
                                baseStrokeDp = 1.45f
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CameraGuidePreview(pose: PoseItem, modifier: Modifier = Modifier) {
    val aspect = pose.vectorSpec.referenceAspect
    if (aspect == null) {
        PoseThumbnailVector(pose.vectorSpec, modifier = modifier)
        return
    }
    val guide = remember(pose.vectorSpec) { ReferenceGuide(pose.vectorSpec, aspect) }
    Canvas(modifier) {
        drawReferenceGuide(
            guide, null, FrameRect(0f, 0f, size.width, size.height),
            GuideTransform(), 0f, GuideMode.WIREFRAME, 1f
        )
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

internal data class FrameRect(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float
) {
    fun guidePan(pan: Offset, turns: Int): Offset {
        val x = pan.x / width
        val y = pan.y / height
        return when (turns) {
            1 -> Offset(y, -x)
            2 -> Offset(-x, -y)
            3 -> Offset(-y, x)
            else -> Offset(x, y)
        }
    }

    fun oriented(turns: Int): FrameRect = if (turns % 2 == 0) this else
        FrameRect(center.x - height / 2, center.y - width / 2, height, width)

    val right: Float get() = left + width
    val bottom: Float get() = top + height
    val center: Offset get() = Offset(left + width * 0.5f, top + height * 0.5f)
}

internal fun computeAspectFrame(canvasSize: Size, targetRatio: Float): FrameRect {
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

// Build once per pose, in photo coordinates. The same closed paths clip the
// photograph and draw its border, including gaps between limbs and bag straps.
internal class ReferenceGuide(spec: PoseVectorSpec, aspect: Float) {
    val size = Size(720f * aspect, 720f)
    // The approved reference preview uses this neutral base. Keep it inside
    // the silhouette so scene colors cannot overpower the subject.
    val backing = Brush.linearGradient(
        0f to Color(0xFFAAA499), 0.66f to Color(0xFFC8C0B6), 1f to Color(0xFF958F87),
        start = Offset.Zero, end = Offset(size.width, size.height)
    )
    val mask = Path().apply { fillType = PathFillType.EvenOdd }
    val details = mutableMapOf<Float, Path>()

    init {
        for (stroke in spec.strokes) {
            val path = smoothPath(stroke, { x, y -> Offset(x * size.width, y * size.height) }, 1f)
            if (stroke.closed) mask.addPath(path)
            else details.getOrPut(stroke.strokeWeight) { Path() }.addPath(path)
        }
    }
}

internal fun DrawScope.drawReferenceGuide(
    guide: ReferenceGuide,
    photo: Painter?,
    frame: FrameRect,
    transform: GuideTransform,
    panX: Float,
    mode: GuideMode,
    reveal: Float
) {
    val zoom = min(frame.width / guide.size.width, frame.height / guide.size.height) * transform.scale
    if (zoom <= 0f) return
    val origin = frame.center + Offset(frame.width * panX, frame.height * transform.offsetY) -
        Offset(guide.size.width, guide.size.height) * (zoom / 2f)
    val opacity = transform.opacity * reveal
    withTransform({
        translate(origin.x, origin.y)
        scale(zoom, zoom, Offset.Zero)
    }) {
        // Widths are measured in the source photo, just like the contours.
        // This keeps the same line-to-face proportions in small previews
        // and in the camera across screen densities and zoom levels.
        fun stroke(weight: Float, path: Path) {
            val width = if (mode == GuideMode.WIREFRAME) maxOf(1.3f, 2.04f * weight) else 2.04f * weight
            val edge = if (weight < 0.6f) 0.81f else 1.33f
            val alpha = (opacity * when {
                weight >= 1f -> 1.28f
                weight >= 0.6f -> 1.08f
                else -> if (mode == GuideMode.WIREFRAME) 0.94f else 0.76f
            }).coerceIn(0f, 1f)
            drawPath(
                path, ObsidianBlack.copy(alpha = alpha * 0.56f),
                style = Stroke(width + edge, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path, CrispOffWhite.copy(alpha = alpha),
                style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        clipPath(guide.mask) {
            if (mode == GuideMode.GHOST && photo != null) {
                drawRect(guide.backing, size = guide.size, alpha = opacity)
                with(photo) { draw(guide.size, alpha = opacity * 0.94f) }
            }
            for ((weight, path) in guide.details) stroke(weight, path)
        }
        stroke(1.12f, guide.mask)
    }
}

private fun DrawScope.drawPoseVectorSpec(
    spec: PoseVectorSpec,
    boundsLeft: Float,
    boundsTop: Float,
    boundsWidth: Float,
    boundsHeight: Float,
    guideMode: GuideMode,
    color: Color,
    opacity: Float,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    revealFraction: Float,
    baseStrokeDp: Float
) {
    // Keep thumbnails proportional to the same photo frame as the camera guide.
    val aspect = spec.referenceAspect
    val fitWidth = aspect?.let { min(boundsWidth, boundsHeight * it) } ?: boundsWidth
    val fitHeight = aspect?.let { min(boundsHeight, boundsWidth / it) } ?: boundsHeight
    fun mapPt(nx: Float, ny: Float): Offset {
        val sx = (nx - 0.5f) * scale * fitWidth
        val sy = (ny - 0.5f) * scale * fitHeight
        return Offset(
            x = boundsLeft + (0.5f + offsetX) * boundsWidth + sx,
            y = boundsTop + (0.5f + offsetY) * boundsHeight + sy
        )
    }

    // Vector Ghost Fallback (used for custom extracted poses with no bundled sample photo)
    if (guideMode == GuideMode.GHOST && spec.ghostPolygons.isNotEmpty()) {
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
        // Face and finger details merge into specks on small library tiles.
        if (aspect != null && stroke.strokeWeight < 0.6f && fitHeight < 220.dp.toPx()) return@forEachIndexed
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
    val path = smoothPath(stroke, mapPt, reveal)
    if (pathEffect == null) {
        // Keep the white contour readable over bright walls and clothing.
        drawPath(
            path, ObsidianBlack.copy(alpha = color.alpha * 0.44f),
            style = Stroke(width = strokeWidthPx + 1.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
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

private fun smoothPath(
    stroke: PoseStroke,
    mapPt: (Float, Float) -> Offset,
    reveal: Float
): Path {
    val mapped = stroke.points.map { mapPt(it.x, it.y) }
    val countToDraw = min(mapped.size, maxOf(2, (mapped.size * reveal).toInt() + 1))

    val path = Path()
    val closed = stroke.closed && reveal >= 0.96f && mapped.size >= 3
    if (!closed) path.moveTo(mapped[0].x, mapped[0].y)
    if (closed) {
        val start = (mapped.last() + mapped.first()) * 0.5f
        path.moveTo(start.x, start.y)
        mapped.forEachIndexed { i, p ->
            val mid = (p + mapped[(i + 1) % mapped.size]) * 0.5f
            path.quadraticTo(p.x, p.y, mid.x, mid.y)
        }
        path.close()
    } else if (countToDraw == 2) {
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
    }
    return path
}
