package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DockItemType
import com.example.data.IconPackIconEntry
import com.example.data.IconPackInfo
import com.example.data.InstalledApp
import com.example.ui.components.SmallAppIcon
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeCyanBright
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AddDockItemDialog(
    installedApps: List<InstalledApp>,
    detectedEmulators: List<InstalledApp>,
    currentDockCount: Int,
    dockLimit: Int,
    onAddItem: (DockItemType, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Apps, 1 = Emulators, 2 = Website
    var query by remember { mutableStateOf("") }
    var websiteName by remember { mutableStateOf("") }
    var websiteUrl by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, query) {
        if (query.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }
    }
    val emulatorsPool = remember(detectedEmulators, installedApps) {
        if (detectedEmulators.isNotEmpty()) detectedEmulators else installedApps
    }
    val filteredEmulators = remember(emulatorsPool, query) {
        if (query.isBlank()) emulatorsPool
        else emulatorsPool.filter {
            it.label.contains(query, ignoreCase = true) || it.packageName.contains(query, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ShowroomOutline),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 680.dp)
                .heightIn(max = 460.dp)
                .testTag("add_dock_item_dialog"),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Add to Dock",
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                        )
                        Text(
                            text = "$currentDockCount / $dockLimit slots used",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (currentDockCount >= dockLimit) ArcadeCyanBright else ShowroomMuted,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DockTabChip("Apps", Icons.Rounded.Apps, selectedTab == 0, { selectedTab = 0 }, Modifier.weight(1f))
                    DockTabChip("Emulators", Icons.Rounded.SportsEsports, selectedTab == 1, { selectedTab = 1 }, Modifier.weight(1f))
                    DockTabChip("Website", Icons.Rounded.Language, selectedTab == 2, { selectedTab = 2 }, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedTab) {
                    0, 1 -> {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text(if (selectedTab == 0) "Search apps..." else "Search emulators...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ShowroomMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ArcadeCyan,
                                unfocusedBorderColor = ShowroomOutline,
                                focusedTextColor = ShowroomWhite,
                                unfocusedTextColor = ShowroomWhite,
                                cursorColor = ArcadeCyan,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dock_picker_search_input"),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val list = if (selectedTab == 0) filteredApps else filteredEmulators
                        val itemType = if (selectedTab == 0) DockItemType.APP else DockItemType.EMULATOR
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(list, key = { it.packageName }) { app ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SmallAppIcon(drawable = app.icon, cachedIconPath = app.cachedIconPath, contentDescription = app.label, size = 38.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ShowroomWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = app.packageName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ShowroomMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onAddItem(itemType, app.label, app.packageName)
                                                onDismiss()
                                            },
                                            enabled = currentDockCount < dockLimit,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Add", color = if (currentDockCount < dockLimit) ArcadeCyan else ShowroomMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        OutlinedTextField(
                            value = websiteName,
                            onValueChange = { websiteName = it },
                            label = { Text("Website Name") },
                            placeholder = { Text("YouTube, RetroArch Docs...") },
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
                                .fillMaxWidth()
                                .testTag("dock_website_name_input"),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = websiteUrl,
                            onValueChange = { websiteUrl = it },
                            label = { Text("Website URL") },
                            placeholder = { Text("https://example.com") },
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
                                .fillMaxWidth()
                                .testTag("dock_website_url_input"),
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val target = websiteUrl.trim()
                                val label = websiteName.trim().ifBlank { target }
                                onAddItem(DockItemType.WEBSITE, label, target)
                                onDismiss()
                            },
                            enabled = websiteUrl.isNotBlank() && currentDockCount < dockLimit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcadeCyan,
                                contentColor = ShowroomBgBottom,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dock_add_website_confirm_button"),
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Website to Dock", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DockTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ArcadeCyan else ShowroomSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) ArcadeCyan else ShowroomOutline),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ShowroomBgBottom else ShowroomMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ShowroomBgBottom else ShowroomWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ImageSourceChoiceDialog(
    appName: String,
    onChooseIconPack: () -> Unit,
    onChooseGalleryImage: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ShowroomOutline),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp)
                .testTag("image_source_choice_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Choose Image Source",
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                        )
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomMuted)
                    }
                }

                ChoiceOptionCard(
                    icon = Icons.Rounded.Palette,
                    title = "Icon Pack",
                    subtitle = "Pick a custom icon from an installed icon pack for this app only",
                    accentColor = ArcadeCyan,
                    onClick = onChooseIconPack,
                    testTag = "choice_icon_pack_button",
                )
                ChoiceOptionCard(
                    icon = Icons.Rounded.Image,
                    title = "Image",
                    subtitle = "Pick an image from your gallery",
                    accentColor = ArcadeCyanBright,
                    onClick = onChooseGalleryImage,
                    testTag = "choice_gallery_image_button",
                )
            }
        }
    }
}

