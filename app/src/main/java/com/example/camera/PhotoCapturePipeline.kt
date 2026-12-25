package com.example.camera

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import com.example.model.AspectRatioMode
import com.example.model.EditorialLook
import com.example.model.EditorialLookCatalog
import com.example.model.NormalizedPoint
import com.example.model.PoseStroke
import com.example.model.PoseVectorSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.min
import kotlin.random.Random

data class CaptureResult(
    val savedUri: Uri?,
    val rawUri: Uri? = null,
    val burstFramesEvaluated: Int = 1,
    val usedDualSave: Boolean = false
)

/**
 * Handles zero-latency ImageCapture, micro-movement Candid Catch burst selection, aspect ratio
 * cropping, non-destructive Editorial Look grading (with film grain & halation), MediaStore
 * saving without watermarks, and custom reference silhouette extraction.
 */
object PhotoCapturePipeline {

    suspend fun captureSingleFrame(
        imageCapture: ImageCapture,
        executor: Executor,
        mirrorHorizontally: Boolean
    ): Bitmap? = withTimeoutOrNull(8_000L) {
        suspendCancellableCoroutine { cont ->
            try {
                imageCapture.takePicture(
                    executor,
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: ImageProxy) {
                            try {
                                val bmp = imageProxyToBitmap(image, mirrorHorizontally)
                                if (cont.isActive) cont.resume(bmp)
                            } catch (_: Throwable) {
                                if (cont.isActive) cont.resume(null)
                            } finally {
                                try {
                                    image.close()
                                } catch (_: Throwable) {
                                }
                            }
                        }

                        override fun onError(exception: ImageCaptureException) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                )
            } catch (_: Throwable) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    /**
     * Captures a rapid 3-frame micro-burst for kinetic poses ("Candid Catch") and automatically
     * selects the single sharpest frame with strongest upper-third facial/eye clarity.
     */
    suspend fun captureCandidBurstAndSelectBest(
        imageCapture: ImageCapture,
        executor: Executor,
        mirrorHorizontally: Boolean,
        frameCount: Int = 3
    ): Pair<Bitmap?, Int> = withContext(Dispatchers.Default) {
        var winner: Bitmap? = null
        var bestScore = -1f
        var count = 0
        repeat(frameCount) { idx ->
            captureSingleFrame(imageCapture, executor, mirrorHorizontally)?.let { frame ->
                count++
                val score = evaluateSharpnessAndEyeClarity(frame)
                if (score > bestScore) {
                    winner?.recycle()
                    winner = frame
                    bestScore = score
                } else frame.recycle()
            }
            if (idx < frameCount - 1) delay(120L)
        }
        winner to count
    }

    /**
     * Crops, applies editorial film color grade + optional grain/halation + vignette, and saves
     * directly to device gallery via MediaStore (zero watermarks, zero broad storage permissions).
     */
    suspend fun processAndSaveBitmap(
        context: Context,
        sourceBitmap: Bitmap,
        aspectRatio: AspectRatioMode,
        look: EditorialLook,
        lookIntensity: Float,
        wbWarmthShift: Float = 0f,
        softwareHdrHighlightProtect: Boolean = false,
        grainAndHalationEnabled: Boolean,
        dualSaveEnabled: Boolean,
        burstFramesEvaluated: Int = 1
    ): CaptureResult = withContext(Dispatchers.IO) {
        val cropped = cropToAspectRatio(sourceBitmap, aspectRatio)
        if (cropped !== sourceBitmap) {
            sourceBitmap.recycle()
        }

        val hasGrade = !CameraImagingEngine.isIdentityMatrix(
            look = look,
            lookIntensity = lookIntensity,
            wbWarmthShift = wbWarmthShift,
            softwareHdrHighlightProtect = softwareHdrHighlightProtect
        )
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())

        var rawUri: Uri? = null
        val savedUri: Uri?

        if (hasGrade) {
            if (dualSaveEnabled && look.id != "true_neutral" && lookIntensity > 0.02f) {
                rawUri = saveJpegToMediaStore(context, cropped, "PoseLens_${stamp}_RAW.jpg")
            }
            val graded = applyEditorialLook(
                src = cropped,
                look = look,
                intensity = lookIntensity,
                wbWarmthShift = wbWarmthShift,
                softwareHdrHighlightProtect = softwareHdrHighlightProtect,
                enableGrainAndHalation = grainAndHalationEnabled
            )
            savedUri = saveJpegToMediaStore(context, graded, "PoseLens_${stamp}_${look.shortCode}.jpg")
            graded.recycle()
            cropped.recycle()
        } else {
            val finalBmp = if (grainAndHalationEnabled) {
                applyEditorialLook(
                    src = cropped,
                    look = look,
                    intensity = 1f,
                    wbWarmthShift = 0f,
                    softwareHdrHighlightProtect = false,
                    enableGrainAndHalation = true
                ).also { cropped.recycle() }
            } else {
                cropped
            }
            savedUri = saveJpegToMediaStore(context, finalBmp, "PoseLens_${stamp}.jpg")
            finalBmp.recycle()
        }

        CaptureResult(
            savedUri = savedUri,
            rawUri = rawUri,
            burstFramesEvaluated = burstFramesEvaluated,
            usedDualSave = hasGrade && dualSaveEnabled && rawUri != null
        )
    }

