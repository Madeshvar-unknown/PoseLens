package com.example

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalView
import android.graphics.Bitmap
import android.graphics.Matrix
import java.io.File
import com.example.data.PoseCatalog
import com.example.model.*
import com.example.ui.components.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CameraControlsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fixedFourCardsAndShutter() {
        val rotation = mutableIntStateOf(0)
        val poses = PoseCatalog.poses
        lateinit var root: android.view.View
        compose.setContent {
            root = LocalView.current
            Box(Modifier.fillMaxSize().background(Color(0xFF363A40))) {
                ViewfinderGuideOverlay(poses.first(), GuideMode.WIREFRAME, GuideTransform(),
                    AspectRatioMode.PORTRAIT_4_5, SensorTelemetry(quarterTurns = rotation.intValue),
                    0, false, false)
                Column(
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(top = 12.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InlinePoseOpacityBar(true, poses.first(), GuideTransform(), GuideMode.WIREFRAME,
                        1f, {}, {}, {}, {})
                    FilmstripPoseScrubber(poses, poses.first().id, GuideMode.WIREFRAME,
                        false, SceneEnvironment.STREET, 1f, {}, {})
                    PrimaryShutterActionRow(null, 0, 0, 0, false, {}, {}, {})
                }
            }
        }
        compose.waitForIdle()
        fun shutter() = compose.onNodeWithTag("shutter_button").fetchSemanticsNode().boundsInRoot
        val initial = shutter()
        for (turn in listOf(1, 3, 0)) {
            compose.runOnIdle { rotation.intValue = turn }
            compose.waitForIdle()
            assertEquals(initial, shutter())
            val frame = compose.runOnIdle {
                Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also {
                    root.draw(android.graphics.Canvas(it))
                }
            }
            val file = File("build/framing/turn-$turn.png")
            requireNotNull(file.parentFile).mkdirs()
            val upright = Bitmap.createBitmap(frame, 0, 0, frame.width, frame.height,
                Matrix().apply { setRotate(-90f * turn) }, false)
            file.outputStream().use { upright.compress(Bitmap.CompressFormat.PNG, 100, it) }
            if (upright !== frame) upright.recycle()
            frame.recycle()
            poses.take(4).forEach { compose.onNodeWithTag("scrubber_pose_${it.id}").assertIsDisplayed() }
            compose.onNodeWithTag("scrubber_pose_pose_05").assertIsNotDisplayed()
        }
    }
}
