package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Shortcut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AppShortcutInfo
import com.example.data.FolderColorPresets
import com.example.data.FolderIconKey
import com.example.data.FolderItemEntity
import com.example.data.InstalledApp
import com.example.data.TileEntity
import com.example.data.TileType
import com.example.ui.DisplayTile
import com.example.ui.FolderFocusTarget
import com.example.ui.components.FolderTabShape
import com.example.ui.components.FolderTileGraphic
import com.example.ui.components.SmallAppIcon
import java.io.File
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeDanger
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSubtle
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite

private enum class FolderPickFilter(val label: String) {
    ALL("All"),
    APPS("Apps"),
    EMULATORS("Emulators"),
    SHORTCUTS("Shortcuts"),
}

data class FolderSelectableItem(
    val key: String,
    val itemType: String, // APP | EMULATOR | SHORTCUT | WEBSITE
    val label: String,
    val target: String,
    val subtitle: String? = null,
    val launchIntentUri: String? = null,
    val shortcutId: String? = null,
    val romUri: String? = null,
    val emulatorPackage: String? = null,
    val iconPath: String? = null,
    val cachedIconPath: String? = null,
    val iconDrawable: android.graphics.drawable.Drawable? = null,
) {
    fun toEntity(folderTileId: Long = 0L, sortOrder: Int = 0): FolderItemEntity =
        FolderItemEntity(
            folderTileId = folderTileId,
            itemType = itemType,
            label = label.ifBlank { target },
            target = target,
            sortOrder = sortOrder,
            launchIntentUri = launchIntentUri,
            shortcutId = shortcutId,
            romUri = romUri,
            emulatorPackage = emulatorPackage,
            iconPath = iconPath,
        )
}

