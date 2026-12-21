package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.FlashAuto
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AspectRatioMode
import com.example.model.EditorialLook
import com.example.model.FlashModeOption
import com.example.model.GuideMode
import com.example.model.GuideTransform
import com.example.model.PoseItem
import com.example.model.SceneEnvironment
import com.example.model.ShotListPack
import com.example.model.TimerOption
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
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Calm, symmetric Top Bar:
 * - Left: Flash button + direct PRO mode toggle pill
 * - Center: Compact Settings pill ("4:5 • 1x ▾") that toggles the Camera Tools Tray
 * - Right: Editorial Look swatch pill + Pose Library Grid button
 */
@Composable
fun MinimalTopBar(
    flashMode: FlashModeOption,
    aspectRatio: AspectRatioMode,
    activeZoomRatio: Float,
    timerOption: TimerOption,
    activeLook: EditorialLook,
    isToolsTrayOpen: Boolean,
    isImagingControlsOpen: Boolean,
    isProModeActive: Boolean,
    isLookStripOpen: Boolean,
    hudAlpha: Float,
    onCycleFlash: () -> Unit,
    onToggleProMode: () -> Unit,
    onToggleToolsTray: () -> Unit,
    onToggleLookStrip: () -> Unit,
    onOpenPoseLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zoomLabel = when {
        activeZoomRatio < 0.85f -> "0.5x"
        activeZoomRatio >= 1.75f -> "2x"
        else -> "1x"
    }
    val summaryText = buildString {
        append(aspectRatio.label)
        append(" • ")
        append(zoomLabel)
        if (timerOption != TimerOption.OFF) {
            append(" • ")
            append(timerOption.label)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(hudAlpha)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Flash + Direct PRO Mode Toggle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onCycleFlash,
                color = HudPillScrim,
                shape = CircleShape,
                border = BorderStroke(
                    0.8.dp,
                    if (flashMode != FlashModeOption.OFF) SignalAmber.copy(alpha = 0.65f) else HudBorderSubtle
                ),
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("top_flash_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val icon = when (flashMode) {
                        FlashModeOption.OFF -> Icons.Outlined.FlashOff
                        FlashModeOption.ON -> Icons.Outlined.FlashOn
                        FlashModeOption.AUTO -> Icons.Outlined.FlashAuto
                        FlashModeOption.TORCH -> Icons.Outlined.LightMode
                        FlashModeOption.SCREEN_FILL -> Icons.Outlined.LightMode
                    }
                    val tint = when (flashMode) {
                        FlashModeOption.OFF -> CrispOffWhite
                        FlashModeOption.TORCH -> ElectricLime
                        else -> SignalAmber
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = stringResource(R.string.cd_flash_toggle),
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                onClick = onToggleProMode,
                color = when {
                    isImagingControlsOpen -> ElectricLime
                    isProModeActive -> ElectricLime.copy(alpha = 0.18f)
                    else -> HudPillScrim
                },
                shape = CircleShape,
                border = BorderStroke(
                    0.8.dp,
                    if (isImagingControlsOpen || isProModeActive) ElectricLime else HudBorderSubtle
                ),
                modifier = Modifier
                    .height(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("top_pro_mode_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 11.dp)
                ) {
                    Text(
                        text = "PRO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            isImagingControlsOpen -> ObsidianBlack
                            isProModeActive -> ElectricLime
                            else -> CrispOffWhite
                        }
                    )
                }
            }
        }

        // Center: Single unified Camera Tools Trigger Pill
        Surface(
            onClick = onToggleToolsTray,
            color = if (isToolsTrayOpen) CrispOffWhite else HudPillScrim,
            shape = CircleShape,
            border = BorderStroke(
                0.8.dp,
                if (isToolsTrayOpen) CrispOffWhite else HudBorderSubtle
            ),
            modifier = Modifier
                .height(40.dp)
                .minimumInteractiveComponentSize()
                .testTag("top_tools_tray_button")
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isToolsTrayOpen) ObsidianBlack else CrispOffWhite,
                    maxLines = 1
                )
                Icon(
                    imageVector = if (isToolsTrayOpen) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Camera tools",
                    tint = if (isToolsTrayOpen) ObsidianBlack else WarmGrayPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Right: Editorial Look Dot + Pose Library Grid
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onToggleLookStrip,
                color = if (isLookStripOpen) CrispOffWhite else HudPillScrim,
                shape = CircleShape,
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (activeLook.id != "true_neutral") ElectricLime.copy(alpha = 0.65f) else HudBorderSubtle
                ),
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("top_editorial_looks_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(activeLook.swatchPrimary, activeLook.swatchSecondary)
                                )
                            )
                            .border(1.dp, ObsidianBlack.copy(alpha = 0.45f), CircleShape)
                    )
                }
            }

            Surface(
                onClick = onOpenPoseLibrary,
                color = HudPillScrim,
                shape = CircleShape,
                border = BorderStroke(0.8.dp, ElectricLime.copy(alpha = 0.55f)),
                modifier = Modifier
                    .size(40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("open_pose_library_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.GridView,
                        contentDescription = stringResource(R.string.cd_pose_library),
                        tint = CrispOffWhite,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

/**
 * Unified, uncluttered Camera Tools Tray (replaces the 7-button right sidebar + scattered toggles).
 * Appears smoothly only when the user taps the top center pill, keeping the viewfinder 100% open.
 */
@Composable
fun CameraToolsTray(
    visible: Boolean,
    aspectRatio: AspectRatioMode,
    activeZoomRatio: Float,
    timerOption: TimerOption,
    coachingEnabled: Boolean,
    hasActiveShotList: Boolean,
    isSceneMatchActive: Boolean,
    onSelectAspectRatio: (AspectRatioMode) -> Unit,
    onSelectZoom: (Float) -> Unit,
    onSelectTimer: (TimerOption) -> Unit,
    onToggleCoaching: () -> Unit,
    onOpenShotLists: () -> Unit,
    onTriggerSceneMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(170)) + slideInVertically { it / 3 },
        exit = fadeOut(tween(140)) + slideOutVertically { it / 3 },
        modifier = modifier
    ) {
        Surface(
            color = HudSheetScrim,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.8.dp, HudBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .testTag("camera_tools_tray")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Row 1: Aspect Ratio
                TraySegmentedRow(label = "FRAME") {
                    AspectRatioMode.entries.forEach { mode ->
                        TrayOptionChip(
                            label = mode.label,
                            active = aspectRatio == mode,
                            onClick = { onSelectAspectRatio(mode) },
                            tag = "tray_ratio_${mode.name}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Row 2: Lens Zoom (0.5x / 1x / 2x)
                val zoomOptions = listOf("0.5x" to 0.6f, "1x" to 1.0f, "2x" to 2.0f)
                TraySegmentedRow(label = "LENS") {
                    zoomOptions.forEach { (label, ratio) ->
                        val active = when (label) {
                            "0.5x" -> activeZoomRatio < 0.85f
                            "2x" -> activeZoomRatio >= 1.75f
                            else -> activeZoomRatio in 0.85f..1.74f
                        }
                        TrayOptionChip(
                            label = label,
                            active = active,
                            onClick = { onSelectZoom(ratio) },
                            tag = "tray_zoom_$label",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Row 3: Timer (Off / 3s / 5s / 10s)
                TraySegmentedRow(label = "TIMER") {
                    TimerOption.entries.forEach { opt ->
                        TrayOptionChip(
                            label = opt.label,
                            active = timerOption == opt,
                            onClick = { onSelectTimer(opt) },
                            tag = "tray_timer_${opt.name}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Row 4: Quick Actions (Tips, Shot Lists, Match Scene)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrayActionButton(
                        icon = Icons.Outlined.RecordVoiceOver,
                        label = "Tips",
                        active = coachingEnabled,
                        onClick = onToggleCoaching,
                        tag = "tray_tips_toggle",
                        modifier = Modifier.weight(1f)
                    )
                    TrayActionButton(
                        icon = Icons.Outlined.PlaylistPlay,
                        label = "Packs",
                        active = hasActiveShotList,
                        onClick = onOpenShotLists,
                        tag = "tray_shot_lists",
                        modifier = Modifier.weight(1f)
                    )
                    TrayActionButton(
                        icon = Icons.Outlined.Radar,
                        label = "Match",
                        active = isSceneMatchActive,
                        onClick = onTriggerSceneMatch,
                        tag = "tray_scene_match",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TraySegmentedRow(
    label: String,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = WarmGrayMuted,
            modifier = Modifier.width(46.dp)
        )
        content()
    }
}

@Composable
private fun TrayOptionChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (active) CrispOffWhite else ObsidianElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.7.dp, if (active) CrispOffWhite else ObsidianHairline),
        modifier = modifier
            .height(34.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) ObsidianBlack else WarmGrayPrimary
            )
        }
    }
}

@Composable
private fun TrayActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (active) ElectricLime.copy(alpha = 0.16f) else ObsidianElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.8.dp, if (active) ElectricLime else ObsidianHairline),
        modifier = modifier
            .height(42.dp)
            .testTag(tag)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) ElectricLime else CrispOffWhite,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) ElectricLime else CrispOffWhite,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact Shot-List Progress Pill + Optional Collapsible Pose Tips Card.
 * Tips stay OFF by default so the viewfinder stays crystal clear until the user wants coaching.
 */
@Composable
fun DualCoachingHudPill(
    pose: PoseItem?,
    coachingEnabled: Boolean,
    activeShotList: ShotListPack?,
    activeShotListIndex: Int,
    hudAlpha: Float,
    onDismissCoaching: () -> Unit,
    onExitShotList: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .widthIn(max = 350.dp)
            .alpha(hudAlpha)
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Active Mini-Session Shot List compact pill
        if (activeShotList != null) {
            Surface(
                color = HudPillScrim,
                shape = CircleShape,
                border = BorderStroke(0.8.dp, ElectricLime.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlaylistPlay,
                        contentDescription = null,
                        tint = ElectricLime,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${activeShotListIndex + 1}/${activeShotList.poseIds.size}  •  ${activeShotList.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrispOffWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = WarmGrayPrimary,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onExitShotList)
                            .padding(2.dp)
                    )
                }
            }
        }

        // Optional Dual Coaching Card (only shown when explicitly toggled on)
        if (coachingEnabled && pose != null) {
            Surface(
                color = HudPillScrim,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.8.dp, HudBorderSubtle)
            ) {
                AnimatedContent(
                    targetState = pose.id,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                    label = "dual_coaching_crossfade"
                ) { _ ->
                    Box(modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 9.dp, bottom = 9.dp)) {
                        Column(
                            modifier = Modifier.padding(end = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            CoachingCueLine(
                                badge = stringResource(R.string.label_subject),
                                badgeColor = ElectricLime,
                                cue = pose.subjectCue
                            )
                            CoachingCueLine(
                                badge = stringResource(R.string.label_photographer),
                                badgeColor = SignalAmber,
                                cue = pose.photographerCue
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = WarmGrayMuted,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismissCoaching)
                                .padding(2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachingCueLine(
    badge: String,
    badgeColor: Color,
    cue: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = badgeColor,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            text = cue,
            style = MaterialTheme.typography.bodySmall,
            color = CrispOffWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Compact Translucent Editorial Look Film-Roll Strip with live color swatches,
 * precision 0-100% intensity dial, Grain & Halation toggle, Auto-Match Look, and Dual Save.
 */
@Composable
fun EditorialLookStripPanel(
    visible: Boolean,
    looks: List<EditorialLook>,
    selectedLookId: String,
    intensity: Float,
    autoMatchLook: Boolean,
    grainHalationEnabled: Boolean,
    dualSaveEnabled: Boolean,
    onSelectLook: (String) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onToggleAutoMatch: () -> Unit,
    onToggleGrainHalation: () -> Unit,
    onToggleDualSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically { it / 3 },
        exit = fadeOut(tween(150)) + slideOutVertically { it / 3 },
        modifier = modifier
    ) {
        Surface(
            color = HudSheetScrim,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(0.8.dp, HudBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val activeLook = looks.firstOrNull { it.id == selectedLookId } ?: looks.first()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = activeLook.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = CrispOffWhite
                        )
                        Text(
                            text = activeLook.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGrayMuted
                        )
                    }
                    Text(
                        text = "${(intensity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricLime
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(looks, key = { it.id }) { look ->
                        val selected = look.id == selectedLookId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectLook(look.id) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("look_swatch_${look.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(look.swatchPrimary, look.swatchSecondary)
                                        )
                                    )
                                    .border(
                                        width = if (selected) 2.dp else 0.8.dp,
                                        color = if (selected) ElectricLime else HudBorderSubtle,
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = look.shortCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianBlack,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CrispOffWhite.copy(alpha = 0.78f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = look.name.split(" ").first(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) ElectricLime else WarmGrayPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Slider(
                    value = intensity,
                    onValueChange = onIntensityChange,
                    valueRange = 0f..1f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricLime,
                        activeTrackColor = ElectricLime,
                        inactiveTrackColor = ObsidianHairline
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LookToggleChip(
                        label = "Grain+",
                        active = grainHalationEnabled,
                        onClick = onToggleGrainHalation,
                        modifier = Modifier.weight(1f)
                    )
                    LookToggleChip(
                        label = "Auto Look",
                        active = autoMatchLook,
                        onClick = onToggleAutoMatch,
                        modifier = Modifier.weight(1f)
                    )
                    LookToggleChip(
                        label = "Dual Save",
                        active = dualSaveEnabled,
                        onClick = onToggleDualSave,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LookToggleChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (active) ElectricLime.copy(alpha = 0.16f) else ObsidianElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, if (active) ElectricLime else ObsidianHairline),
        modifier = modifier.height(38.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (active) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = ElectricLime,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) ElectricLime else WarmGrayPrimary,
                maxLines = 1
            )
        }
    }
}

/**
 * Minimal, clean Inline Pose Bar right above the Sample Photo Strip:
 * - Centered Active Pose pill + Outline/Photo mode chip + Horizontal Flip chip
 * - Airy single-line Opacity slider ("Opacity  ━━━━●━━  70%")
 */
@Composable
fun InlinePoseOpacityBar(
    visible: Boolean,
    activePose: PoseItem?,
    transform: GuideTransform,
    guideMode: GuideMode,
    hudAlpha: Float,
    onOpacityChange: (Float) -> Unit,
    onToggleGuideMode: () -> Unit,
    onToggleMirror: () -> Unit,
    onOpenPoseLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && activePose != null,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(140)),
        modifier = modifier
    ) {
        if (activePose != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(hudAlpha)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onOpenPoseLibrary,
                        color = HudPillScrim,
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, HudBorderSubtle),
                        modifier = Modifier.testTag("inline_pose_picker_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = activePose.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispOffWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 170.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = WarmGrayPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Outline vs Photo Ghost Toggle
                    Surface(
                        onClick = onToggleGuideMode,
                        color = if (guideMode == GuideMode.GHOST) ElectricLime.copy(alpha = 0.18f) else HudPillScrim,
                        shape = CircleShape,
                        border = BorderStroke(
                            0.8.dp,
                            if (guideMode == GuideMode.GHOST) ElectricLime else HudBorderSubtle
                        ),
                        modifier = Modifier.testTag("inline_guide_mode_chip")
                    ) {
                        Text(
                            text = if (guideMode == GuideMode.GHOST) "Photo" else "Outline",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (guideMode == GuideMode.GHOST) ElectricLime else CrispOffWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // 1-Tap Horizontal Pose Flip
                    Surface(
                        onClick = onToggleMirror,
                        color = if (transform.isMirrored) ElectricLime.copy(alpha = 0.18f) else HudPillScrim,
                        shape = CircleShape,
                        border = BorderStroke(
                            0.8.dp,
                            if (transform.isMirrored) ElectricLime else HudBorderSubtle
                        ),
                        modifier = Modifier.testTag("inline_flip_pose_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flip,
                            contentDescription = stringResource(R.string.cd_flip_pose),
                            tint = if (transform.isMirrored) ElectricLime else CrispOffWhite,
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                                .size(15.dp)
                        )
                    }
                }

                // Slim Direct Opacity Slider Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Opacity",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmGrayPrimary
                    )
                    Slider(
                        value = transform.opacity,
                        onValueChange = onOpacityChange,
                        valueRange = 0.10f..0.80f,
                        modifier = Modifier
                            .weight(1f)
                            .height(26.dp)
                            .testTag("inline_opacity_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = CrispOffWhite,
                            activeTrackColor = CrispOffWhite,
                            inactiveTrackColor = ObsidianHairline
                        )
                    )
                    Text(
                        text = "${(transform.opacity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispOffWhite,
                        modifier = Modifier.width(34.dp)
                    )
                }
            }
        }
    }
}

/**
 * Clean Sample-Photo Pose Scrubber right above the primary Shutter row.
 * Includes a compact Clean (Off) tile, an optional Scene-Match tile, and unique exact-pose photos.
 */
@Composable
fun FilmstripPoseScrubber(
    poses: List<PoseItem>,
    selectedPoseId: String?,
    guideMode: GuideMode,
    isSceneMatchActive: Boolean,
    detectedScene: SceneEnvironment,
    hudAlpha: Float,
    onSelectPose: (String?) -> Unit,
    onTriggerSceneMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedPoseId, poses) {
        val idx = poses.indexOfFirst { it.id == selectedPoseId }
        if (idx >= 0) {
            listState.animateScrollToItem((idx + 2).coerceAtLeast(0))
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .alpha(hudAlpha),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Clean Mode card (No outline)
        item(key = "clean_mode") {
            val isSelected = selectedPoseId == null
            Surface(
                onClick = { onSelectPose(null) },
                color = if (isSelected) ObsidianElevated else HudPillScrim,
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 0.8.dp,
                    color = if (isSelected) CrispOffWhite else HudBorderSubtle
                ),
                modifier = Modifier
                    .size(width = 52.dp, height = 68.dp)
                    .testTag("scrubber_clean_mode")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VisibilityOff,
                        contentDescription = stringResource(R.string.label_clean_mode),
                        tint = if (isSelected) ElectricLime else WarmGrayMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Off",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isSelected) CrispOffWhite else WarmGrayMuted
                    )
                }
            }
        }

        // Compact Scene Auto-Match card
        item(key = "scene_match") {
            Surface(
                onClick = onTriggerSceneMatch,
                color = if (isSceneMatchActive) ElectricLime.copy(alpha = 0.22f) else HudPillScrim,
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(
                    width = if (isSceneMatchActive) 1.6.dp else 0.8.dp,
                    color = if (isSceneMatchActive) ElectricLime else HudBorderSubtle
                ),
                modifier = Modifier
                    .size(width = 52.dp, height = 68.dp)
                    .testTag("auto_match_scene_chip")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = stringResource(R.string.label_scene_match),
                        tint = if (isSceneMatchActive) ElectricLime else WarmGrayPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (isSceneMatchActive) detectedScene.displayName.split(" ").first() else "Match",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (isSceneMatchActive) ElectricLime else WarmGrayPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        itemsIndexed(poses, key = { _, pose -> pose.id }) { _, pose ->
            val isSelected = pose.id == selectedPoseId
            val cardScale by animateFloatAsState(
                targetValue = if (isSelected) 1.05f else 0.95f,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "pose_card_scale"
            )

            Surface(
                onClick = { onSelectPose(pose.id) },
                color = ObsidianElevated,
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 0.8.dp,
                    color = if (isSelected) CrispOffWhite else HudBorderSubtle
                ),
                modifier = Modifier
                    .size(width = 56.dp, height = 68.dp)
                    .scale(cardScale)
                    .testTag("scrubber_pose_${pose.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val sampleRes = pose.samplePhotoRes
                    if (sampleRes != null) {
                        Image(
                            painter = painterResource(id = sampleRes),
                            contentDescription = pose.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianBlack)
                                .padding(5.dp)
                        ) {
                            PoseThumbnailVector(
                                spec = pose.vectorSpec,
                                tint = if (isSelected) CrispOffWhite else WarmGrayPrimary,
                                guideMode = guideMode,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Pure, Symmetric 3-Element Primary Shutter Row:
 * Left: Gallery Thumbnail | Center: Manual Mechanical Shutter Button | Right: Flip Camera
 */
@Composable
fun PrimaryShutterActionRow(
    lastCapturedUri: android.net.Uri?,
    capturePopNonce: Int,
    countdownRemaining: Int,
    timerTotalSeconds: Int,
    isCapturing: Boolean,
    onOpenGallery: () -> Unit,
    onShutterClick: () -> Unit,
    onFlipCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbPopScale = remember { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(capturePopNonce) {
        if (capturePopNonce > 0) {
            thumbPopScale.animateTo(1.18f, spring(stiffness = Spring.StiffnessHigh))
            thumbPopScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Gallery Thumbnail
        Surface(
            onClick = onOpenGallery,
            color = ObsidianElevated,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, HudBorderSubtle),
            modifier = Modifier
                .size(50.dp)
                .scale(thumbPopScale.value)
                .testTag("gallery_thumbnail_button")
        ) {
            if (lastCapturedUri != null) {
                AsyncImage(
                    model = lastCapturedUri,
                    contentDescription = stringResource(R.string.cd_gallery_thumb),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Collections,
                        contentDescription = stringResource(R.string.cd_gallery_thumb),
                        tint = WarmGrayMuted,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Center: Pure Manual Mechanical Shutter Button
        MechanicalShutterButton(
            countdownRemaining = countdownRemaining,
            timerTotalSeconds = timerTotalSeconds,
            isCapturing = isCapturing,
            onClick = onShutterClick
        )

        // Right: Flip Camera (symmetrical with Gallery on the left)
        Surface(
            onClick = onFlipCamera,
            color = HudPillScrim,
            shape = CircleShape,
            border = BorderStroke(0.8.dp, HudBorderSubtle),
            modifier = Modifier
                .size(50.dp)
                .testTag("flip_camera_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Cameraswitch,
                    contentDescription = stringResource(R.string.cd_camera_flip),
                    tint = CrispOffWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun MechanicalShutterButton(
    countdownRemaining: Int,
    timerTotalSeconds: Int,
    isCapturing: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val innerScale by animateFloatAsState(
        targetValue = if (pressed || isCapturing) 0.86f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh),
        label = "shutter_recoil"
    )

    val countdownProgress by animateFloatAsState(
        targetValue = if (countdownRemaining > 0 && timerTotalSeconds > 0) {
            countdownRemaining.toFloat() / timerTotalSeconds.toFloat()
        } else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "shutter_timer_progress"
    )

    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("shutter_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 3.dp.toPx()
            val inset = strokePx * 0.5f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(
                color = CrispOffWhite.copy(alpha = 0.85f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx)
            )
            if (countdownProgress > 0.02f) {
                drawArc(
                    color = SignalAmber,
                    startAngle = -90f,
                    sweepAngle = 360f * countdownProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx + 1.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(60.dp)
                .scale(innerScale)
                .clip(CircleShape)
                .background(CrispOffWhite),
            contentAlignment = Alignment.Center
        ) {
            if (countdownRemaining > 0) {
                Text(
                    text = countdownRemaining.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ObsidianBlack
                )
            }
        }
    }
}
