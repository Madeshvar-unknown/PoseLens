package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Exposure
import androidx.compose.material.icons.outlined.HdrOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.FocusReticleState
import com.example.model.HdrModeOption
import com.example.model.WhiteBalancePreset
import com.example.ui.theme.CrispOffWhite
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.HudBorderSubtle
import com.example.ui.theme.HudPillScrim
import com.example.ui.theme.HudSheetScrim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.WarmGrayMuted
import com.example.ui.theme.WarmGrayPrimary
import kotlin.math.roundToInt

/**
 * Animated Precision Focus & Face-Metering Reticle shown on tap-to-focus.
 */
@Composable
fun TapFocusReticleOverlay(
    reticle: FocusReticleState?,
    modifier: Modifier = Modifier
) {
    if (reticle == null) return
    val scaleAnim = remember { Animatable(1.45f) }
    LaunchedEffect(reticle.nonce) {
        scaleAnim.snapTo(1.45f)
        scaleAnim.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium))
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = reticle.xNormalized * size.width
        val cy = reticle.yNormalized * size.height
        val box = 62.dp.toPx() * scaleAnim.value
        val half = box * 0.5f
        val corner = 12.dp.toPx()
        val color = if (reticle.isFaceAutoWeighted) ElectricLime else SignalAmber
        val stroke = 1.6.dp.toPx()

        // 4 precision corner brackets
        drawLine(color, Offset(cx - half, cy - half + corner), Offset(cx - half, cy - half), stroke)
        drawLine(color, Offset(cx - half, cy - half), Offset(cx - half + corner, cy - half), stroke)

        drawLine(color, Offset(cx + half - corner, cy - half), Offset(cx + half, cy - half), stroke)
        drawLine(color, Offset(cx + half, cy - half), Offset(cx + half, cy - half + corner), stroke)

        drawLine(color, Offset(cx - half, cy + half - corner), Offset(cx - half, cy + half), stroke)
        drawLine(color, Offset(cx - half, cy + half), Offset(cx - half + corner, cy + half), stroke)

        drawLine(color, Offset(cx + half - corner, cy + half), Offset(cx + half, cy + half), stroke)
        drawLine(color, Offset(cx + half, cy + half), Offset(cx + half, cy + half - corner), stroke)

        // Subtle center metering dot
        drawCircle(color = color.copy(alpha = 0.85f), radius = 2.2.dp.toPx(), center = Offset(cx, cy))
    }
}

/**
 * Compact inline Exposure (EV) slider that appears on tap-to-focus for rapid one-thumb exposure trim.
 */
@Composable
fun QuickEvSliderPill(
    visible: Boolean,
    evStops: Float,
    onEvChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + slideInVertically { -it / 3 },
        exit = fadeOut(tween(150)) + slideOutVertically { -it / 3 },
        modifier = modifier
    ) {
        Surface(
            color = HudPillScrim,
            shape = CircleShape,
            border = BorderStroke(0.8.dp, SignalAmber.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Exposure,
                    contentDescription = "Manual Exposure EV",
                    tint = SignalAmber,
                    modifier = Modifier.size(16.dp)
                )
                Slider(
                    value = evStops,
                    onValueChange = onEvChange,
                    valueRange = -2.0f..2.0f,
                    modifier = Modifier.width(150.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = SignalAmber,
                        activeTrackColor = SignalAmber,
                        inactiveTrackColor = ObsidianHairline
                    )
                )
                val sign = if (evStops > 0.05f) "+" else ""
                Text(
                    text = "${sign}${String.format("%.1f", evStops)} EV",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrispOffWhite
                )
            }
        }
    }
}

/**
 * Pro Imaging Control Panel:
 * - Native HDR Mode (Auto / On / Off) + Vendor ISP / ZSL indicator badges
 * - White Balance Presets (Auto, Daylight, Cloudy, Tungsten, Shade) + AWB Lock toggle
 * - Subtle Warmth / Kelvin trim slider + Manual Exposure (EV) slider
 */