private fun buildFolderSelectableItems(
    installedApps: List<InstalledApp>,
    savedTiles: List<TileEntity>,
    appShortcuts: List<AppShortcutInfo>,
    existingItems: List<FolderItemEntity>,
    cachedIconPaths: Map<String, String> = emptyMap(),
): List<FolderSelectableItem> {
    val installedMap = installedApps.associateBy { it.packageName }
    val seen = mutableSetOf<String>()
    val result = mutableListOf<FolderSelectableItem>()

    fun addIfNew(item: FolderSelectableItem) {
        if (seen.add(item.key)) result += item
    }

    // 1. Saved ROM tiles, websites, and custom shortcut tiles on Home
    savedTiles.forEach { tile ->
        val tType = TileType.fromStorage(tile.tileType)
        when (tType) {
            TileType.WEBSITE -> {
                val url = tile.launchIntentUri?.takeIf { it.isNotBlank() } ?: tile.packageName
                val key = FolderItemEntity.buildSelectionKey("WEBSITE", url, launchIntentUri = url)
                addIfNew(
                    FolderSelectableItem(
                        key = key,
                        itemType = "WEBSITE",
                        label = tile.displayName.ifBlank { url },
                        target = url,
                        subtitle = "Website shortcut",
                        launchIntentUri = url,
                        iconPath = tile.iconPath,
                    ),
                )
            }
            TileType.SHORTCUT -> {
                val key = FolderItemEntity.buildSelectionKey(
                    "SHORTCUT",
                    tile.packageName,
                    shortcutId = tile.shortcutId,
                    launchIntentUri = tile.launchIntentUri,
                )
                addIfNew(
                    FolderSelectableItem(
                        key = key,
                        itemType = "SHORTCUT",
                        label = tile.displayName.ifBlank { tile.packageName },
                        target = tile.packageName,
                        subtitle = "Shortcut",
                        launchIntentUri = tile.launchIntentUri,
                        shortcutId = tile.shortcutId,
                        iconPath = tile.iconPath,
                        cachedIconPath = installedMap[tile.packageName]?.cachedIconPath ?: cachedIconPaths[tile.packageName],
                        iconDrawable = installedMap[tile.packageName]?.icon,
                    ),
                )
            }
            TileType.EMULATOR -> {
                if (!tile.romUri.isNullOrBlank() || !tile.launchIntentUri.isNullOrBlank() || !tile.shortcutId.isNullOrBlank()) {
                    val key = FolderItemEntity.buildSelectionKey(
                        "EMULATOR",
                        tile.packageName,
                        shortcutId = tile.shortcutId,
                        romUri = tile.romUri,
                        launchIntentUri = tile.launchIntentUri,
                    )
                    val emuPkg = tile.emulatorPackage ?: tile.packageName
                    addIfNew(
                        FolderSelectableItem(
                            key = key,
                            itemType = "EMULATOR",
                            label = tile.displayName.ifBlank { tile.packageName },
                            target = tile.packageName,
                            subtitle = if (!tile.romUri.isNullOrBlank()) "ROM game" else "Emulator shortcut",
                            launchIntentUri = tile.launchIntentUri,
                            shortcutId = tile.shortcutId,
                            romUri = tile.romUri,
                            emulatorPackage = emuPkg,
                            iconPath = tile.iconPath,
                            cachedIconPath = installedMap[emuPkg]?.cachedIconPath ?: cachedIconPaths[emuPkg],
                            iconDrawable = installedMap[emuPkg]?.icon,
                        ),
                    )
                }
            }
            else -> Unit
        }
    }

    // 2. Installed apps & emulators
    installedApps.forEach { app ->
        val itemType = if (app.isEmulator) "EMULATOR" else "APP"
        val key = FolderItemEntity.buildSelectionKey(itemType, app.packageName)
        addIfNew(
            FolderSelectableItem(
                key = key,
                itemType = itemType,
                label = app.label,
                target = app.packageName,
                subtitle = if (app.isEmulator) "Emulator" else null,
                emulatorPackage = if (app.isEmulator) app.packageName else null,
                cachedIconPath = app.cachedIconPath ?: cachedIconPaths[app.packageName],
                iconDrawable = app.icon,
            ),
        )
    }

    // 3. System / dynamic app shortcuts
    appShortcuts.forEach { sc ->
        val itemType = if (sc.isEmulator) "EMULATOR" else "SHORTCUT"
        val key = FolderItemEntity.buildSelectionKey(
            itemType,
            sc.packageName,
            shortcutId = sc.shortcutId,
        )
        addIfNew(
            FolderSelectableItem(
                key = key,
                itemType = itemType,
                label = sc.label,
                target = sc.packageName,
                subtitle = sc.appLabel.ifBlank { "Shortcut" },
                shortcutId = sc.shortcutId,
                emulatorPackage = if (sc.isEmulator) sc.packageName else null,
                cachedIconPath = sc.cachedIconPath ?: installedMap[sc.packageName]?.cachedIconPath ?: cachedIconPaths[sc.packageName],
                iconDrawable = sc.icon ?: installedMap[sc.packageName]?.icon,
            ),
        )
    }

    // 4. Preserve any existing folder items that aren't in the catalogs above (e.g. legacy entries)
    existingItems.forEach { existing ->
        val key = existing.selectionKey()
        val fallbackPkg = existing.emulatorPackage ?: existing.target
        addIfNew(
            FolderSelectableItem(
                key = key,
                itemType = existing.itemType,
                label = existing.label,
                target = existing.target,
                subtitle = when (existing.itemType) {
                    "WEBSITE" -> "Website shortcut"
                    "SHORTCUT" -> "Shortcut"
                    "EMULATOR" -> if (!existing.romUri.isNullOrBlank()) "ROM game" else "Emulator"
                    else -> null
                },
                launchIntentUri = existing.launchIntentUri,
                shortcutId = existing.shortcutId,
                romUri = existing.romUri,
                emulatorPackage = existing.emulatorPackage,
                iconPath = existing.iconPath,
                cachedIconPath = if (existing.itemType == "WEBSITE") null else (installedMap[fallbackPkg]?.cachedIconPath ?: cachedIconPaths[fallbackPkg]),
                iconDrawable = if (existing.itemType == "WEBSITE") null else installedMap[fallbackPkg]?.icon,
            ),
        )
    }

    return result
}

