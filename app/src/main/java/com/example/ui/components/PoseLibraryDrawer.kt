package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EditorialLookCatalog
import com.example.model.GuideMode
import com.example.model.PoseCategory
import com.example.model.PoseItem
import com.example.model.ShotListPack
import com.example.ui.theme.CrispOffWhite
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.HudBorderSubtle
import com.example.ui.theme.HudSheetScrim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianHairline
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.WarmGrayMuted
import com.example.ui.theme.WarmGrayPrimary

/**
 * Gesture-driven frosted dark Pose Library Drawer:
 * - Tag-based search (candid, sitting, shy, minimal, stairs, golden hour, etc.)
 * - Quick Vibe chips (Candid, Confident, Relaxed, Minimal) + Favorites + Recently Used strip
 * - Category tabs + 2-column crisp vector grid (memory-safe, zero raster overhead)
 * - "Bring Your Own Reference" Photo Picker pose extractor button
 * - Inline pose preview detail sheet showing Subject Cue, Photographer Cue, Lens & Recommended Look
 */
@Composable
fun PoseLibraryDrawerOverlay(
    visible: Boolean,
    allPoses: List<PoseItem>,
    selectedPoseId: String?,
    favoritePoseIds: Set<String>,
    recentPoseIds: List<String>,
    isExtractingCustomPose: Boolean,
    onSelectPose: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onLaunchReferencePicker: () -> Unit,
    onOpenShotLists: () -> Unit,
    onDismiss: () -> Unit
) {
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf<PoseCategory?>(null) }
    var activeVibe by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var previewPose by remember { mutableStateOf<PoseItem?>(null) }

    val filteredPoses = remember(allPoses, searchQuery, activeCategory, activeVibe, favoritesOnly, favoritePoseIds) {
        val q = searchQuery.trim().lowercase()
        allPoses.filter { pose ->
            val catOk = activeCategory == null || pose.category == activeCategory
            val vibeOk = activeVibe == null || pose.vibe.equals(activeVibe, ignoreCase = true)
            val favOk = !favoritesOnly || pose.id in favoritePoseIds
            val queryOk = q.isEmpty() ||
                pose.title.lowercase().contains(q) ||
                pose.category.label.lowercase().contains(q) ||
                pose.vibe.lowercase().contains(q) ||
                pose.tags.any { it.lowercase().contains(q) } ||
                pose.subjectCue.lowercase().contains(q) ||
                pose.photographerCue.lowercase().contains(q)
            catOk && vibeOk && favOk && queryOk
        }
    }

    val recentPoses = remember(allPoses, recentPoseIds) {
        recentPoseIds.mapNotNull { id -> allPoses.firstOrNull { it.id == id } }.take(8)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 6 },
        exit = fadeOut(tween(170)) + slideOutVertically(tween(200)) { it / 6 }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HudSheetScrim)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_pose_library_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = CrispOffWhite
                        )
                        Text(
                            text = "${filteredPoses.size} curated editorial guides • offline ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGrayMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onOpenShotLists,
                            color = ObsidianElevated,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, HudBorderSubtle),
                            modifier = Modifier.testTag("drawer_shot_lists_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlaylistPlay,
                                    contentDescription = null,
                                    tint = ElectricLime,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Packs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrispOffWhite
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("drawer_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_close),
                                tint = CrispOffWhite
                            )
                        }
                    }
                }

                // Search Bar + Bring Your Own Reference action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.label_search_poses),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmGrayMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = WarmGrayPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = WarmGrayMuted)
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricLime,
                            unfocusedBorderColor = ObsidianHairline,
                            focusedContainerColor = ObsidianElevated,
                            unfocusedContainerColor = ObsidianElevated,
                            focusedTextColor = CrispOffWhite,
                            unfocusedTextColor = CrispOffWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pose_search_input")
                    )

                    // Bring Your Own Reference Extractor Button
                    Surface(
                        onClick = onLaunchReferencePicker,
                        color = ObsidianElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.8.dp, ElectricLime.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("extract_custom_pose_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isExtractingCustomPose) {
                                CircularProgressIndicator(
                                    color = ElectricLime,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = stringResource(R.string.cd_import_pose),
                                    tint = ElectricLime,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Vibe & Bookmark Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item(key = "fav_filter") {
                        FilterPillChip(
                            label = "Saved (${favoritePoseIds.size})",
                            selected = favoritesOnly,
                            onClick = { favoritesOnly = !favoritesOnly }
                        )
                    }
                    items(listOf("Candid", "Confident", "Relaxed", "Minimal"), key = { it }) { vibe ->
                        FilterPillChip(
                            label = vibe,
                            selected = activeVibe == vibe,
                            onClick = { activeVibe = if (activeVibe == vibe) null else vibe }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Category Tabs
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item(key = "lib_cat_all") {
                        FilterPillChip(
                            label = "All",
                            selected = activeCategory == null,
                            accentLime = false,
                            onClick = { activeCategory = null }
                        )
                    }
                    items(PoseCategory.entries, key = { it.name }) { cat ->
                        FilterPillChip(
                            label = cat.shortLabel,
                            selected = activeCategory == cat,
                            accentLime = false,
                            onClick = { activeCategory = cat }
                        )
                    }
                }

                // Recently Used Strip
                if (recentPoses.isNotEmpty() && searchQuery.isBlank() && activeCategory == null && !favoritesOnly) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = WarmGrayMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "RECENTLY USED",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGrayMuted
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(recentPoses, key = { "recent_${it.id}" }) { pose ->
                            Surface(
                                onClick = { onSelectPose(pose.id) },
                                color = ObsidianCard,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (pose.id == selectedPoseId) ElectricLime else ObsidianHairline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val recentRes = pose.samplePhotoRes
                                    if (recentRes != null) {
                                        Image(
                                            painter = painterResource(id = recentRes),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(24.dp, 30.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                        )
                                    } else {
                                        PoseThumbnailVector(
                                            spec = pose.vectorSpec,
                                            tint = CrispOffWhite,
                                            modifier = Modifier.size(22.dp, 28.dp)
                                        )
                                    }
                                    Text(
                                        text = pose.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrispOffWhite,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // 2-Column Pose Cards Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredPoses, key = { it.id }) { pose ->
                        val isFav = pose.id in favoritePoseIds
                        val isSelected = pose.id == selectedPoseId
                        PoseLibraryCard(
                            pose = pose,
                            isFavorite = isFav,
                            isSelected = isSelected,
                            onClick = { previewPose = pose },
                            onUseNow = { onSelectPose(pose.id) },
                            onToggleFavorite = { onToggleFavorite(pose.id) }
                        )
                    }
                }
            }

            // Inline Pose Detail Preview Sheet
            val detail = previewPose
            if (detail != null) {
                PosePreviewDetailOverlay(
                    pose = detail,
                    isFavorite = detail.id in favoritePoseIds,
                    onToggleFavorite = { onToggleFavorite(detail.id) },
                    onUsePose = {
                        previewPose = null
                        onSelectPose(detail.id)
                    },
                    onDismiss = { previewPose = null }
                )
            }
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    accentLime: Boolean = true,
    onClick: () -> Unit
) {
    val activeBg = if (accentLime) ElectricLime else CrispOffWhite
    Surface(
        onClick = onClick,
        color = if (selected) activeBg else ObsidianElevated,
        shape = CircleShape,
        border = BorderStroke(0.8.dp, if (selected) activeBg else ObsidianHairline),
        modifier = Modifier.height(34.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) ObsidianBlack else WarmGrayPrimary
            )
        }
    }
}

@Composable
private fun PoseLibraryCard(
    pose: PoseItem,
    isFavorite: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onUseNow: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = ObsidianCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 0.8.dp,
            color = if (isSelected) ElectricLime else ObsidianHairline
        ),
        modifier = Modifier.testTag("library_card_${pose.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.86f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianBlack)
            ) {
                val sampleRes = pose.samplePhotoRes
                if (sampleRes != null) {
                    Image(
                        painter = painterResource(id = sampleRes),
                        contentDescription = pose.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle top & bottom gradient scrims for crisp UI contrast
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianBlack.copy(alpha = 0.42f),
                                        Color.Transparent,
                                        ObsidianBlack.copy(alpha = 0.52f)
                                    )
                                )
                            )
                    )
                    // Compact bottom-left fashion outline preview inset
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.6.dp, HudBorderSubtle),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .size(width = 36.dp, height = 46.dp)
                    ) {
                        PoseThumbnailVector(
                            spec = pose.vectorSpec,
                            tint = CrispOffWhite,
                            guideMode = GuideMode.WIREFRAME,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                        )
                    }
                } else {
                    PoseThumbnailVector(
                        spec = pose.vectorSpec,
                        tint = CrispOffWhite,
                        guideMode = GuideMode.WIREFRAME,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                }
                Text(
                    text = if (pose.isCustom) "CUSTOM" else "#${pose.number.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (pose.isCustom) ElectricLime else CrispOffWhite,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_favorite_pose),
                    tint = if (isFavorite) ElectricLime else CrispOffWhite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleFavorite)
                        .padding(4.dp)
                )
                // Lens hint pill
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = pose.lensHint.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispOffWhite,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = pose.title,
                style = MaterialTheme.typography.titleSmall,
                color = CrispOffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${pose.vibe} • ${pose.category.shortLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmGrayMuted,
                    maxLines = 1
                )
                Text(
                    text = "USE",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricLime,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onUseNow)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun PosePreviewDetailOverlay(
    pose: PoseItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onUsePose: () -> Unit,
    onDismiss: () -> Unit
) {
    val recommendedLook = EditorialLookCatalog.byId(pose.recommendedLookId)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack.copy(alpha = 0.82f))
            .clickable(onClick = onDismiss)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = ObsidianElevated,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, HudBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pose.category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricLime
                        )
                        Text(
                            text = pose.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = CrispOffWhite
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.cd_favorite_pose),
                            tint = if (isFavorite) ElectricLime else WarmGrayPrimary
                        )
                    }
                }

                // Dual preview box: Sample Reference Photo + Detailed Fashion Wireframe Guide
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBlack)
                    ) {
                        val sampleRes = pose.samplePhotoRes
                        if (sampleRes != null) {
                            Image(
                                painter = painterResource(id = sampleRes),
                                contentDescription = pose.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.78f))
                                        )
                                    )
                            )
                        } else {
                            PoseThumbnailVector(
                                spec = pose.vectorSpec,
                                tint = CrispOffWhite,
                                guideMode = GuideMode.GHOST,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                            )
                        }
                        Text(
                            text = "SAMPLE PHOTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispOffWhite,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBlack)
                            .padding(10.dp)
                    ) {
                        PoseThumbnailVector(
                            spec = pose.vectorSpec,
                            tint = CrispOffWhite,
                            guideMode = GuideMode.WIREFRAME,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = "OUTLINE GUIDE",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGrayMuted,
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                }

                // Subject & Photographer Cues
                Surface(
                    color = ObsidianBlack,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, ObsidianHairline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "FOR THE SUBJECT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricLime
                        )
                        Text(
                            text = pose.subjectCue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrispOffWhite
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.6.dp)
                                .background(ObsidianHairline)
                        )
                        Text(
                            text = "FOR THE PHOTOGRAPHER",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalAmber
                        )
                        Text(
                            text = pose.photographerCue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrispOffWhite
                        )
                    }
                }

                // Metadata strip (Lens Hint + Recommended Look + Burst indicator)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetaTagChip("Lens ${pose.lensHint.label}")
                    MetaTagChip("Look: ${recommendedLook.shortCode}")
                    if (pose.isKineticBurst) {
                        MetaTagChip("Candid Catch")
                    }
                }

                Button(
                    onClick = onUsePose,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricLime,
                        contentColor = ObsidianBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("use_pose_confirm_button")
                ) {
                    Text(
                        text = "LOAD IN VIEWFINDER",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaTagChip(text: String) {
    Surface(
        color = ObsidianCard,
        shape = CircleShape,
        border = BorderStroke(0.7.dp, ObsidianHairline)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = WarmGrayPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

/**
 * Mini-Session Shot Lists Bottom Overlay: lets users launch any 3-5 pose auto-advancing pack
 * or quickly assemble a custom shot pack from their favorite/selected poses.
 */
@Composable
fun ShotListSheetOverlay(
    visible: Boolean,
    shotLists: List<ShotListPack>,
    allPoses: List<PoseItem>,
    activePackId: String?,
    favoritePoseIds: Set<String>,
    onStartPack: (ShotListPack) -> Unit,
    onCreateCustomPack: (String, List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    var builderMode by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("My Quick Set") }
    var pickedIds by remember { mutableStateOf<List<String>>(emptyList()) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically { it / 3 },
        exit = fadeOut(tween(150)) + slideOutVertically { it / 3 }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack.copy(alpha = 0.78f))
                .clickable(onClick = onDismiss)
                .navigationBarsPadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                color = ObsidianElevated,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                border = BorderStroke(0.8.dp, HudBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.label_shot_lists_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrispOffWhite
                            )
                            Text(
                                text = "Auto-advances to the next pose after each capture",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmGrayMuted
                            )
                        }
                        Surface(
                            onClick = {
                                builderMode = !builderMode
                                if (builderMode && pickedIds.isEmpty()) {
                                    pickedIds = favoritePoseIds.take(4).ifEmpty {
                                        listOf("pose_01", "pose_11", "pose_17")
                                    }
                                }
                            },
                            color = ObsidianCard,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, ElectricLime.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = if (builderMode) "Packs" else "+ Custom",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricLime,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (!builderMode) {
                        shotLists.forEach { pack ->
                            val isActive = pack.id == activePackId
                            Surface(
                                onClick = { onStartPack(pack) },
                                color = ObsidianCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (isActive) 1.5.dp else 0.8.dp,
                                    color = if (isActive) ElectricLime else ObsidianHairline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("shot_pack_${pack.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pack.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CrispOffWhite
                                        )
                                        Text(
                                            text = pack.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmGrayMuted
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = if (isActive) "ACTIVE" else "${pack.poseIds.size} SHOTS",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricLime
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Pack Name", style = MaterialTheme.typography.labelSmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricLime,
                                unfocusedBorderColor = ObsidianHairline,
                                focusedTextColor = CrispOffWhite,
                                unfocusedTextColor = CrispOffWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Select 3–5 poses (${pickedIds.size} selected)",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmGrayPrimary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allPoses.take(24), key = { "pick_${it.id}" }) { pose ->
                                val chosen = pose.id in pickedIds
                                Surface(
                                    onClick = {
                                        pickedIds = if (chosen) {
                                            pickedIds - pose.id
                                        } else if (pickedIds.size < 5) {
                                            pickedIds + pose.id
                                        } else pickedIds
                                    },
                                    color = if (chosen) ElectricLime.copy(alpha = 0.16f) else ObsidianCard,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (chosen) ElectricLime else ObsidianHairline),
                                    modifier = Modifier.size(64.dp, 76.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        val pickRes = pose.samplePhotoRes
                                        if (pickRes != null) {
                                            Image(
                                                painter = painterResource(id = pickRes),
                                                contentDescription = pose.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            PoseThumbnailVector(
                                                spec = pose.vectorSpec,
                                                tint = if (chosen) ElectricLime else CrispOffWhite,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Button(
                            onClick = {
                                onCreateCustomPack(customName, pickedIds)
                                builderMode = false
                            },
                            enabled = pickedIds.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricLime,
                                contentColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("START CUSTOM PACK", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
