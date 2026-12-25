package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.GuideMode
import com.example.model.GuideTransform
import com.example.ui.components.FrameRect
import com.example.ui.components.ReferenceGuide
import com.example.ui.components.drawReferenceGuide
import java.io.File
import android.graphics.BitmapFactory
import com.example.camera.PhotoCapturePipeline
import com.example.model.AspectRatioMode
import com.example.model.EditorialLookCatalog
import androidx.test.core.app.ApplicationProvider
import com.example.data.PoseCatalog
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CameraGuideRenderTest {
    @Test fun catalogGuides() {
        val resources = ApplicationProvider.getApplicationContext<Context>().resources
        for (pose in PoseCatalog.poses) {
            val photo = BitmapFactory.decodeResource(resources, requireNotNull(pose.samplePhotoRes))
            check(photo.width == 538 && photo.height == 720)
            val spec = pose.vectorSpec
            val guide = ReferenceGuide(spec, requireNotNull(spec.referenceAspect))
            val frame = FrameRect(0f, 0f, guide.size.width, guide.size.height)
            val target = Bitmap.createBitmap(538, 720, Bitmap.Config.ARGB_8888)
            val outline = Bitmap.createBitmap(538, 720, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outline.asImageBitmap())
            CanvasDrawScope().draw(Density(2.625f), LayoutDirection.Ltr, canvas, guide.size) {
                drawReferenceGuide(
                    guide, BitmapPainter(photo.asImageBitmap()), frame, GuideTransform(),
                    0f, GuideMode.WIREFRAME, 1f
                )
            }
            val linePixels = IntArray(538 * 720)
            outline.getPixels(linePixels, 0, 538, 0, 0, 538, 720)
            check(linePixels.any { Color.alpha(it) > 200 }) { pose.id }
            check(linePixels.all { Color.red(it) == Color.green(it) && Color.green(it) == Color.blue(it) }) { pose.id }
            val lineFile = File("build/outline-renders/${pose.id}.png")
            requireNotNull(lineFile.parentFile).mkdirs()
            lineFile.outputStream().use { outline.compress(Bitmap.CompressFormat.PNG, 100, it) }
            outline.recycle()
            CanvasDrawScope().draw(Density(2.625f), LayoutDirection.Ltr, Canvas(target.asImageBitmap()), guide.size) {
                drawReferenceGuide(
                    guide, BitmapPainter(photo.asImageBitmap()), frame, GuideTransform(),
                    0f, GuideMode.GHOST, 1f
                )
            }
            val file = File("build/guide-renders/${pose.id}.png")
            requireNotNull(file.parentFile).mkdirs()
            file.outputStream().use { target.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val pixels = IntArray(538 * 720)
            target.getPixels(pixels, 0, 538, 0, 0, 538, 720)
            check(pixels.any { Color.alpha(it) > 200 }) { pose.id }
            check(pixels.any { Color.alpha(it) == 0 }) { pose.id }
            // No stool legs below the bent boot, or isolated shoe beyond the ottoman.
            val excluded = when (pose.id) {
                "pose_15" -> android.graphics.Rect(100, 580, 340, 720)
                "pose_21" -> android.graphics.Rect(0, 545, 538, 720)
                else -> null
            }
            if (excluded != null) {
                for (y in excluded.top until excluded.bottom) {
                    for (x in excluded.left until excluded.right) {
                        val i = y * target.width + x
                        check(pixels[i] == 0 && linePixels[i] == 0) { "${pose.id} stray pixel at $x, $y" }
                    }
                }
            }
            // Interior pixels must come from the corresponding source pixel.
            // Skip strokes and antialiased edges using the expected fill alpha.
            val source = IntArray(pixels.size)
            photo.getPixels(source, 0, 538, 0, 0, 538, 720)
            var samples = 0
            var matches = 0
            for (index in pixels.indices) {
                val pixel = pixels[index]
                if (Color.alpha(pixel) !in 231..233) continue
                if (Color.alpha(linePixels[index]) != 0) continue
                samples++
                val x = index % 538
                val y = index / 538
                val t = (x * 538f + y * 720f) / (538 * 538 + 720 * 720)
                val backing = if (t < 0.66f) 170 + 30 * t / 0.66f else 200 - 51 * (t - 0.66f) / 0.34f
                val expected = 0.744f * Color.red(source[index]) + 0.256f * backing
                if (kotlin.math.abs(Color.red(pixel) - expected) < 6f) matches++
            }
            check(samples > 200 && matches >= samples * 0.95f) {
                "${pose.id}: $matches aligned pixels out of $samples sampled"
            }
            target.recycle()
            photo.recycle()
        }
    }

    @Test fun savePipelinePreservesOrientationAndNeutralColors() {
        val pipeline = PhotoCapturePipeline
        for ((width, height) in listOf(400 to 300, 300 to 400)) {
            val src = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            for (mode in AspectRatioMode.entries) {
                val crop = pipeline.cropToAspectRatio(src, mode)
                val expected = if (width > height) 1f / mode.ratio else mode.ratio
                check(kotlin.math.abs(crop.width.toFloat() - expected * crop.height) < 2)
                if (crop !== src) crop.recycle()
            }
            src.recycle()
        }
        val strip = Bitmap.createBitmap(256, 33, Bitmap.Config.ARGB_8888)
        for (i in 0..255) strip.setPixel(i, 32, Color.rgb(i, i, i))
        strip.setPixel(0, 0, Color.rgb(160, 112, 80))
        val graded = pipeline.applyEditorialLook(
            strip, EditorialLookCatalog.byId("natural_color"), 0.85f, 0f, true, false
        )
        var last = -1
        for (i in 0..255) {
            val pixel = graded.getPixel(i, 32)
            val red = Color.red(pixel)
            check(red == Color.green(pixel) && red == Color.blue(pixel))
            check(red >= last)
            last = red
        }
        check(Color.red(graded.getPixel(225, 32)) < 225)
        check(Color.red(graded.getPixel(0, 0)) - Color.blue(graded.getPixel(0, 0)) > 80)
        graded.recycle()
        strip.recycle()
    }
}
