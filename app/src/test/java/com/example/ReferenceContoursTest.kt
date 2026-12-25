package com.example

import com.example.data.PoseCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReferenceContoursTest {
    @Test fun everyBundledPhotoHasCompleteNormalizedContours() {
        assertEquals(56, PoseCatalog.poses.size)
        for (pose in PoseCatalog.poses) {
            val spec = pose.vectorSpec
            assertEquals(pose.id, 538f / 720f, requireNotNull(spec.referenceAspect), 0.0001f)
            assertTrue(pose.id, spec.strokes.any { it.closed })
            assertTrue(pose.id, spec.strokes.any { !it.closed })
            for (stroke in spec.strokes) {
                assertTrue(pose.id, stroke.points.size >= if (stroke.closed) 3 else 2)
                assertTrue(pose.id, stroke.points.all { it.x in 0f..1f && it.y in 0f..1f })
            }
        }
    }

    @Test fun detailedGuidesKeepEyesAndShoeTipsInPhotoCoordinates() {
        val landmarks = mapOf(
            "pose_01" to Triple(260, 148, 674),
            "pose_02" to Triple(274, 208, 652),
            "pose_03" to Triple(205, 192, 661),
            "pose_07" to Triple(282, 166, 687),
            "pose_11" to Triple(381, 302, 663)
        )
        for ((id, expected) in landmarks) {
            val spec = requireNotNull(PoseCatalog.byId(id)).vectorSpec
            val (eyeX, eyeY, soleY) = expected
            assertEquals(id, eyeX.toFloat(), spec.targetCenterX * 538f, 0.1f)
            assertEquals(id, eyeY.toFloat(), spec.eyeLineY * 720f, 0.1f)
            val mask = spec.strokes.filter { it.closed }.map { it.points }
            assertEquals(id, mask, spec.ghostPolygons)
            assertEquals(id, soleY.toFloat(), mask.flatten().maxOf { it.y } * 720f, 0.1f)
        }
    }
}
