package com.example.ui.screens

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed as lazyRowItemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.DockItemEntity
import com.example.data.DockItemType
import com.example.data.DockStyleConfig
import com.example.data.GlowConfig
import com.example.data.HomeWidgetEntity
import com.example.data.PressToPlayConfig
import com.example.data.TileType
import com.example.ui.DisplayTile
import com.example.ui.HomeWidgetAction
import com.example.ui.LauncherUiState
import com.example.ui.components.ArcadeSquircleTile
import com.example.ui.components.ShowroomBackdrop
import com.example.ui.components.SmallAppIcon
import com.example.ui.components.SquircleShape
import com.example.ui.components.StatusOverlay
import com.example.ui.components.WatermarkOverlay
import com.example.ui.components.rememberArcadeImageLoader
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeCyanBright
import com.example.ui.theme.ArcadeDanger
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost?,
    onTileClick: (Int, DisplayTile) -> Unit,
    onTileLongPress: (DisplayTile) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    resolveShortcutIcon: (String?) -> Drawable?,
    onColumnsChanged: (Int) -> Unit,
    onRearrangeTileTapped: (Int) -> Unit,
    onMoveSelectedSlot: (Int) -> Unit,
    onSwapTiles: (Int, Int) -> Unit,
    onExitRearrangeMode: () -> Unit,
    onOpenManageApps: () -> Unit,
    onSaveWidgetPosition: (Long, Float, Float) -> Unit,
    onRemoveWidget: (Long) -> Unit,
    resolveDockIcon: (DockItemEntity) -> Drawable?,
    onDockItemClick: (DockItemEntity) -> Unit,
    onDockItemLongPress: (DockItemEntity) -> Unit,
    onOpenDockSettings: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val imageLoader = rememberArcadeImageLoader()

    // Gentle floating wobble animation only while in Rearrange Mode
    val jiggleTransition = rememberInfiniteTransition(label = "rearrange_jiggle")
    val jiggleAngle by jiggleTransition.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "jiggle_angle",
    )

    ShowroomBackdrop(
        showShelfHint = uiState.arcadeModeEnabled && !uiState.switchModeEnabled,
        backgroundConfig = uiState.effectiveBackgroundConfig,
        imageLoader = imageLoader,
        modifier = Modifier.focusable(),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            val screenWidth = maxWidth
            val screenHeight = maxHeight
            val isPortrait = screenWidth < screenHeight
            val totalCount = uiState.displayTiles.size
            val configuredCols = uiState.gridColumns.coerceIn(1, 6)
            val responsiveCols = if (isPortrait) configuredCols.coerceAtMost(3) else configuredCols
            val iconScale = uiState.iconScale.coerceIn(0.6f, 1.45f)

            val arcadeRows: List<List<DisplayTile>> = remember(uiState.displayTiles, uiState.arcadeModeEnabled, responsiveCols) {
                if (!uiState.arcadeModeEnabled) emptyList()
                else uiState.displayTiles.chunked(responsiveCols)
            }
            val effectiveColumns = if (uiState.arcadeModeEnabled) {
                arcadeRows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: responsiveCols
            } else {
                responsiveCols
            }

            LaunchedEffect(effectiveColumns) {
                onColumnsChanged(effectiveColumns)
            }

            if (totalCount == 0) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val squircle = remember { SquircleShape(4.6f) }
                    Surface(
                        shape = squircle,
                        color = ShowroomSurface,
                        border = BorderStroke(1.8.dp, Color(uiState.glowConfig.colorArgb).copy(alpha = 0.7f)),
                        modifier = Modifier
                            .size((132f * iconScale).dp.coerceIn(80.dp, 180.dp))
                            .clickable(onClick = onOpenManageApps)
                            .testTag("empty_showcase_add_tile"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.empty_showcase_action),
                                tint = Color(uiState.glowConfig.colorArgb),
                                modifier = Modifier.size(48.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = stringResource(R.string.empty_showcase_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = ShowroomWhite,
                    )
                    if (uiState.pressToPlayConfig.enabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = uiState.pressToPlayConfig.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(uiState.pressToPlayConfig.colorArgb).copy(alpha = 0.85f),
                        )
                    }
                }
            } else if (uiState.switchModeEnabled) {
                SwitchModeCarouselLayout(
                    tiles = uiState.displayTiles,
                    screenWidth = screenWidth,
                    screenHeight = screenHeight,
                    iconScale = iconScale,
                    glowConfig = uiState.glowConfig,
                    showLabels = uiState.showLabels,
                    dockReserve = if (uiState.dockEnabled) 82.dp else 0.dp,
                    controllerActive = uiState.controllerActive && !uiState.dockFocused && !uiState.widgetsFocused,
                    focusedIndex = uiState.focusedTileIndex,
                    rearrangeMode = uiState.rearrangeMode,
                    rearrangeSelectedIndex = uiState.rearrangeSelectedIndex,
                    jiggleAngle = jiggleAngle,
                    imageLoader = imageLoader,
                    onTileClick = { index, tile ->
                        if (uiState.rearrangeMode) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRearrangeTileTapped(index)
                        } else {
                            onTileClick(index, tile)
                        }
                    },
                    onTileLongPress = { tile ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTileLongPress(tile)
                    },
                    onSwapTiles = onSwapTiles,
                    onExitRearrangeMode = onExitRearrangeMode,
                )
            } else if (uiState.arcadeModeEnabled) {
                // Symmetrical fixed-position Arcade Grid (adapts smoothly to portrait & landscape)
                val dockReserve = if (uiState.dockEnabled) (if (isPortrait) 80.dp else 82.dp) else 0.dp
                val hasTopWidgets = uiState.visibleWidgetActions.isNotEmpty()
                val topReserve = if (isPortrait && hasTopWidgets) 68.dp else 24.dp
                val bottomReserve = (if (uiState.rearrangeMode) 88.dp else 86.dp) + dockReserve
                val shelfReserve = if (isPortrait) 16.dp else 24.dp
                val hPad = if (isPortrait) 18.dp else 36.dp
                val availableWidth = (screenWidth - hPad * 2 - 12.dp).coerceAtLeast(120.dp)
                val availableHeight = (screenHeight - topReserve - bottomReserve - shelfReserve).coerceAtLeast(120.dp)

                val visibleRowCount = arcadeRows.size.coerceIn(1, if (isPortrait) 4 else 2)
                val maxCols = responsiveCols.coerceAtLeast(1)
                val hGap: Dp = if (isPortrait) {
                    when (maxCols) {
                        1 -> 0.dp
                        2 -> 20.dp
                        else -> 14.dp
                    }
                } else {
                    when (maxCols) {
                        1 -> 0.dp
                        2 -> 44.dp
                        3 -> 36.dp
                        else -> 28.dp
                    }
                }
                val vGap: Dp = if (uiState.showLabels) (if (isPortrait) 22.dp else 32.dp) else (if (isPortrait) 18.dp else 26.dp)

                val tileLabelExtra = if (uiState.showLabels) 24.dp else 0.dp
                val maxTileW = (availableWidth - hGap * (maxCols - 1)) / maxCols
                val maxTileH = (availableHeight - vGap * (visibleRowCount - 1) - tileLabelExtra * visibleRowCount) / visibleRowCount
                val baseTileSize = min(maxTileW, maxTileH).coerceIn(58.dp, 190.dp)
                // Global app icon size multiplier from Settings, safely bounded to never clip horizontally
                val tileSize = (baseTileSize * iconScale).coerceIn(48.dp, maxTileW.coerceAtLeast(52.dp))

                val tileBounds = remember { mutableStateMapOf<String, Rect>() }
                var draggingKey by remember(uiState.rearrangeMode) { mutableStateOf<String?>(null) }
                var hoverTargetKey by remember(uiState.rearrangeMode) { mutableStateOf<String?>(null) }
                var dragOffset by remember(uiState.rearrangeMode) { mutableStateOf(Offset.Zero) }
                val latestDisplayTiles by rememberUpdatedState(uiState.displayTiles)
                val latestOnSwapTiles by rememberUpdatedState(onSwapTiles)

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState(), enabled = draggingKey == null)
                            .navigationBarsPadding()
                            .padding(
                                top = topReserve,
                                bottom = bottomReserve + shelfReserve,
                                start = hPad,
                                end = hPad,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        var runningIndex = 0
                        Column(
                            verticalArrangement = Arrangement.spacedBy(vGap),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            arcadeRows.forEach { rowTiles ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(hGap, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    rowTiles.forEach { tile ->
                                        val flatIndex = runningIndex++
                                        val isFocused = uiState.controllerActive && !uiState.dockFocused && !uiState.widgetsFocused && flatIndex == uiState.focusedTileIndex
                                        val isDragging = uiState.rearrangeMode && draggingKey == tile.uniqueKey
                                        val isHoverTarget = uiState.rearrangeMode && hoverTargetKey == tile.uniqueKey && !isDragging
                                        val isSelectedToMove = uiState.rearrangeMode && flatIndex == uiState.rearrangeSelectedIndex && draggingKey == null
                                        val rotationDeg = if (uiState.rearrangeMode && !isDragging) {
                                            if (flatIndex % 2 == 0) jiggleAngle else -jiggleAngle
                                        } else 0f

                                        // Outer box tracks fixed resting slot bounds (untranslated) for exact swap hit-testing
                                        Box(
                                            modifier = Modifier
                                                .width(tileSize)
                                                .zIndex(if (isDragging) 30f else if (isHoverTarget) 10f else 0f)
                                                .onGloballyPositioned { coords ->
                                                    val pos = coords.positionInRoot()
                                                    tileBounds[tile.uniqueKey] = Rect(pos, coords.size.toSize())
                                                }
                                                .then(
                                                    if (uiState.rearrangeMode) {
                                                        Modifier.pointerInput(tile.uniqueKey, uiState.rearrangeMode) {
                                                            detectDragGestures(
                                                                onDragStart = {
                                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    draggingKey = tile.uniqueKey
                                                                    dragOffset = Offset.Zero
                                                                    hoverTargetKey = null
                                                                },
                                                                onDrag = { change, dragAmount ->
                                                                    change.consume()
                                                                    dragOffset += dragAmount
                                                                    val origin = tileBounds[tile.uniqueKey] ?: return@detectDragGestures
                                                                    val center = origin.center + dragOffset
                                                                    hoverTargetKey = findHoveredTileKey(
                                                                        draggedKey = tile.uniqueKey,
                                                                        draggedCenter = center,
                                                                        tileBounds = tileBounds,
                                                                        activeKeys = latestDisplayTiles.map { it.uniqueKey }.toSet(),
                                                                    )
                                                                },
                                                                onDragEnd = {
                                                                    val target = hoverTargetKey
                                                                    if (target != null && target != tile.uniqueKey) {
                                                                        val list = latestDisplayTiles
                                                                        val fromIdx = list.indexOfFirst { it.uniqueKey == tile.uniqueKey }
                                                                        val toIdx = list.indexOfFirst { it.uniqueKey == target }
                                                                        if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                            latestOnSwapTiles(fromIdx, toIdx)
                                                                        }
                                                                    }
                                                                    draggingKey = null
                                                                    hoverTargetKey = null
                                                                    dragOffset = Offset.Zero
                                                                },
                                                                onDragCancel = {
                                                                    draggingKey = null
                                                                    hoverTargetKey = null
                                                                    dragOffset = Offset.Zero
                                                                },
                                                            )
                                                        }
                                                    } else {
                                                        Modifier.combinedClickable(
                                                            onClick = { onTileClick(flatIndex, tile) },
                                                            onLongClick = {
                                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                onTileLongPress(tile)
                                                            },
                                                        )
                                                    },
                                                )
                                                .testTag("launcher_tile_$flatIndex"),
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .graphicsLayer {
                                                        if (isDragging) {
                                                            translationX = dragOffset.x
                                                            translationY = dragOffset.y
                                                            scaleX = 1.12f
                                                            scaleY = 1.12f
                                                            alpha = 0.94f
                                                        } else {
                                                            rotationZ = rotationDeg
                                                            if (isHoverTarget) {
                                                                scaleX = 0.92f
                                                                scaleY = 0.92f
                                                            } else if (isSelectedToMove) {
                                                                scaleX = 1.04f
                                                                scaleY = 1.04f
                                                            }
                                                        }
                                                    },
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(tileSize)
                                                        .then(
                                                            if (uiState.rearrangeMode) {
                                                                Modifier
                                                                    .clip(SquircleShape(4.6f))
                                                                    .border(
                                                                        width = when {
                                                                            isDragging -> 3.dp
                                                                            isHoverTarget -> 3.dp
                                                                            else -> 1.dp
                                                                        },
                                                                        color = when {
                                                                            isDragging -> ArcadeCyanBright
                                                                            isHoverTarget -> ArcadeCyan
                                                                            else -> ShowroomOutline.copy(alpha = 0.65f)
                                                                        },
                                                                        shape = SquircleShape(4.6f),
                                                                    )
                                                            } else Modifier,
                                                        ),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    ArcadeSquircleTile(
                                                        mediaType = tile.mediaType,
                                                        mediaPath = tile.mediaPath,
                                                        appIcon = tile.appIcon,
                                                        contentDescription = stringResource(R.string.cd_app_tile, tile.displayName),
                                                        glowConfig = uiState.glowConfig,
                                                        isFocused = isFocused || isDragging || isHoverTarget,
                                                        videoWaitEnabled = tile.videoWaitEnabled,
                                                        videoWaitSeconds = tile.videoWaitSeconds,
                                                        iconPath = tile.iconPath,
                                                        fallbackIconPath = if (tile.iconPackPackage.isNullOrBlank()) tile.cachedIconPath else null,
                                                        isWebsite = tile.tileType == TileType.WEBSITE,
                                                        isAppDrawer = tile.tileType == TileType.APP_DRAWER,
                                                        folderIcon = if (tile.tileType == TileType.FOLDER) tile.folderIcon else null,
                                                        folderColorArgb = tile.folderColorArgb,
                                                        imageLoader = imageLoader,
                                                        modifier = Modifier.fillMaxSize(),
                                                    )
                                                }
                                                if (uiState.showLabels) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = tile.displayName,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = ShowroomWhite.copy(alpha = 0.92f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth(),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!uiState.rearrangeMode && arcadeRows.size <= 2 && uiState.pressToPlayConfig.enabled) {
                            Spacer(modifier = Modifier.height(if (arcadeRows.size == 1) 36.dp else 28.dp))
                            Text(
                                text = uiState.pressToPlayConfig.text,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = if (screenHeight >= 520.dp) 34.sp else 26.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.5).sp,
                                ),
                                color = Color(uiState.pressToPlayConfig.colorArgb),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("press_to_play_label"),
                            )
                        }
                    }

                    // Keep bottom caption pinned when scrolling many rows, or show minimal drag-to-swap Done pill
                    if (uiState.rearrangeMode) {
                        RearrangeBottomBar(
                            onDone = onExitRearrangeMode,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 16.dp + dockReserve),
                        )
                    } else if (arcadeRows.size > 2 && uiState.pressToPlayConfig.enabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            ShowroomBgBottom.copy(alpha = 0.85f),
                                            ShowroomBgBottom,
                                        ),
                                    ),
                                )
                                .navigationBarsPadding()
                                .padding(top = 18.dp, bottom = 18.dp + dockReserve),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = uiState.pressToPlayConfig.text,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.4).sp,
                                ),
                                color = Color(uiState.pressToPlayConfig.colorArgb).copy(alpha = 0.96f),
                                modifier = Modifier.testTag("press_to_play_label"),
                            )
                        }
                    }
                }
            } else {
                // All Apps scrollable mode — also respects global iconScale, portrait padding, dock reserve, and Rearrange!
                AllAppsScrollLayout(
                    tiles = uiState.displayTiles,
                    columns = effectiveColumns,
                    isPortrait = isPortrait,
                    hasTopWidgets = uiState.visibleWidgetActions.isNotEmpty(),
                    iconScale = iconScale,
                    glowConfig = uiState.glowConfig,
                    showLabels = uiState.showLabels,
                    pressToPlayConfig = uiState.pressToPlayConfig,
                    dockReserve = if (uiState.dockEnabled) 82.dp else 0.dp,
                    controllerActive = uiState.controllerActive && !uiState.dockFocused && !uiState.widgetsFocused,
                    focusedIndex = uiState.focusedTileIndex,
                    rearrangeMode = uiState.rearrangeMode,
                    rearrangeSelectedIndex = uiState.rearrangeSelectedIndex,
                    jiggleAngle = jiggleAngle,
                    imageLoader = imageLoader,
                    onTileClick = { index, tile ->
                        if (uiState.rearrangeMode) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRearrangeTileTapped(index)
                        } else {
                            onTileClick(index, tile)
                        }
                    },
                    onTileLongPress = { tile ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTileLongPress(tile)
                    },
                    onSwapTiles = onSwapTiles,
                    onExitRearrangeMode = onExitRearrangeMode,
                )
            }

            // Live Android AppWidgets overlay (added via Settings -> Home Widgets)
            if (appWidgetHost != null && uiState.homeWidgets.isNotEmpty()) {
                HomeWidgetsLayer(
                    widgets = uiState.homeWidgets,
                    appWidgetHost = appWidgetHost,
                    rearrangeMode = uiState.rearrangeMode,
                    screenWidth = screenWidth,
                    screenHeight = screenHeight,
                    onSavePosition = onSaveWidgetPosition,
                    onRemoveWidget = onRemoveWidget,
                )
            }

            // Optional floating Watermark overlay (OFF by default)
            WatermarkOverlay(
                watermark = uiState.watermarkConfig,
                imageLoader = imageLoader,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(10.dp),
            )

            // Optional Status Overlay (OFF by default) + Home Widgets bar at TopEnd
            // Press B on controller to focus & cycle widgets left/right with D-pad/stick
            val visibleWidgets = uiState.visibleWidgetActions
            val showStatusOverlay = uiState.statusOverlayConfig.enabled && !uiState.rearrangeMode
            val showWidgetsBar = visibleWidgets.isNotEmpty() && !uiState.rearrangeMode
            if (showStatusOverlay || showWidgetsBar) {
                val widgetsRow: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(if (isPortrait) 6.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        visibleWidgets.forEachIndexed { idx, action ->
                        val isWidgetFocused = uiState.widgetsFocused && idx == uiState.focusedWidgetIndex
                        val focusBorderColor = if (isWidgetFocused) ArcadeCyan else ShowroomOutline.copy(alpha = 0.8f)
                        val focusBorderWidth = if (isWidgetFocused) 2.5.dp else 1.dp
                        val focusScale = if (isWidgetFocused) 1.12f else 1.0f

                        when (action) {
                            HomeWidgetAction.PLAY_STORE -> {
                                val customPkg = uiState.playStoreWidgetTargetPackage?.takeIf { it.isNotBlank() }
                                val shortcutDrawable = remember(customPkg, uiState.installedApps, uiState.globalIconPack) {
                                    resolveShortcutIcon(customPkg)
                                }
                                val shortcutCachedPath = remember(customPkg, uiState.installedApps, uiState.cachedIconPaths) {
                                    customPkg?.let { pkg ->
                                        uiState.installedApps.firstOrNull { it.packageName == pkg }?.cachedIconPath
                                            ?: uiState.cachedIconPaths[pkg]
                                    }
                                }
                                val shortcutLabel = if (customPkg != null) {
                                    uiState.playStoreWidgetTargetLabel?.takeIf { it.isNotBlank() } ?: "Open shortcut app"
                                } else {
                                    "Open Play Store"
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = ShowroomSurface.copy(alpha = 0.78f),
                                    border = BorderStroke(focusBorderWidth, focusBorderColor),
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = focusScale
                                            scaleY = focusScale
                                        }
                                        .testTag("home_play_store_widget_button"),
                                ) {
                                    IconButton(onClick = onOpenPlayStore) {
                                        if (customPkg != null && (shortcutDrawable != null || !shortcutCachedPath.isNullOrBlank())) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                SmallAppIcon(
                                                    drawable = shortcutDrawable,
                                                    cachedIconPath = shortcutCachedPath,
                                                    contentDescription = shortcutLabel,
                                                    size = 28.dp,
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (customPkg == null) Icons.Rounded.Shop else Icons.Rounded.Apps,
                                                contentDescription = shortcutLabel,
                                                tint = ShowroomWhite,
                                            )
                                        }
                                    }
                                }
                            }
                            HomeWidgetAction.APP_SETTINGS -> {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF1F6E43).copy(alpha = 0.9f),
                                    border = BorderStroke(
                                        width = if (isWidgetFocused) 2.5.dp else 1.2.dp,
                                        color = if (isWidgetFocused) ArcadeCyan else Color(0xFF4ADE80),
                                    ),
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = focusScale
                                            scaleY = focusScale
                                        }
                                        .testTag("home_app_settings_widget_button"),
                                ) {
                                    IconButton(onClick = onOpenAppSettings) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = "Open App Settings",
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                            HomeWidgetAction.ANDROID_SETTINGS -> {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF4B5563).copy(alpha = 0.9f),
                                    border = BorderStroke(
                                        width = if (isWidgetFocused) 2.5.dp else 1.2.dp,
                                        color = if (isWidgetFocused) ArcadeCyan else Color(0xFF9CA3AF),
                                    ),
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = focusScale
                                            scaleY = focusScale
                                        }
                                        .testTag("home_android_settings_widget_button"),
                                ) {
                                    IconButton(onClick = onOpenAndroidSettings) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = "Open Android Settings",
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                            HomeWidgetAction.SEARCH -> {
                                Surface(
                                    shape = CircleShape,
                                    color = ShowroomSurface.copy(alpha = 0.78f),
                                    border = BorderStroke(focusBorderWidth, focusBorderColor),
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = focusScale
                                            scaleY = focusScale
                                        }
                                        .testTag("home_search_widget_button"),
                                ) {
                                    IconButton(onClick = onOpenSearch) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search apps",
                                            tint = ShowroomWhite,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }
                if (isPortrait && showStatusOverlay && showWidgetsBar) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 10.dp, end = 12.dp, start = 12.dp)
                            .zIndex(9f),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusOverlay(config = uiState.statusOverlayConfig)
                        widgetsRow()
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 12.dp, end = if (isPortrait) 12.dp else 16.dp, start = 12.dp)
                            .zIndex(9f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (showStatusOverlay) {
                            StatusOverlay(config = uiState.statusOverlayConfig)
                        }
                        if (showWidgetsBar) {
                            widgetsRow()
                        }
                    }
                }
            }
            // Always-on-screen Dock Bar (OFF by default; press X on controller to focus)
            if (uiState.dockEnabled) {
                val visibleDockItems = remember(uiState.dockItems, uiState.dockLimit) {
                    uiState.dockItems.take(uiState.dockLimit)
                }
                LauncherDockBar(
                    items = visibleDockItems,
                    dockFocused = uiState.dockFocused,
                    focusedDockIndex = uiState.focusedDockIndex,
                    dockStyle = uiState.dockStyleConfig,
                    glowColor = Color(uiState.glowConfig.colorArgb),
                    globalIconPack = uiState.globalIconPack,
                    installedApps = uiState.installedApps,
                    cachedIconPaths = uiState.cachedIconPaths,
                    isPortrait = isPortrait,
                    resolveIcon = resolveDockIcon,
                    onItemClick = onDockItemClick,
                    onItemLongPress = { item ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDockItemLongPress(item)
                    },
                    onOpenDockSettings = onOpenDockSettings,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp, start = if (isPortrait) 12.dp else 20.dp, end = if (isPortrait) 12.dp else 20.dp)
                        .zIndex(8f),
                )
            }
        }
    }
}

