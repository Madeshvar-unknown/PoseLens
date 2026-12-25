package com.example

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.camera.cameraQuarterTurns
import com.example.camera.PhotoCapturePipeline
import com.example.camera.relativeRoll
import com.example.model.AspectRatioMode
import com.example.ui.components.computeAspectFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraFramingTest {
    @Test fun landscapeAndPortrait() {
        for ((turns, angle) in listOf(0f, 90f, 180f, -90f).withIndex()) {
            assertEquals(turns, cameraQuarterTurns(angle, 9.81, 0))
            assertEquals(0f, relativeRoll(angle, turns), 0.001f)
            for (mode in AspectRatioMode.entries) {
                val frame = computeAspectFrame(Size(720f, 1600f), mode.ratio)
                val rotated = frame.oriented(turns)
                assertEquals(frame.center.x, rotated.center.x, 0.001f)
                assertEquals(frame.center.y, rotated.center.y, 0.001f)
                assertEquals(if (turns % 2 == 0) mode.ratio else 1f / mode.ratio,
                    rotated.width / rotated.height, 0.001f)
                assertTrue(frame.bottom <= 1600 && frame.right <= 720)
            }
        }
    }

    @Test fun steadyAtBoundariesAndFlat() {
        assertEquals(0, cameraQuarterTurns(47f, 9.81, 0))
        assertEquals(1, cameraQuarterTurns(43f, 9.81, 1))
        assertEquals(3, cameraQuarterTurns(0f, 1.0, 3))
        val frame = computeAspectFrame(Size(720f, 1600f), 0.8f)
        assertEquals(-0.1f, frame.guidePan(Offset(72f, 0f), 1).y, 0.001f)
        assertEquals(0.1f, frame.guidePan(Offset(72f, 0f), 3).y, 0.001f)
    }

    @Test fun naturalToneCurveAndResolution() {
        val heap = 256L * 1024 * 1024
        assertEquals(1, PhotoCapturePipeline.captureSampleSize(4032, 3024, heap))
        assertEquals(2, PhotoCapturePipeline.captureSampleSize(8064, 6048, heap))
        for (hdr in listOf(false, true)) {
            val curve = PhotoCapturePipeline.naturalCurve(1f, hdr)
            assertEquals(0, curve.first())
            assertEquals(255, curve.last())
            assertTrue((1..255).all { curve[it] >= curve[it - 1] })
            assertTrue(curve[192] - curve[64] > 128)
        }
        assertTrue(PhotoCapturePipeline.naturalCurve(1f, true)[225] < 225)
    }
}