private enum class FolderEditorTab(val label: String) {
    ITEMS("Add Items"),
    STYLE("Look & Name"),
}

@Composable
fun FolderEditorDialog(
    installedApps: List<InstalledApp>,
    savedTiles: List<TileEntity> = emptyList(),
    appShortcuts: List<AppShortcutInfo> = emptyList(),
    cachedIconPaths: Map<String, String> = emptyMap(),
    existingFolder: DisplayTile? = null,
    initialItems: List<FolderItemEntity> = emptyList(),
    onSave: (name: String, iconKey: FolderIconKey, colorArgb: Long, selectedItems: List<FolderItemEntity>) -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val allSelectable = remember(installedApps, savedTiles, appShortcuts, initialItems, cachedIconPaths) {
        buildFolderSelectableItems(installedApps, savedTiles, appShortcuts, initialItems, cachedIconPaths)
    }
    val initialSelectedKeys = remember(existingFolder?.tileId, initialItems, allSelectable) {
        val byKey = initialItems.map { it.selectionKey() }.toMutableSet()
        // Backward compatibility: older DB rows stored emulators as itemType="APP"
        initialItems.filter { it.itemType == "APP" }.forEach { old ->
            val emuKey = FolderItemEntity.buildSelectionKey("EMULATOR", old.target)
            if (allSelectable.any { it.key == emuKey }) {
                byKey.add(emuKey)
            }
        }
        byKey.toSet()
    }

    var folderName by remember(existingFolder?.tileId) {
        mutableStateOf(existingFolder?.displayName.orEmpty())
    }
    var selectedIcon by remember(existingFolder?.tileId) {
        mutableStateOf(existingFolder?.folderIcon ?: FolderIconKey.NES_PAD)
    }
    var selectedColor by remember(existingFolder?.tileId) {
        mutableLongStateOf(existingFolder?.folderColorArgb ?: FolderColorPresets.DEFAULT_BLUE)
    }
    var selectedKeys by remember(existingFolder?.tileId, initialSelectedKeys) {
        mutableStateOf(initialSelectedKeys)
    }
    var activeTab by remember(existingFolder?.tileId) { mutableStateOf(FolderEditorTab.ITEMS) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(FolderPickFilter.ALL) }

    val filteredItems = remember(allSelectable, searchQuery, activeFilter) {
        allSelectable.filter { item ->
            val matchesFilter = when (activeFilter) {
                FolderPickFilter.ALL -> true
                FolderPickFilter.APPS -> item.itemType == "APP"
                FolderPickFilter.EMULATORS -> item.itemType == "EMULATOR"
                FolderPickFilter.SHORTCUTS -> item.itemType == "SHORTCUT" || item.itemType == "WEBSITE"
            }
            val matchesSearch = searchQuery.isBlank() ||
                item.label.contains(searchQuery, ignoreCase = true) ||
                item.target.contains(searchQuery, ignoreCase = true) ||
                (item.subtitle?.contains(searchQuery, ignoreCase = true) == true)
            matchesFilter && matchesSearch
        }
    }

    val filterCounts = remember(allSelectable) {
        mapOf(
            FolderPickFilter.ALL to allSelectable.size,
            FolderPickFilter.APPS to allSelectable.count { it.itemType == "APP" },
            FolderPickFilter.EMULATORS to allSelectable.count { it.itemType == "EMULATOR" },
            FolderPickFilter.SHORTCUTS to allSelectable.count { it.itemType == "SHORTCUT" || it.itemType == "WEBSITE" },
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        val doSave: () -> Unit = {
            val selectedEntities = allSelectable
                .filter { it.key in selectedKeys }
                .mapIndexed { idx, it -> it.toEntity(sortOrder = idx) }
            onSave(
                folderName.trim().ifBlank { selectedIcon.label },
                selectedIcon,
                selectedColor,
                selectedEntities,
            )
        }

        Surface(
            shape = RoundedCornerShape(0.dp),
            color = ShowroomSurface,
            modifier = Modifier
                .fillMaxSize()
                .testTag("folder_editor_dialog"),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                val isCompactHeight = maxHeight < 560.dp || maxWidth > maxHeight
                val gridColumns = if (maxWidth >= 780.dp) 3 else if (maxWidth >= 500.dp) 2 else 1

                if (isCompactHeight) {
                    // Landscape / short-height layout: single-row header + single-row filter/search + huge multi-column list!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // Row 1: Title | Tabs | Delete | Close | Save
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (existingFolder == null) "New Folder" else "Edit Folder",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ShowroomWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            FolderEditorTab.entries.forEach { tab ->
                                val isSelected = activeTab == tab
                                val tabText = if (tab == FolderEditorTab.ITEMS) {
                                    "Items (${selectedKeys.size})"
                                } else {
                                    tab.label
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) ArcadeCyan.copy(alpha = 0.22f) else ShowroomSurfaceHigh,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.6.dp else 1.dp,
                                        color = if (isSelected) ArcadeCyan else ShowroomOutline,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { activeTab = tab }
                                        .testTag("folder_tab_${tab.name.lowercase()}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                    ) {
                                        Text(
                                            text = tabText,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (isSelected) ArcadeCyan else ShowroomWhite,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (onDelete != null) {
                                IconButton(
                                    onClick = onDelete,
                                    modifier = Modifier.testTag("folder_delete_button"),
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete folder", tint = ArcadeDanger)
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("folder_editor_close"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = ShowroomWhite)
                            }
                            Button(
                                onClick = doSave,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeCyan,
                                    contentColor = ShowroomBgBottom,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("folder_save_button"),
                            ) {
                                Text(
                                    text = if (existingFolder == null) "Create" else "Save",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                )
                            }
                        }

                        if (activeTab == FolderEditorTab.ITEMS) {
                            // Row 2: Filter chips + compact inline search field
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    FolderPickFilter.entries.forEach { filter ->
                                        val selected = filter == activeFilter
                                        val count = filterCounts[filter] ?: 0
                                        Surface(
                                            shape = RoundedCornerShape(100.dp),
                                            color = if (selected) ArcadeCyan.copy(alpha = 0.22f) else ShowroomSurfaceHigh,
                                            border = BorderStroke(1.2.dp, if (selected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.7f)),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clickable { activeFilter = filter }
                                                .testTag("folder_filter_${filter.name.lowercase()}"),
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                            ) {
                                                Text(
                                                    text = "${filter.label} ($count)",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    ),
                                                    color = if (selected) ArcadeCyan else ShowroomWhite,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                                CompactFolderSearchField(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    modifier = Modifier.weight(0.9f).widthIn(min = 160.dp, max = 300.dp),
                                )
                            }

                            if (filteredItems.isEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "No matching items found.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ShowroomMuted,
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(gridColumns),
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(top = 2.dp, bottom = 8.dp),
                                ) {
                                    items(filteredItems, key = { it.key }) { item ->
                                        FolderSelectableCheckRow(
                                            item = item,
                                            checked = item.key in selectedKeys,
                                            onToggle = {
                                                selectedKeys = if (item.key in selectedKeys) {
                                                    selectedKeys - item.key
                                                } else {
                                                    selectedKeys + item.key
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                FolderAppearanceSection(
                                    folderName = folderName,
                                    onNameChange = { folderName = it },
                                    selectedIcon = selectedIcon,
                                    onSelectIcon = { selectedIcon = it },
                                    selectedColor = selectedColor,
                                    onSelectColor = { selectedColor = it },
                                )
                            }
                        }
                    }
                } else {
                    // Portrait / tall layout
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (existingFolder == null) "New Folder" else "Edit Folder",
                                style = MaterialTheme.typography.titleLarge,
                                color = ShowroomWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (onDelete != null) {
                                IconButton(
                                    onClick = onDelete,
                                    modifier = Modifier.testTag("folder_delete_button"),
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete folder", tint = ArcadeDanger)
                                }
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.testTag("folder_editor_close")) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomWhite)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FolderEditorTab.entries.forEach { tab ->
                                val isSelected = activeTab == tab
                                val tabText = if (tab == FolderEditorTab.ITEMS) {
                                    "Add Items (${selectedKeys.size})"
                                } else {
                                    tab.label
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) ArcadeCyan.copy(alpha = 0.22f) else ShowroomSurfaceHigh,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.8.dp else 1.dp,
                                        color = if (isSelected) ArcadeCyan else ShowroomOutline,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { activeTab = tab }
                                        .testTag("folder_tab_${tab.name.lowercase()}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = tabText,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                            color = if (isSelected) ArcadeCyan else ShowroomWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (activeTab == FolderEditorTab.ITEMS) {
                            Column(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FolderFilterChipsRow(
                                    activeFilter = activeFilter,
                                    counts = filterCounts,
                                    onSelectFilter = { activeFilter = it },
                                )
                                CompactFolderSearchField(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (filteredItems.isEmpty()) {
                                    Box(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "No matching items found.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ShowroomMuted,
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp),
                                    ) {
                                        items(filteredItems, key = { it.key }) { item ->
                                            FolderSelectableCheckRow(
                                                item = item,
                                                checked = item.key in selectedKeys,
                                                onToggle = {
                                                    selectedKeys = if (item.key in selectedKeys) {
                                                        selectedKeys - item.key
                                                    } else {
                                                        selectedKeys + item.key
                                                    }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                FolderAppearanceSection(
                                    folderName = folderName,
                                    onNameChange = { folderName = it },
                                    selectedIcon = selectedIcon,
                                    onSelectIcon = { selectedIcon = it },
                                    selectedColor = selectedColor,
                                    onSelectColor = { selectedColor = it },
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ShowroomOutline),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("Cancel", color = ShowroomWhite)
                            }
                            Button(
                                onClick = doSave,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeCyan,
                                    contentColor = ShowroomBgBottom,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("folder_save_button"),
                            ) {
                                Text(if (existingFolder == null) "Create Folder" else "Save Folder")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactFolderSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ShowroomSurfaceHigh,
        border = BorderStroke(1.dp, if (query.isNotEmpty()) ArcadeCyan else ShowroomOutline),
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = if (query.isNotEmpty()) 2.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = if (query.isNotEmpty()) ArcadeCyan else ShowroomMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShowroomSubtle,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ShowroomWhite),
                    cursorBrush = SolidColor(ArcadeCyan),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = ShowroomMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderFilterChipsRow(
    activeFilter: FolderPickFilter,
    counts: Map<FolderPickFilter, Int>,
    onSelectFilter: (FolderPickFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FolderPickFilter.entries.forEach { filter ->
            val selected = filter == activeFilter
            val count = counts[filter] ?: 0
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = if (selected) ArcadeCyan.copy(alpha = 0.22f) else ShowroomSurfaceHigh,
                border = BorderStroke(1.2.dp, if (selected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { onSelectFilter(filter) }
                    .testTag("folder_filter_${filter.name.lowercase()}"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "${filter.label} ($count)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (selected) ArcadeCyan else ShowroomWhite,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderAppearanceSection(
    folderName: String,
    onNameChange: (String) -> Unit,
    selectedIcon: FolderIconKey,
    onSelectIcon: (FolderIconKey) -> Unit,
    selectedColor: Long,
    onSelectColor: (Long) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        FolderTileGraphic(
            iconKey = selectedIcon,
            colorArgb = selectedColor,
            modifier = Modifier.size(72.dp),
        )
        OutlinedTextField(
            value = folderName,
            onValueChange = onNameChange,
            label = { Text("Folder Name") },
            placeholder = { Text(selectedIcon.label) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ArcadeCyan,
                unfocusedBorderColor = ShowroomOutline,
                focusedLabelColor = ArcadeCyan,
                unfocusedLabelColor = ShowroomMuted,
                focusedTextColor = ShowroomWhite,
                unfocusedTextColor = ShowroomWhite,
                cursorColor = ArcadeCyan,
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("folder_name_input"),
        )
    }

    Text(
        text = "Console & Folder Icon",
        style = MaterialTheme.typography.labelLarge,
        color = ShowroomMuted,
    )

    // 5-per-row icon grid rendered in 2 crisp rows so it scrolls smoothly in both orientations
    val rows = remember { FolderIconKey.entries.chunked(5) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowIcons ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowIcons.forEach { iconKey ->
                    val isSelected = iconKey == selectedIcon
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) Color(selectedColor).copy(alpha = 0.22f) else ShowroomSurfaceHigh,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clickable { onSelectIcon(iconKey) }
                            .testTag("folder_icon_${iconKey.storageValue.lowercase()}"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(6.dp),
                        ) {
                            FolderTileGraphic(
                                iconKey = iconKey,
                                colorArgb = selectedColor,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }

    Text(
        text = "Folder Color",
        style = MaterialTheme.typography.labelLarge,
        color = ShowroomMuted,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FolderColorPresets.palette.forEach { (label, argb) ->
            val selected = argb == selectedColor
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelectColor(argb) }
                    .testTag("folder_color_${label.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else ShowroomOutline,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = label, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderSelectableCheckRow(
    item: FolderSelectableItem,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val context = LocalContext.current
    val resolvedFilePath = remember(item.iconPath, item.cachedIconPath) {
        when {
            !item.iconPath.isNullOrBlank() && File(item.iconPath).exists() -> item.iconPath
            !item.cachedIconPath.isNullOrBlank() && File(item.cachedIconPath).exists() -> item.cachedIconPath
            else -> null
        }
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (checked) ArcadeCyan.copy(alpha = 0.16f) else ShowroomSurfaceHigh,
        border = BorderStroke(if (checked) 1.5.dp else 1.dp, if (checked) ArcadeCyan else ShowroomOutline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                item.iconDrawable != null -> {
                    SmallAppIcon(drawable = item.iconDrawable, contentDescription = item.label, size = 44.dp)
                }
                resolvedFilePath != null -> {
                    AsyncImage(
                        model = remember(resolvedFilePath, context) {
                            ImageRequest.Builder(context)
                                .data(File(resolvedFilePath))
                                .crossfade(false)
                                .build()
                        },
                        contentDescription = item.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(11.dp)),
                    )
                }
                item.itemType == "WEBSITE" -> {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xFF0D4B63)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = item.label,
                            tint = ArcadeCyan,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(ShowroomOutline.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (item.itemType == "EMULATOR") Icons.Rounded.SportsEsports else Icons.Rounded.Shortcut,
                            contentDescription = item.label,
                            tint = ArcadeCyan,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = ShowroomWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!item.subtitle.isNullOrBlank()) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ArcadeCyan.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (checked) ArcadeCyan else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (checked) ArcadeCyan else ShowroomMuted,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) {
                    Icon(Icons.Rounded.Check, contentDescription = "Included", tint = ShowroomBgBottom, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

private fun Modifier.folderFocusGlow(
    active: Boolean,
    color: Color,
    cornerRadius: Dp = 16.dp,
): Modifier = drawBehind {
    if (!active) return@drawBehind
    val cr = cornerRadius.toPx()
    listOf(
        10.dp.toPx() to 0.14f,
        5.5.dp.toPx() to 0.24f,
        2.5.dp.toPx() to 0.34f,
    ).forEach { (spread, alpha) ->
        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(cr + spread, cr + spread),
        )
    }
}

/**
 * Console-style opened folder overlay (modeled after the tabbed folder preview in the bottom screen).
 * Supports D-pad & joystick navigation across folder apps, Edit/Close pills, and L1/R1 folder switching.
 */
@Composable
fun FolderOpenOverlay(
    folder: DisplayTile,
    items: List<FolderItemEntity>,
    installedApps: List<InstalledApp>,
    cachedIconPaths: Map<String, String> = emptyMap(),
    controllerActive: Boolean = false,
    focusedIndex: Int = 0,
    focusTarget: FolderFocusTarget = FolderFocusTarget.GRID,
    folderCount: Int = 1,
    tapToFocusEnabled: Boolean = false,
    onSwitchFolder: (Int) -> Unit = {},
    onColumnsChanged: (Int) -> Unit = {},
    onFocusedIndexChange: (Int) -> Unit = {},
    onLaunchItem: (FolderItemEntity) -> Unit,
    onEditFolder: () -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val installedMap = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val folderColor = remember(folder.folderColorArgb) { Color(folder.folderColorArgb) }
    val folderShape = remember { FolderTabShape() }
    val gridState = rememberLazyGridState()
    val clampedFocus = if (items.isEmpty()) 0 else focusedIndex.coerceIn(0, items.lastIndex)

    LaunchedEffect(folder.tileId, clampedFocus, focusTarget, items.size) {
        if (focusTarget == FolderFocusTarget.GRID && items.isNotEmpty()) {
            runCatching { gridState.animateScrollToItem(clampedFocus) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2090B10))
            .clickable(onClick = onDismiss)
            .testTag("folder_open_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .clickable(enabled = false) {},
        ) {
            // Iconic tabbed folder body holding the app grid
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 420.dp)
                    .clip(folderShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                folderColor.copy(alpha = 0.96f),
                                Color(
                                    red = (folderColor.red * 0.72f).coerceIn(0f, 1f),
                                    green = (folderColor.green * 0.72f).coerceIn(0f, 1f),
                                    blue = (folderColor.blue * 0.72f).coerceIn(0f, 1f),
                                    alpha = 0.98f,
                                ),
                            ),
                        ),
                    )
                    .padding(start = 22.dp, end = 22.dp, top = 54.dp, bottom = 22.dp),
            ) {
                val columns = remember(maxWidth) {
                    (maxWidth.value / 100f).toInt().coerceIn(2, 5)
                }
                LaunchedEffect(columns) {
                    onColumnsChanged(columns)
                }

                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "This folder is empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        Button(
                            onClick = onEditFolder,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = folderColor,
                            ),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Apps")
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        itemsIndexed(items, key = { _, it -> it.id }) { index, item ->
                            val context = LocalContext.current
                            val fallbackPkg = item.emulatorPackage ?: item.target
                            val app = installedMap[fallbackPkg]
                            val cachedFilePath = app?.cachedIconPath ?: cachedIconPaths[fallbackPkg]
                            val resolvedIconFile = remember(item.iconPath, cachedFilePath) {
                                when {
                                    !item.iconPath.isNullOrBlank() && File(item.iconPath).exists() -> item.iconPath
                                    !cachedFilePath.isNullOrBlank() && File(cachedFilePath).exists() -> cachedFilePath
                                    else -> null
                                }
                            }
                            val isFocused = controllerActive && focusTarget == FolderFocusTarget.GRID && index == clampedFocus
                            val itemScale by animateFloatAsState(
                                targetValue = if (isFocused) 1.11f else 1.0f,
                                animationSpec = tween(durationMillis = 120),
                                label = "folderItemScale",
                            )
                            val displayLabel = if (item.itemType == "APP" && item.shortcutId.isNullOrBlank() && item.romUri.isNullOrBlank()) {
                                app?.label ?: item.label
                            } else {
                                item.label.ifBlank { app?.label ?: item.target }
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .zIndex(if (isFocused) 5f else 0f)
                                    .graphicsLayer {
                                        scaleX = itemScale
                                        scaleY = itemScale
                                    }
                                    .folderFocusGlow(active = isFocused, color = Color.White, cornerRadius = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isFocused) Color.White.copy(alpha = 0.24f) else Color.Transparent)
                                    .border(
                                        width = if (isFocused) 2.2.dp else 0.dp,
                                        color = if (isFocused) Color.White else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable {
                                        if (tapToFocusEnabled && !isFocused) {
                                            onFocusedIndexChange(index)
                                        } else {
                                            onFocusedIndexChange(index)
                                            onLaunchItem(item)
                                        }
                                    }
                                    .padding(6.dp)
                                    .testTag("folder_item_$index"),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.Black.copy(alpha = if (isFocused) 0.36f else 0.24f),
                                    border = BorderStroke(
                                        width = if (isFocused) 2.dp else 1.5.dp,
                                        color = if (isFocused) ArcadeCyan else Color.White.copy(alpha = 0.4f),
                                    ),
                                    modifier = Modifier.size(62.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        when {
                                            !item.iconPath.isNullOrBlank() && resolvedIconFile == item.iconPath -> {
                                                AsyncImage(
                                                    model = remember(resolvedIconFile, context) {
                                                        ImageRequest.Builder(context)
                                                            .data(File(resolvedIconFile!!))
                                                            .crossfade(true)
                                                            .build()
                                                    },
                                                    contentDescription = displayLabel,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(RoundedCornerShape(12.dp)),
                                                )
                                            }
                                            item.itemType == "WEBSITE" -> {
                                                Icon(
                                                    imageVector = Icons.Rounded.Language,
                                                    contentDescription = displayLabel,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(32.dp),
                                                )
                                            }
                                            app?.icon != null || resolvedIconFile != null -> {
                                                SmallAppIcon(
                                                    drawable = app?.icon,
                                                    cachedIconPath = resolvedIconFile,
                                                    contentDescription = displayLabel,
                                                    size = 54.dp,
                                                )
                                            }
                                            else -> {
                                                Icon(
                                                    imageVector = if (item.itemType == "EMULATOR") Icons.Rounded.SportsEsports else Icons.Rounded.Shortcut,
                                                    contentDescription = displayLabel,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(32.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Folder name + action pills beneath the folder (with L1/R1 switch arrows when >1 folder)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (folderCount > 1) {
                    Surface(
                        shape = CircleShape,
                        color = ShowroomSurfaceHigh.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, ShowroomOutline),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onSwitchFolder(-1) }
                            .testTag("folder_prev_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous folder",
                                tint = ShowroomWhite,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = ShowroomSurfaceHigh.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, ShowroomOutline),
                ) {
                    Text(
                        text = folder.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ShowroomWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .widthIn(max = 180.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
                if (folderCount > 1) {
                    Surface(
                        shape = CircleShape,
                        color = ShowroomSurfaceHigh.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, ShowroomOutline),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onSwitchFolder(1) }
                            .testTag("folder_next_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next folder",
                                tint = ShowroomWhite,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                val editFocused = controllerActive && focusTarget == FolderFocusTarget.EDIT
                val editScale by animateFloatAsState(
                    targetValue = if (editFocused) 1.07f else 1.0f,
                    animationSpec = tween(110),
                    label = "folderEditScale",
                )
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (editFocused) ArcadeCyan.copy(alpha = 0.30f) else ShowroomSurfaceHigh.copy(alpha = 0.96f),
                    border = BorderStroke(
                        width = if (editFocused) 2.2.dp else 1.dp,
                        color = if (editFocused) Color.White else ArcadeCyan.copy(alpha = 0.6f),
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .graphicsLayer {
                            scaleX = editScale
                            scaleY = editScale
                        }
                        .folderFocusGlow(active = editFocused, color = ArcadeCyan, cornerRadius = 24.dp)
                        .clickable(onClick = onEditFolder)
                        .testTag("folder_open_edit_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit folder", tint = if (editFocused) Color.White else ArcadeCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", style = MaterialTheme.typography.labelLarge, color = ShowroomWhite)
                    }
                }

                val closeFocused = controllerActive && focusTarget == FolderFocusTarget.CLOSE
                val closeScale by animateFloatAsState(
                    targetValue = if (closeFocused) 1.07f else 1.0f,
                    animationSpec = tween(110),
                    label = "folderCloseScale",
                )
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (closeFocused) Color.White.copy(alpha = 0.22f) else ShowroomSurfaceHigh.copy(alpha = 0.96f),
                    border = BorderStroke(
                        width = if (closeFocused) 2.2.dp else 1.dp,
                        color = if (closeFocused) Color.White else ShowroomOutline,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .graphicsLayer {
                            scaleX = closeScale
                            scaleY = closeScale
                        }
                        .folderFocusGlow(active = closeFocused, color = Color.White, cornerRadius = 24.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("folder_open_close_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close folder", tint = ShowroomWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Close", style = MaterialTheme.typography.labelLarge, color = ShowroomWhite)
                    }
                }
            }
        }
    }
}