private fun findHoveredTileKey(
    draggedKey: String,
    draggedCenter: Offset,
    tileBounds: Map<String, Rect>,
    activeKeys: Set<String>,
): String? {
    var bestKey: String? = null
    var bestDistSq = Float.MAX_VALUE
    tileBounds.forEach { (key, rect) ->
        if (key != draggedKey && key in activeKeys && rect.inflate(18f).contains(draggedCenter)) {
            val dx = rect.center.x - draggedCenter.x
            val dy = rect.center.y - draggedCenter.y
            val distSq = dx * dx + dy * dy
            if (distSq < bestDistSq) {
                bestDistSq = distSq
                bestKey = key
            }
        }
    }
    return bestKey
}

@Composable
private fun RearrangeBottomBar(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = ShowroomSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, ShowroomOutline),
        modifier = modifier.testTag("rearrange_bottom_bar"),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Drag onto another app to swap",
                style = MaterialTheme.typography.labelLarge,
                color = ShowroomWhite.copy(alpha = 0.9f),
            )
            Button(
                onClick = onDone,
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ArcadeCyan,
                    contentColor = ShowroomBgBottom,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("rearrange_done_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_done),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwitchModeCarouselLayout(
    tiles: List<DisplayTile>,
    screenWidth: Dp,
    screenHeight: Dp,
    iconScale: Float,
    glowConfig: GlowConfig,
    showLabels: Boolean,
    dockReserve: Dp,
    controllerActive: Boolean,
    focusedIndex: Int,
    rearrangeMode: Boolean,
    rearrangeSelectedIndex: Int?,
    jiggleAngle: Float,
    imageLoader: coil.ImageLoader,
    onTileClick: (Int, DisplayTile) -> Unit,
    onTileLongPress: (DisplayTile) -> Unit,
    onSwapTiles: (Int, Int) -> Unit,
    onExitRearrangeMode: () -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(focusedIndex, controllerActive) {
        if (controllerActive && focusedIndex in tiles.indices) {
            listState.animateScrollToItem(focusedIndex)
        }
    }

    val isPortrait = screenWidth < screenHeight
    val safeIndex = focusedIndex.coerceIn(0, (tiles.size - 1).coerceAtLeast(0))
    val activeTile = tiles.getOrNull(safeIndex)
    val baseSize = if (isPortrait) {
        min(screenWidth * 0.56f, screenHeight * 0.34f).coerceIn(112.dp, 200.dp)
    } else {
        (screenHeight * 0.42f).coerceIn(112.dp, 186.dp)
    }
    val tileSize = (baseSize * iconScale).coerceIn(88.dp, 230.dp)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(top = 32.dp, bottom = 18.dp + dockReserve),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Focused title above the Switch carousel strip only appears when Labels are turned on
            if (activeTile != null && showLabels) {
                Text(
                    text = activeTile.displayName,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp,
                    ),
                    color = ShowroomWhite.copy(alpha = 0.96f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = 32.dp)
                        .testTag("switch_mode_active_title"),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            val haptics = LocalHapticFeedback.current
            val tileBounds = remember { mutableStateMapOf<String, Rect>() }
            var draggingKey by remember(rearrangeMode) { mutableStateOf<String?>(null) }
            var hoverTargetKey by remember(rearrangeMode) { mutableStateOf<String?>(null) }
            var dragOffset by remember(rearrangeMode) { mutableStateOf(Offset.Zero) }
            val latestTiles by rememberUpdatedState(tiles)
            val latestOnSwapTiles by rememberUpdatedState(onSwapTiles)

            LazyRow(
                state = listState,
                userScrollEnabled = draggingKey == null,
                contentPadding = PaddingValues(horizontal = 42.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("switch_mode_carousel"),
            ) {
                lazyRowItemsIndexed(
                    items = tiles,
                    key = { _, tile -> tile.uniqueKey },
                ) { index, tile ->
                    val isFocused = controllerActive && index == focusedIndex
                    val isDragging = rearrangeMode && draggingKey == tile.uniqueKey
                    val isHoverTarget = rearrangeMode && hoverTargetKey == tile.uniqueKey && !isDragging
                    val isSelectedToMove = rearrangeMode && index == rearrangeSelectedIndex && draggingKey == null
                    val rotationDeg = if (rearrangeMode && !isDragging) {
                        if (index % 2 == 0) jiggleAngle else -jiggleAngle
                    } else 0f

                    Box(
                        modifier = Modifier
                            .width(tileSize)
                            .zIndex(if (isDragging) 30f else if (isHoverTarget) 10f else 0f)
                            .onGloballyPositioned { coords ->
                                tileBounds[tile.uniqueKey] = Rect(coords.positionInRoot(), coords.size.toSize())
                            }
                            .then(
                                if (rearrangeMode) {
                                    Modifier.pointerInput(tile.uniqueKey, rearrangeMode) {
                                        detectDragGestures(
                                            onDragStart = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                draggingKey = tile.uniqueKey
                                                dragOffset = Offset.Zero
                                                hoverTargetKey = null
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffset += dragAmount
                                                val origin = tileBounds[tile.uniqueKey] ?: return@detectDragGestures
                                                val center = origin.center + dragOffset
                                                hoverTargetKey = findHoveredTileKey(
                                                    draggedKey = tile.uniqueKey,
                                                    draggedCenter = center,
                                                    tileBounds = tileBounds,
                                                    activeKeys = latestTiles.map { it.uniqueKey }.toSet(),
                                                )
                                            },
                                            onDragEnd = {
                                                val target = hoverTargetKey
                                                if (target != null && target != tile.uniqueKey) {
                                                    val list = latestTiles
                                                    val fromIdx = list.indexOfFirst { it.uniqueKey == tile.uniqueKey }
                                                    val toIdx = list.indexOfFirst { it.uniqueKey == target }
                                                    if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        latestOnSwapTiles(fromIdx, toIdx)
                                                    }
                                                }
                                                draggingKey = null
                                                hoverTargetKey = null
                                                dragOffset = Offset.Zero
                                            },
                                            onDragCancel = {
                                                draggingKey = null
                                                hoverTargetKey = null
                                                dragOffset = Offset.Zero
                                            },
                                        )
                                    }
                                } else {
                                    Modifier.combinedClickable(
                                        onClick = { onTileClick(index, tile) },
                                        onLongClick = { onTileLongPress(tile) },
                                    )
                                },
                            )
                            .testTag("switch_tile_$index"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    if (isDragging) {
                                        translationX = dragOffset.x
                                        translationY = dragOffset.y
                                        scaleX = 1.12f
                                        scaleY = 1.12f
                                        alpha = 0.94f
                                    } else {
                                        rotationZ = rotationDeg
                                        val targetScale = when {
                                            isHoverTarget -> 0.92f
                                            isSelectedToMove -> 1.04f
                                            isFocused -> 1.06f
                                            else -> 1.0f
                                        }
                                        scaleX = targetScale
                                        scaleY = targetScale
                                    }
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(tileSize)
                                    .then(
                                        if (rearrangeMode) {
                                            Modifier
                                                .clip(SquircleShape(4.6f))
                                                .border(
                                                    width = if (isDragging || isHoverTarget) 3.dp else 1.2.dp,
                                                    color = when {
                                                        isDragging -> ArcadeCyanBright
                                                        isHoverTarget -> ArcadeCyan
                                                        else -> ShowroomOutline.copy(alpha = 0.7f)
                                                    },
                                                    shape = SquircleShape(4.6f),
                                                )
                                        } else if (isFocused) {
                                            Modifier
                                                .clip(SquircleShape(4.6f))
                                                .border(
                                                    width = 2.8.dp,
                                                    color = ArcadeCyanBright,
                                                    shape = SquircleShape(4.6f),
                                                )
                                        } else Modifier,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                ArcadeSquircleTile(
                                    mediaType = tile.mediaType,
                                    mediaPath = tile.mediaPath,
                                    appIcon = tile.appIcon,
                                    contentDescription = stringResource(R.string.cd_app_tile, tile.displayName),
                                    glowConfig = glowConfig,
                                    isFocused = isFocused || isDragging || isHoverTarget,
                                    videoWaitEnabled = tile.videoWaitEnabled,
                                    videoWaitSeconds = tile.videoWaitSeconds,
                                    iconPath = tile.iconPath,
                                    fallbackIconPath = if (tile.iconPackPackage.isNullOrBlank()) tile.cachedIconPath else null,
                                    isWebsite = tile.tileType == TileType.WEBSITE,
                                    isAppDrawer = tile.tileType == TileType.APP_DRAWER,
                                    folderIcon = if (tile.tileType == TileType.FOLDER) tile.folderIcon else null,
                                    folderColorArgb = tile.folderColorArgb,
                                    imageLoader = imageLoader,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            if (showLabels) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = tile.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isFocused) ArcadeCyanBright else ShowroomWhite.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (rearrangeMode) {
            RearrangeBottomBar(
                onDone = onExitRearrangeMode,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp + dockReserve),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AllAppsScrollLayout(
    tiles: List<DisplayTile>,
    columns: Int,
    isPortrait: Boolean,
    hasTopWidgets: Boolean,
    iconScale: Float,
    glowConfig: GlowConfig,
    showLabels: Boolean,
    pressToPlayConfig: PressToPlayConfig,
    dockReserve: Dp,
    controllerActive: Boolean,
    focusedIndex: Int,
    rearrangeMode: Boolean,
    rearrangeSelectedIndex: Int?,
    jiggleAngle: Float,
    imageLoader: coil.ImageLoader,
    onTileClick: (Int, DisplayTile) -> Unit,
    onTileLongPress: (DisplayTile) -> Unit,
    onSwapTiles: (Int, Int) -> Unit,
    onExitRearrangeMode: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val haptics = LocalHapticFeedback.current
    val tileBounds = remember { mutableStateMapOf<String, Rect>() }
    var draggingKey by remember(rearrangeMode) { mutableStateOf<String?>(null) }
    var hoverTargetKey by remember(rearrangeMode) { mutableStateOf<String?>(null) }
    var dragOffset by remember(rearrangeMode) { mutableStateOf(Offset.Zero) }
    val latestTiles by rememberUpdatedState(tiles)
    val latestOnSwapTiles by rememberUpdatedState(onSwapTiles)

    LaunchedEffect(focusedIndex, controllerActive) {
        if (controllerActive && focusedIndex in tiles.indices) {
            gridState.animateScrollToItem(focusedIndex)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalPadding = if (isPortrait) 20.dp else 48.dp
        val gap = if (isPortrait) 16.dp else 28.dp
        val cellWidth = ((maxWidth - horizontalPadding * 2 - gap * (columns - 1)) / columns).coerceAtLeast(56.dp)
        val scaledSize = (cellWidth * iconScale).coerceIn(48.dp, cellWidth)

        LazyVerticalGrid(
            state = gridState,
            userScrollEnabled = draggingKey == null,
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = if (isPortrait && hasTopWidgets) 72.dp else 30.dp,
                bottom = 96.dp + dockReserve,
            ),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(if (isPortrait) 20.dp else 28.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("all_apps_scroll_grid"),
        ) {
            itemsIndexed(
                items = tiles,
                key = { _, tile -> tile.uniqueKey },
            ) { index, tile ->
                val isFocused = controllerActive && index == focusedIndex
                val isDragging = rearrangeMode && draggingKey == tile.uniqueKey
                val isHoverTarget = rearrangeMode && hoverTargetKey == tile.uniqueKey && !isDragging
                val isSelectedToMove = rearrangeMode && index == rearrangeSelectedIndex && draggingKey == null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isDragging) 30f else if (isHoverTarget) 10f else 0f)
                        .onGloballyPositioned { coords ->
                            tileBounds[tile.uniqueKey] = Rect(coords.positionInRoot(), coords.size.toSize())
                        }
                        .then(
                            if (rearrangeMode) {
                                Modifier.pointerInput(tile.uniqueKey, rearrangeMode) {
                                    detectDragGestures(
                                        onDragStart = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            draggingKey = tile.uniqueKey
                                            dragOffset = Offset.Zero
                                            hoverTargetKey = null
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                            val origin = tileBounds[tile.uniqueKey] ?: return@detectDragGestures
                                            val center = origin.center + dragOffset
                                            hoverTargetKey = findHoveredTileKey(
                                                draggedKey = tile.uniqueKey,
                                                draggedCenter = center,
                                                tileBounds = tileBounds,
                                                activeKeys = latestTiles.map { it.uniqueKey }.toSet(),
                                            )
                                        },
                                        onDragEnd = {
                                            val target = hoverTargetKey
                                            if (target != null && target != tile.uniqueKey) {
                                                val list = latestTiles
                                                val fromIdx = list.indexOfFirst { it.uniqueKey == tile.uniqueKey }
                                                val toIdx = list.indexOfFirst { it.uniqueKey == target }
                                                if (fromIdx >= 0 && toIdx >= 0 && fromIdx != toIdx) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    latestOnSwapTiles(fromIdx, toIdx)
                                                }
                                            }
                                            draggingKey = null
                                            hoverTargetKey = null
                                            dragOffset = Offset.Zero
                                        },
                                        onDragCancel = {
                                            draggingKey = null
                                            hoverTargetKey = null
                                            dragOffset = Offset.Zero
                                        },
                                    )
                                }
                            } else {
                                Modifier.combinedClickable(
                                    onClick = { onTileClick(index, tile) },
                                    onLongClick = { onTileLongPress(tile) },
                                )
                            },
                        )
                        .testTag("all_apps_tile_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                if (isDragging) {
                                    translationX = dragOffset.x
                                    translationY = dragOffset.y
                                    scaleX = 1.12f
                                    scaleY = 1.12f
                                    alpha = 0.94f
                                } else {
                                    rotationZ = if (rearrangeMode) {
                                        if (index % 2 == 0) jiggleAngle else -jiggleAngle
                                    } else 0f
                                    if (isHoverTarget) {
                                        scaleX = 0.92f
                                        scaleY = 0.92f
                                    } else if (isSelectedToMove) {
                                        scaleX = 1.04f
                                        scaleY = 1.04f
                                    }
                                }
                            },
                    ) {
                        Box(
                            modifier = Modifier
                                .size(scaledSize)
                                .then(
                                    if (rearrangeMode) {
                                        Modifier
                                            .clip(SquircleShape(4.6f))
                                            .border(
                                                width = if (isDragging || isHoverTarget) 3.dp else 1.dp,
                                                color = when {
                                                    isDragging -> ArcadeCyanBright
                                                    isHoverTarget -> ArcadeCyan
                                                    else -> ShowroomOutline.copy(alpha = 0.7f)
                                                },
                                                shape = SquircleShape(4.6f),
                                            )
                                    } else Modifier,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            ArcadeSquircleTile(
                                mediaType = tile.mediaType,
                                mediaPath = tile.mediaPath,
                                appIcon = tile.appIcon,
                                contentDescription = stringResource(R.string.cd_app_tile, tile.displayName),
                                glowConfig = glowConfig,
                                isFocused = isFocused || isDragging || isHoverTarget,
                                videoWaitEnabled = tile.videoWaitEnabled,
                                videoWaitSeconds = tile.videoWaitSeconds,
                                iconPath = tile.iconPath,
                                fallbackIconPath = if (tile.iconPackPackage.isNullOrBlank()) tile.cachedIconPath else null,
                                isWebsite = tile.tileType == TileType.WEBSITE,
                                isAppDrawer = tile.tileType == TileType.APP_DRAWER,
                                folderIcon = if (tile.tileType == TileType.FOLDER) tile.folderIcon else null,
                                folderColorArgb = tile.folderColorArgb,
                                imageLoader = imageLoader,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        if (showLabels) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tile.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = ShowroomWhite.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        if (rearrangeMode || pressToPlayConfig.enabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ShowroomBgBottom.copy(alpha = 0.85f),
                                ShowroomBgBottom,
                            ),
                        ),
                    )
                    .navigationBarsPadding()
                    .padding(top = 18.dp, bottom = 18.dp + dockReserve),
                contentAlignment = Alignment.Center,
            ) {
                if (rearrangeMode) {
                    RearrangeBottomBar(
                        onDone = onExitRearrangeMode,
                    )
                } else {
                    Text(
                        text = pressToPlayConfig.text,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.4).sp,
                        ),
                        color = Color(pressToPlayConfig.colorArgb).copy(alpha = 0.96f),
                        modifier = Modifier.testTag("press_to_play_label"),
                    )
                }
            }
        }
    }
}

@Composable
fun TileHoldMenuDialog(
    tile: DisplayTile,
    glowConfig: GlowConfig,
    canUninstall: Boolean = false,
    canToggleShowInSearch: Boolean = false,
    onDismiss: () -> Unit,
    onEditInfo: () -> Unit,
    onDuplicate: () -> Unit,
    onRearrange: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleShowInSearch: (() -> Unit)? = null,
    onAppInfo: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    onUninstall: (() -> Unit)? = null,
    onEditFolder: (() -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ShowroomOutline),
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 460.dp)
                .heightIn(max = 420.dp)
                .testTag("tile_context_menu_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    ArcadeSquircleTile(
                        mediaType = tile.mediaType,
                        mediaPath = tile.mediaPath,
                        appIcon = tile.appIcon,
                        contentDescription = tile.displayName,
                        glowConfig = glowConfig.copy(strength = glowConfig.strength.coerceAtMost(0.7f)),
                        isFocused = false,
                        iconPath = tile.iconPath,
                        fallbackIconPath = if (tile.iconPackPackage.isNullOrBlank()) tile.cachedIconPath else null,
                        isWebsite = tile.tileType == TileType.WEBSITE,
                        isAppDrawer = tile.tileType == TileType.APP_DRAWER,
                        folderIcon = if (tile.tileType == TileType.FOLDER) tile.folderIcon else null,
                        folderColorArgb = tile.folderColorArgb,
                        modifier = Modifier.size(46.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (tile.isDuplicate) {
                            Text(
                                text = stringResource(R.string.badge_duplicate),
                                style = MaterialTheme.typography.labelSmall,
                                color = ArcadeCyan,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = ShowroomMuted,
                        )
                    }
                }

                // Scrollable options list so nothing ever clips on landscape screens
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .testTag("tile_context_menu_scroll"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (tile.tileType == TileType.FOLDER && onEditFolder != null) {
                        ContextMenuActionRow(
                            icon = Icons.Rounded.Folder,
                            title = "Edit Folder",
                            subtitle = "Change apps, console icon, color, or name",
                            accentColor = ArcadeCyan,
                            onClick = onEditFolder,
                            testTag = "menu_edit_folder_button",
                        )
                    }
                    ContextMenuActionRow(
                        icon = Icons.Rounded.Edit,
                        title = stringResource(R.string.action_edit_info),
                        subtitle = stringResource(R.string.action_edit_info_desc),
                        accentColor = ArcadeCyan,
                        onClick = onEditInfo,
                        testTag = "menu_edit_info_button",
                    )
                    ContextMenuActionRow(
                        icon = Icons.Rounded.ContentCopy,
                        title = stringResource(R.string.action_duplicate),
                        subtitle = stringResource(R.string.action_duplicate_desc),
                        accentColor = ArcadeCyanBright,
                        onClick = onDuplicate,
                        testTag = "menu_duplicate_button",
                    )
                    ContextMenuActionRow(
                        icon = Icons.Rounded.OpenWith,
                        title = stringResource(R.string.action_rearrange),
                        subtitle = "Swap or move apps into fixed grid positions",
                        accentColor = ArcadeCyan,
                        onClick = onRearrange,
                        testTag = "menu_rearrange_button",
                    )
                    if (canToggleShowInSearch && onToggleShowInSearch != null) {
                        ContextMenuActionRow(
                            icon = Icons.Rounded.Search,
                            title = if (tile.showInSearch) "Remove from App Drawer" else "Add to App Drawer",
                            subtitle = if (tile.showInSearch) {
                                "Hide from Search / App Drawer"
                            } else {
                                "Show inside Search / App Drawer with this exact icon"
                            },
                            accentColor = ArcadeCyanBright,
                            onClick = onToggleShowInSearch,
                            testTag = "menu_toggle_search_drawer_button",
                        )
                    }
                    ContextMenuActionRow(
                        icon = Icons.Rounded.Settings,
                        title = stringResource(R.string.action_settings),
                        subtitle = stringResource(R.string.action_settings_desc),
                        accentColor = ShowroomWhite,
                        onClick = onOpenSettings,
                        testTag = "menu_settings_button",
                    )
                    if (canUninstall && onAppInfo != null) {
                        ContextMenuActionRow(
                            icon = Icons.Rounded.Info,
                            title = "App Info",
                            subtitle = "Open app settings on your phone",
                            accentColor = ArcadeCyanBright,
                            onClick = onAppInfo,
                            testTag = "menu_app_info_button",
                        )
                    }
                    if (onRemove != null) {
                        ContextMenuActionRow(
                            icon = Icons.Rounded.DeleteOutline,
                            title = "Remove",
                            subtitle = "Remove from launcher only",
                            accentColor = Color(0xFFFFC164),
                            onClick = onRemove,
                            testTag = "menu_remove_button",
                        )
                    }
                    if (canUninstall && onUninstall != null) {
                        ContextMenuActionRow(
                            icon = Icons.Rounded.DeleteForever,
                            title = "Uninstall",
                            subtitle = "Delete the whole app from your phone",
                            accentColor = ArcadeDanger,
                            onClick = onUninstall,
                            testTag = "menu_uninstall_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UninstallConfirmDialog(
    tile: DisplayTile,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ArcadeDanger.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .widthIn(max = 420.dp)
                .testTag("uninstall_confirm_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(ArcadeDanger.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteForever,
                            contentDescription = null,
                            tint = ArcadeDanger,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Uninstall ${tile.displayName}?",
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Text(
                    text = "This will delete the whole app and its data from your phone. Use Remove instead if you only want to take it off the launcher.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ShowroomMuted,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ShowroomOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("uninstall_cancel_button"),
                    ) {
                        Text("Cancel", color = ShowroomWhite)
                    }
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcadeDanger,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("uninstall_confirm_button"),
                    ) {
                        Text("Uninstall")
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMenuActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ShowroomSurfaceHigh,
        border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ShowroomWhite,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ShowroomMuted,
                )
            }
        }
    }
}

@Composable
private fun HomeWidgetsLayer(
    widgets: List<HomeWidgetEntity>,
    appWidgetHost: AppWidgetHost,
    rearrangeMode: Boolean,
    screenWidth: Dp,
    screenHeight: Dp,
    onSavePosition: (Long, Float, Float) -> Unit,
    onRemoveWidget: (Long) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }

    Box(modifier = Modifier.fillMaxSize()) {
        widgets.forEach { widget ->
            val widgetW = widget.widthDp.dp.coerceIn(140.dp, (screenWidth - 24.dp).coerceAtLeast(140.dp))
            val widgetH = widget.heightDp.dp.coerceIn(72.dp, (screenHeight - 40.dp).coerceAtLeast(72.dp))
            val maxDragX = with(density) { (screenWidth - widgetW).coerceAtLeast(0.dp).toPx() }.coerceAtLeast(1f)
            val maxDragY = with(density) { (screenHeight - widgetH).coerceAtLeast(0.dp).toPx() }.coerceAtLeast(1f)

            var isDragging by remember(widget.id) { mutableStateOf(false) }
            var liveXPx by remember(widget.id, widget.freeX, maxDragX) {
                mutableFloatStateOf(widget.freeX * maxDragX)
            }
            var liveYPx by remember(widget.id, widget.freeY, maxDragY) {
                mutableFloatStateOf(widget.freeY * maxDragY)
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(liveXPx.roundToInt(), liveYPx.roundToInt()) }
                    .zIndex(if (isDragging) 12f else 5f)
                    .size(widgetW, widgetH)
                    .testTag("home_widget_${widget.id}"),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ShowroomSurface.copy(alpha = 0.72f),
                    border = BorderStroke(
                        width = if (rearrangeMode) 1.8.dp else 1.dp,
                        color = if (rearrangeMode) ArcadeCyan else ShowroomOutline.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    val info = remember(widget.appWidgetId) {
                        runCatching { manager?.getAppWidgetInfo(widget.appWidgetId) }.getOrNull()
                    }
                    if (info != null) {
                        AndroidView(
                            factory = { ctx ->
                                runCatching {
                                    appWidgetHost.createView(ctx.applicationContext, widget.appWidgetId, info).apply {
                                        setAppWidget(widget.appWidgetId, info)
                                    }
                                }.getOrNull() ?: android.widget.FrameLayout(ctx)
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp),
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = widget.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = ShowroomMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (rearrangeMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(widget.id, maxDragX, maxDragY) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        liveXPx = (liveXPx + dragAmount.x).coerceIn(0f, maxDragX)
                                        liveYPx = (liveYPx + dragAmount.y).coerceIn(0f, maxDragY)
                                    },
                                    onDragEnd = {
                                        isDragging = false
                                        onSavePosition(
                                            widget.id,
                                            (liveXPx / maxDragX).coerceIn(0f, 1f),
                                            (liveYPx / maxDragY).coerceIn(0f, 1f),
                                        )
                                    },
                                    onDragCancel = {
                                        isDragging = false
                                        onSavePosition(
                                            widget.id,
                                            (liveXPx / maxDragX).coerceIn(0f, 1f),
                                            (liveYPx / maxDragY).coerceIn(0f, 1f),
                                        )
                                    },
                                )
                            },
                    )
                    Surface(
                        shape = CircleShape,
                        color = ArcadeDanger,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .testTag("home_widget_remove_${widget.id}"),
                    ) {
                        IconButton(onClick = { onRemoveWidget(widget.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove widget",
                                tint = ShowroomWhite,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LauncherDockBar(
    items: List<DockItemEntity>,
    dockFocused: Boolean,
    focusedDockIndex: Int,
    dockStyle: DockStyleConfig,
    glowColor: Color,
    globalIconPack: String?,
    installedApps: List<com.example.data.InstalledApp> = emptyList(),
    cachedIconPaths: Map<String, String> = emptyMap(),
    isPortrait: Boolean,
    resolveIcon: (DockItemEntity) -> Drawable?,
    onItemClick: (DockItemEntity) -> Unit,
    onItemLongPress: (DockItemEntity) -> Unit,
    onOpenDockSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgBase = remember(dockStyle.bgColorArgb) { Color(dockStyle.bgColorArgb) }
    val borderColor = remember(dockStyle.borderColorArgb, dockFocused, glowColor) {
        if (dockFocused) glowColor else Color(dockStyle.borderColorArgb)
    }
    val isLightBg = remember(bgBase) {
        (bgBase.red * 0.299f + bgBase.green * 0.587f + bgBase.blue * 0.114f) > 0.62f
    }
    val fgColor = if (isLightBg) ShowroomBgBottom else ShowroomWhite
    val slotSize = if (isPortrait) 48.dp else 52.dp
    val iconSize = if (isPortrait) 34.dp else 38.dp

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = bgBase.copy(alpha = dockStyle.bgAlpha),
        border = BorderStroke(
            width = if (dockFocused) 2.2.dp else 1.2.dp,
            color = borderColor,
        ),
        modifier = modifier.testTag("launcher_dock_bar"),
    ) {
        if (items.isEmpty()) {
            Row(
                modifier = Modifier
                    .clickable(onClick = onOpenDockSettings)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("dock_empty_add_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add dock items",
                    tint = if (isLightBg) ShowroomBgBottom else glowColor,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = "Add to Dock",
                    style = MaterialTheme.typography.labelLarge,
                    color = fgColor,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = if (isPortrait) 10.dp else 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isPortrait) 8.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isFocused = dockFocused && index == focusedDockIndex
                    val type = DockItemType.fromStorage(item.itemType)
                    val iconDrawable = remember(item.id, item.target, type, globalIconPack) {
                        resolveIcon(item)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isFocused) glowColor.copy(alpha = 0.22f)
                        else fgColor.copy(alpha = if (isLightBg) 0.10f else 0.12f),
                        border = BorderStroke(
                            width = if (isFocused) 2.2.dp else 1.dp,
                            color = if (isFocused) glowColor else fgColor.copy(alpha = 0.22f),
                        ),
                        modifier = Modifier
                            .size(slotSize)
                            .graphicsLayer {
                                if (isFocused) {
                                    scaleX = 1.09f
                                    scaleY = 1.09f
                                }
                            }
                            .combinedClickable(
                                onClick = { onItemClick(item) },
                                onLongClick = { onItemLongPress(item) },
                            )
                            .testTag("dock_item_$index"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (type == DockItemType.WEBSITE) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = item.label,
                                    tint = if (isFocused) glowColor else (if (isLightBg) ShowroomBgBottom else ArcadeCyan),
                                    modifier = Modifier.size(if (isPortrait) 24.dp else 28.dp),
                                )
                            } else {
                                val dockCachedPath = remember(item.target, installedApps, cachedIconPaths) {
                                    installedApps.firstOrNull { it.packageName == item.target }?.cachedIconPath
                                        ?: cachedIconPaths[item.target]
                                }
                                SmallAppIcon(
                                    drawable = iconDrawable,
                                    cachedIconPath = dockCachedPath,
                                    contentDescription = item.label,
                                    size = iconSize,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