@Composable
private fun ChoiceOptionCard(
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
        border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = ShowroomWhite)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ShowroomMuted)
            }
        }
    }
}

@Composable
fun IconPackIconPickerDialog(
    targetAppName: String,
    installedPacks: List<IconPackInfo>,
    initialPackPackage: String?,
    loadEntries: suspend (String) -> List<IconPackIconEntry>,
    loadDrawable: (String, String) -> Drawable?,
    onSelectIcon: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedPackPkg by remember(installedPacks, initialPackPackage) {
        mutableStateOf(
            initialPackPackage?.takeIf { pkg -> installedPacks.any { it.packageName == pkg } }
                ?: installedPacks.firstOrNull()?.packageName,
        )
    }
    var searchQuery by remember { mutableStateOf("") }

    val entries by produceState<List<IconPackIconEntry>?>(initialValue = null, selectedPackPkg) {
        value = null
        val pkg = selectedPackPkg ?: run {
            value = emptyList()
            return@produceState
        }
        value = loadEntries(pkg)
    }

    val filtered = remember(entries, searchQuery) {
        val list = entries ?: return@remember null
        if (searchQuery.isBlank()) list
        else list.filter {
            it.displayLabel.contains(searchQuery, ignoreCase = true) ||
                it.drawableName.contains(searchQuery, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ShowroomOutline),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 760.dp)
                .heightIn(max = 460.dp)
                .testTag("icon_pack_icon_picker_dialog"),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pick Icon for $targetAppName",
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Changes only this app's icon",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomMuted)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (installedPacks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = ShowroomMuted, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No icon packs installed yet",
                                style = MaterialTheme.typography.titleSmall,
                                color = ShowroomWhite,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Install an ADW, Nova, or Apex compatible icon pack to browse custom icons here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        installedPacks.forEach { pack ->
                            val selected = pack.packageName == selectedPackPkg
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ArcadeCyan else ShowroomSurfaceHigh,
                                border = BorderStroke(1.dp, if (selected) ArcadeCyan else ShowroomOutline),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { selectedPackPkg = pack.packageName },
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                ) {
                                    SmallAppIcon(drawable = pack.icon, contentDescription = pack.label, size = 24.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = pack.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) ShowroomBgBottom else ShowroomWhite,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search icons...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ShowroomMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArcadeCyan,
                            unfocusedBorderColor = ShowroomOutline,
                            focusedTextColor = ShowroomWhite,
                            unfocusedTextColor = ShowroomWhite,
                            cursorColor = ArcadeCyan,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("icon_pack_search_input"),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (filtered == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = ArcadeCyan)
                        }
                    } else if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No icons matched your search.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShowroomMuted,
                            )
                        }
                    } else {
                        val activePack = selectedPackPkg ?: return@Column
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 68.dp),
                            contentPadding = PaddingValues(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            items(filtered, key = { "$activePack|${it.drawableName}" }) { entry ->
                                val iconDrawable by produceState<Drawable?>(
                                    initialValue = null,
                                    activePack,
                                    entry.drawableName,
                                ) {
                                    value = withContext(Dispatchers.IO) {
                                        loadDrawable(activePack, entry.drawableName)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clickable { onSelectIcon(activePack, entry.drawableName) },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (iconDrawable != null) {
                                            SmallAppIcon(
                                                drawable = iconDrawable,
                                                contentDescription = entry.displayLabel,
                                                size = 44.dp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