@Composable
fun ProImagingControlPanel(
    visible: Boolean,
    hdrMode: HdrModeOption,
    isVendorHdrActive: Boolean,
    wbPreset: WhiteBalancePreset,
    wbWarmthShift: Float,
    isWbLocked: Boolean,
    evStops: Float,
    onSelectHdr: (HdrModeOption) -> Unit,
    onSelectWbPreset: (WhiteBalancePreset) -> Unit,
    onWbWarmthChange: (Float) -> Unit,
    onToggleWbLock: () -> Unit,
    onEvChange: (Float) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically { -it / 3 },
        exit = fadeOut(tween(150)) + slideOutVertically { -it / 3 },
        modifier = modifier
    ) {
        Surface(
            color = HudSheetScrim,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.8.dp, HudBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .testTag("pro_imaging_panel")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header with native pipeline capability telemetry + Reset + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PRO MODE",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispOffWhite
                        )
                        if (isVendorHdrActive) {
                            PipelineBadge(label = "ISP HDR", active = true)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // AWB Lock toggle
                        Surface(
                            onClick = onToggleWbLock,
                            color = if (isWbLocked) ElectricLime.copy(alpha = 0.16f) else ObsidianElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, if (isWbLocked) ElectricLime else ObsidianHairline),
                            modifier = Modifier.testTag("wb_lock_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isWbLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                    contentDescription = "Lock White Balance",
                                    tint = if (isWbLocked) ElectricLime else WarmGrayPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isWbLocked) "WB LOCK" else "AWB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isWbLocked) ElectricLime else WarmGrayPrimary
                                )
                            }
                        }

                        // Reset WB & EV
                        Surface(
                            onClick = onReset,
                            color = ObsidianElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, ObsidianHairline)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.RestartAlt,
                                contentDescription = "Reset WB and EV",
                                tint = WarmGrayPrimary,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .size(15.dp)
                            )
                        }

                        // Close Pro Panel
                        Surface(
                            onClick = onClose,
                            color = ObsidianElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, ObsidianHairline),
                            modifier = Modifier.testTag("pro_panel_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Pro Mode",
                                tint = WarmGrayPrimary,
                                modifier = Modifier
                                    .padding(5.dp)
                                    .size(15.dp)
                            )
                        }
                    }
                }

                // HDR Toggle Row (Auto / On / Off)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.HdrOn,
                        contentDescription = null,
                        tint = WarmGrayPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    HdrModeOption.entries.forEach { mode ->
                        val active = hdrMode == mode
                        Surface(
                            onClick = { onSelectHdr(mode) },
                            color = if (active) CrispOffWhite else ObsidianElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, if (active) CrispOffWhite else ObsidianHairline),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("hdr_mode_${mode.name}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianBlack else WarmGrayPrimary
                                )
                            }
                        }
                    }
                }

                // White Balance Preset Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(WhiteBalancePreset.entries, key = { it.name }) { preset ->
                        val active = wbPreset == preset
                        Surface(
                            onClick = { onSelectWbPreset(preset) },
                            color = if (active) ElectricLime else ObsidianElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, if (active) ElectricLime else ObsidianHairline),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("wb_preset_${preset.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = preset.label.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianBlack else CrispOffWhite
                                )
                                Text(
                                    text = preset.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianBlack.copy(alpha = 0.7f) else WarmGrayMuted
                                )
                            }
                        }
                    }
                }

                // Warmth / Kelvin Fine Trim Slider
                val displayKelvin = (wbPreset.kelvin + (wbWarmthShift * 1400f).roundToInt()).coerceIn(2800, 8200)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = SignalAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${displayKelvin}K",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGrayPrimary,
                        modifier = Modifier.width(44.dp)
                    )
                    Slider(
                        value = wbWarmthShift,
                        onValueChange = onWbWarmthChange,
                        valueRange = -1f..1f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = SignalAmber,
                            activeTrackColor = SignalAmber,
                            inactiveTrackColor = ObsidianHairline
                        )
                    )
                }

                // Manual Exposure (EV) Slider
                val evSign = if (evStops > 0.05f) "+" else ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Exposure,
                        contentDescription = null,
                        tint = ElectricLime,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${evSign}${String.format("%.1f", evStops)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispOffWhite,
                        modifier = Modifier.width(44.dp)
                    )
                    Slider(
                        value = evStops,
                        onValueChange = onEvChange,
                        valueRange = -2.0f..2.0f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricLime,
                            activeTrackColor = ElectricLime,
                            inactiveTrackColor = ObsidianHairline
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PipelineBadge(label: String, active: Boolean) {
    Surface(
        color = if (active) ElectricLime.copy(alpha = 0.14f) else ObsidianElevated,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.6.dp, if (active) ElectricLime.copy(alpha = 0.6f) else ObsidianHairline)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) ElectricLime else WarmGrayMuted,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