    /**
     * Extracts a clean, resolution-independent wireframe contour from any gallery photo picked via
     * Android Photo Picker ("Bring Your Own Reference").
     */
    suspend fun extractPoseFromPhotoUri(
        context: Context,
        uri: Uri
    ): PoseVectorSpec? = withContext(Dispatchers.Default) {
        val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            BitmapFactory.decodeStream(stream, null, opts)
        } ?: return@withContext null

        val gridW = 48
        val gridH = 64
        val scaled = Bitmap.createScaledBitmap(raw, gridW, gridH, true)
        if (scaled !== raw) raw.recycle()

        val luma = FloatArray(gridW * gridH)
        val pixels = IntArray(gridW * gridH)
        scaled.getPixels(pixels, 0, gridW, 0, 0, gridW, gridH)
        scaled.recycle()

        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            luma[i] = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
        }

        // Compute Sobel gradient magnitude
        val edge = FloatArray(gridW * gridH)
        var maxEdge = 0.001f
        for (y in 1 until gridH - 1) {
            for (x in 1 until gridW - 1) {
                val gx = -luma[(y - 1) * gridW + (x - 1)] + luma[(y - 1) * gridW + (x + 1)] -
                    2f * luma[y * gridW + (x - 1)] + 2f * luma[y * gridW + (x + 1)] -
                    luma[(y + 1) * gridW + (x - 1)] + luma[(y + 1) * gridW + (x + 1)]
                val gy = -luma[(y - 1) * gridW + (x - 1)] - 2f * luma[(y - 1) * gridW + x] -
                    luma[(y - 1) * gridW + (x + 1)] +
                    luma[(y + 1) * gridW + (x - 1)] + 2f * luma[(y + 1) * gridW + x] +
                    luma[(y + 1) * gridW + (x + 1)]
                val mag = hypot(gx, gy)
                edge[y * gridW + x] = mag
                if (mag > maxEdge) maxEdge = mag
            }
        }

        // Extract clean left/right outer silhouette envelope per vertical slice for crisp line art
        val threshold = maxEdge * 0.24f
        val leftContour = mutableListOf<NormalizedPoint>()
        val rightContour = mutableListOf<NormalizedPoint>()
        val internalStrokes = mutableListOf<PoseStroke>()

        for (y in 4 until gridH - 4 step 2) {
            var leftX = -1
            var rightX = -1
            for (x in 3 until gridW - 3) {
                if (edge[y * gridW + x] > threshold) {
                    if (leftX == -1) leftX = x
                    rightX = x
                }
            }
            if (leftX != -1 && rightX - leftX >= 3) {
                val ny = y.toFloat() / (gridH - 1)
                leftContour += NormalizedPoint(leftX.toFloat() / (gridW - 1), ny)
                rightContour += NormalizedPoint(rightX.toFloat() / (gridW - 1), ny)
            }
        }

        if (leftContour.size < 4) return@withContext null

        val smoothLeft = smoothPoints(leftContour)
        val smoothRight = smoothPoints(rightContour)
        val ghostPolygon = smoothLeft + smoothRight.reversed()

        // Also capture strongest horizontal internal feature line (e.g., shoulders / eyes)
        val topY = smoothLeft.first().y
        val bottomY = smoothLeft.last().y
        val eyeY = (topY + (bottomY - topY) * 0.18f).coerceIn(0.16f, 0.48f)

        val strokes = mutableListOf(
            PoseStroke(points = smoothLeft, closed = false, strokeWeight = 1.05f),
            PoseStroke(points = smoothRight, closed = false, strokeWeight = 1.05f),
            PoseStroke(
                points = listOf(smoothLeft.first(), smoothRight.first()),
                closed = false,
                strokeWeight = 0.9f
            )
        )
        strokes += internalStrokes

        val minX = ghostPolygon.minOf { it.x }
        val maxX = ghostPolygon.maxOf { it.x }

        PoseVectorSpec(
            strokes = strokes,
            ghostPolygons = listOf(ghostPolygon),
            eyeLineY = eyeY,
            targetCenterX = (minX + maxX) * 0.5f,
            targetCenterY = (topY + bottomY) * 0.5f,
            targetBoxWidth = (maxX - minX).coerceIn(0.24f, 0.82f),
            targetBoxHeight = (bottomY - topY).coerceIn(0.28f, 0.84f)
        )
    }

    private fun smoothPoints(pts: List<NormalizedPoint>): List<NormalizedPoint> {
        if (pts.size < 3) return pts
        return pts.mapIndexed { i, p ->
            if (i == 0 || i == pts.lastIndex) p
            else {
                val prev = pts[i - 1]
                val next = pts[i + 1]
                NormalizedPoint(
                    x = (prev.x + p.x * 2f + next.x) * 0.25f,
                    y = (prev.y + p.y * 2f + next.y) * 0.25f
                )
            }
        }
    }

    private fun imageProxyToBitmap(image: ImageProxy, mirrorHorizontally: Boolean): Bitmap? {
        return try {
            val buffer: ByteBuffer = image.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = captureSampleSize(bounds.outWidth, bounds.outHeight, Runtime.getRuntime().maxMemory())
            }
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
            val rotation = image.imageInfo.rotationDegrees
            if (rotation == 0 && !mirrorHorizontally) return decoded

            val matrix = Matrix().apply {
                if (rotation != 0) postRotate(rotation.toFloat())
                if (mirrorHorizontally) postScale(-1f, 1f)
            }
            val transformed = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (transformed !== decoded) decoded.recycle()
            transformed
        } catch (_: Throwable) {
            null
        }
    }

    // Budget for a burst winner, a decoded frame and its rotated copy plus
    // JPEG data and UI. Keep normal 12 MP captures intact on 256 MB heaps.
    internal fun captureSampleSize(width: Int, height: Int, heapBytes: Long): Int {
        val budget = min(16_000_000L, heapBytes / 20)
        var sample = 1
        while ((width / sample).toLong() * (height / sample) > budget) sample *= 2
        return sample
    }

    internal fun cropToAspectRatio(src: Bitmap, mode: AspectRatioMode): Bitmap {
        val targetRatio = if (src.width > src.height) 1f / mode.ratio else mode.ratio
        val w = src.width
        val h = src.height
        val currentRatio = w.toFloat() / h.toFloat()
        if (abs(currentRatio - targetRatio) < 0.015f) return src

        val cropW: Int
        val cropH: Int
        if (currentRatio > targetRatio) {
            cropH = h
            cropW = (h * targetRatio).toInt().coerceIn(1, w)
        } else {
            cropW = w
            cropH = (w / targetRatio).toInt().coerceIn(1, h)
        }
        val x = ((w - cropW) / 2).coerceAtLeast(0)
        val y = ((h - cropH) / 2).coerceAtLeast(0)
        return Bitmap.createBitmap(src, x, y, cropW, cropH)
    }

    internal fun applyEditorialLook(
        src: Bitmap,
        look: EditorialLook,
        intensity: Float,
        wbWarmthShift: Float,
        softwareHdrHighlightProtect: Boolean,
        enableGrainAndHalation: Boolean
    ): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)

        val natural = look.id == EditorialLookCatalog.NATURAL_COLOR
        // 1. Unified ColorMatrix (Editorial Look + WB Warmth + HDR highlight shoulder)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val cm = CameraImagingEngine.buildUnifiedColorMatrix(
            look = look,
            lookIntensity = intensity,
            wbWarmthShift = wbWarmthShift,
            softwareHdrHighlightProtect = softwareHdrHighlightProtect && !natural
        )
        paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(src, 0f, 0f, paint)
        if (natural) applyNaturalContrast(out, intensity, softwareHdrHighlightProtect)

        // 2. Subtle Halation highlight bloom (warm screen-like edge glow)
        val halationAmt = if (enableGrainAndHalation) max(look.defaultHalation, 0.16f) else look.defaultHalation * 0.45f
        if (halationAmt > 0.04f && intensity > 0.1f) {
            val halationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    out.width * 0.5f,
                    out.height * 0.36f,
                    max(out.width, out.height) * 0.72f,
                    intArrayOf(
                        Color.argb((halationAmt * intensity * 42).toInt().coerceIn(0, 38), 255, 190, 145),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, out.width.toFloat(), out.height.toFloat(), halationPaint)
        }

        // 3. Subtle photographic vignette
        val vig = look.vignetteStrength * intensity
        if (vig > 0.04f) {
            val vigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    out.width * 0.5f,
                    out.height * 0.5f,
                    max(out.width, out.height) * 0.74f,
                    intArrayOf(
                        Color.TRANSPARENT,
                        Color.argb((vig * 165).toInt().coerceIn(0, 140), 10, 10, 10)
                    ),
                    floatArrayOf(0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, out.width.toFloat(), out.height.toFloat(), vigPaint)
        }

        // 4. Lightweight film grain (sparse micro-speckle pass for authentic analog texture)
        val grainStrength = if (enableGrainAndHalation) max(look.defaultGrain, 0.22f) else 0f
        if (grainStrength > 0.04f) {
            val grainPaint = Paint().apply { isAntiAlias = false }
            val rng = Random(System.nanoTime())
            val speckCount = ((out.width * out.height) / 140).coerceIn(2500, 18000)
            val alpha = (grainStrength * 44).toInt().coerceIn(8, 36)
            for (i in 0 until speckCount) {
                val gx = rng.nextFloat() * out.width
                val gy = rng.nextFloat() * out.height
                val bright = rng.nextBoolean()
                grainPaint.color = if (bright) Color.argb(alpha, 245, 242, 236) else Color.argb(alpha, 16, 16, 16)
                canvas.drawRect(gx, gy, gx + 1.8f, gy + 1.8f, grainPaint)
            }
        }

        return out
    }

    // Smooth S curve with fixed black and white endpoints. Taper the
    // upper midtones in backlit scenes without lifting the black point.
    internal fun naturalCurve(intensity: Float, protectHighlights: Boolean) = IntArray(256) { code ->
        val x = code / 255f
        val contrast = 0.32f * intensity.coerceIn(0f, 1f) * (2f * x - 1f)
        val shoulder = if (protectHighlights) 0.41f * x * x else 0f
        (code + 255f * x * (1f - x) * (contrast - shoulder)).roundToInt().coerceIn(0, 255)
    }

    private fun applyNaturalContrast(bitmap: Bitmap, intensity: Float, protectHighlights: Boolean) {
        val lut = naturalCurve(intensity, protectHighlights)
        val width = bitmap.width
        val rows = IntArray(width * 32)
        for (y in 0 until bitmap.height step 32) {
            val height = min(32, bitmap.height - y)
            bitmap.getPixels(rows, 0, width, 0, y, width, height)
            for (i in 0 until width * height) {
                val c = rows[i]
                rows[i] = Color.rgb(lut[Color.red(c)], lut[Color.green(c)], lut[Color.blue(c)])
            }
            bitmap.setPixels(rows, 0, width, 0, y, width, height)
        }
    }

    private fun evaluateSharpnessAndEyeClarity(bmp: Bitmap): Float {
        // Evaluate Laplacian high-frequency variance in upper-middle facial zone
        val sampleW = 64
        val sampleH = 84
        val small = Bitmap.createScaledBitmap(bmp, sampleW, sampleH, false)
        val pixels = IntArray(sampleW * sampleH)
        small.getPixels(pixels, 0, sampleW, 0, 0, sampleW, sampleH)
        small.recycle()

        var sharpnessSum = 0f
        var count = 0
        for (y in (sampleH / 6) until (sampleH * 2 / 3)) {
            for (x in (sampleW / 5) until (sampleW * 4 / 5)) {
                val c = lumaOf(pixels[y * sampleW + x])
                val l = lumaOf(pixels[y * sampleW + x - 1])
                val r = lumaOf(pixels[y * sampleW + x + 1])
                val u = lumaOf(pixels[(y - 1) * sampleW + x])
                val d = lumaOf(pixels[(y + 1) * sampleW + x])
                val lap = abs(4f * c - l - r - u - d)
                // Weight upper-third eye region slightly higher
                val weight = if (y < sampleH * 0.42f) 1.35f else 1.0f
                sharpnessSum += lap * weight
                count++
            }
        }
        return sharpnessSum / count.coerceAtLeast(1)
    }

    private fun lumaOf(color: Int): Float {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return (0.299f * r + 0.587f * g + 0.114f * b) / 255f
    }

    private fun saveJpegToMediaStore(context: Context, bitmap: Bitmap, displayName: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PoseLens")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return null
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 97, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
                uri
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "PoseLens")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, displayName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 97, out)
                }
                Uri.fromFile(file)
            }
        } catch (_: Throwable) {
            null
        }
    }
}
