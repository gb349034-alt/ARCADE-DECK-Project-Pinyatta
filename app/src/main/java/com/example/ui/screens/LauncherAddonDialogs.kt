package com.example.ui.screens

import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.data.AppShortcutInfo
import com.example.data.AvailableWidgetInfo
import com.example.data.IconPackIconEntry
import com.example.data.IconPackInfo
import com.example.data.InstalledApp
import com.example.data.ShortcutCreatorInfo
import com.example.data.TileMediaType
import com.example.data.TileType
import com.example.ui.DisplayTile
import com.example.ui.components.SmallAppIcon
import com.example.ui.components.rememberArcadeImageLoader
import java.io.File
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSubtle
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite

@Composable
fun WidgetPickerDialog(
    widgets: List<AvailableWidgetInfo>,
    isLoading: Boolean,
    onSelectWidget: (AvailableWidgetInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(widgets, searchQuery) {
        if (searchQuery.isBlank()) widgets
        else widgets.filter {
            it.widgetLabel.contains(searchQuery, ignoreCase = true) ||
                it.appLabel.contains(searchQuery, ignoreCase = true)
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
                .widthIn(max = 640.dp)
                .heightIn(max = 560.dp)
                .fillMaxHeight(0.84f)
                .testTag("widget_picker_dialog"),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Add Widget", style = MaterialTheme.typography.titleLarge, color = ShowroomWhite)
                        Text(
                            "Widgets appear on your Home screen. Use Rearrange to move or remove them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("widget_picker_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomWhite)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search widgets...", color = ShowroomSubtle) },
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
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                )

                when {
                    isLoading -> {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ArcadeCyan)
                        }
                    }
                    filtered.isEmpty() -> {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No widgets found on this device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShowroomMuted,
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filtered, key = { "${it.providerPackage}/${it.providerClass}" }) { widget ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectWidget(widget) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SmallAppIcon(
                                            drawable = widget.icon,
                                            contentDescription = widget.widgetLabel,
                                            size = 44.dp,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = widget.widgetLabel,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ShowroomWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${widget.appLabel} · ${widget.minWidthDp}×${widget.minHeightDp}dp",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ShowroomMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = ArcadeCyan)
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

@Composable
fun ShortcutPickerDialog(
    creators: List<ShortcutCreatorInfo>,
    appShortcuts: List<AppShortcutInfo>,
    isDefaultLauncher: Boolean,
    installedIconPacks: List<IconPackInfo> = emptyList(),
    loadIconPackEntries: suspend (String) -> List<IconPackIconEntry> = { emptyList() },
    loadIconPackDrawable: (String, String) -> Drawable? = { _, _ -> null },
    onPickCreator: (ShortcutCreatorInfo) -> Unit,
    onPickAppShortcut: (AppShortcutInfo) -> Unit,
    onAddWebsite: (name: String, url: String, galleryImageUri: Uri?, iconPackPackage: String?, iconPackDrawable: String?) -> Unit = { _, _, _, _, _ -> },
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Create, 1 = Quick, 2 = Website
    var searchQuery by remember { mutableStateOf("") }

    var websiteName by remember { mutableStateOf("") }
    var websiteUrl by remember { mutableStateOf("") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var pickedPackPkg by remember { mutableStateOf<String?>(null) }
    var pickedPackDrawableName by remember { mutableStateOf<String?>(null) }
    var pickedPackPreviewDrawable by remember { mutableStateOf<Drawable?>(null) }
    var showPackPicker by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            pickedPackPkg = null
            pickedPackDrawableName = null
            pickedPackPreviewDrawable = null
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
                .widthIn(max = 640.dp)
                .heightIn(max = 560.dp)
                .fillMaxHeight(0.84f)
                .testTag("shortcut_picker_dialog"),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Add Shortcut", style = MaterialTheme.typography.titleLarge, color = ShowroomWhite)
                        Text(
                            "Add app shortcuts or websites as full app-like tiles on Home.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("shortcut_picker_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomWhite)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PickerTabChip(
                        label = "Create (${creators.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f).testTag("shortcut_tab_create"),
                    )
                    PickerTabChip(
                        label = "Apps (${appShortcuts.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f).testTag("shortcut_tab_apps"),
                    )
                    PickerTabChip(
                        label = "Website",
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f).testTag("shortcut_tab_website"),
                    )
                }

                if (selectedTab != 2) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search shortcuts...", color = ShowroomSubtle) },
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
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                    )
                }

                if (selectedTab == 0) {
                    val filteredCreators = remember(creators, searchQuery) {
                        if (searchQuery.isBlank()) creators
                        else creators.filter {
                            it.shortcutLabel.contains(searchQuery, ignoreCase = true) ||
                                it.appLabel.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filteredCreators.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No apps expose Create Shortcut on this device.\nApps that support \"Add to Home screen\" also work automatically when Arcade Desk is your default launcher.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filteredCreators, key = { "${it.packageName}/${it.componentName.className}" }) { creator ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPickCreator(creator) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SmallAppIcon(
                                            drawable = creator.icon,
                                            cachedIconPath = creator.cachedIconPath,
                                            contentDescription = creator.shortcutLabel,
                                            size = 40.dp,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(creator.shortcutLabel, style = MaterialTheme.typography.titleSmall, color = ShowroomWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = if (creator.isEmulator) "${creator.appLabel} · Emulator" else creator.appLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (creator.isEmulator) ArcadeCyan else ShowroomMuted,
                                                maxLines = 1,
                                            )
                                        }
                                        Icon(Icons.Rounded.Add, contentDescription = "Create shortcut", tint = ArcadeCyan)
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedTab == 1) {
                    val filteredShortcuts = remember(appShortcuts, searchQuery) {
                        if (searchQuery.isBlank()) appShortcuts
                        else appShortcuts.filter {
                            it.label.contains(searchQuery, ignoreCase = true) ||
                                it.appLabel.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filteredShortcuts.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (!isDefaultLauncher) {
                                    "Set Arcade Desk as your default launcher to browse quick shortcuts from installed apps."
                                } else {
                                    "No quick app shortcuts found."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filteredShortcuts, key = { "${it.packageName}:${it.shortcutId}" }) { sc ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPickAppShortcut(sc) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SmallAppIcon(
                                            drawable = sc.icon,
                                            cachedIconPath = sc.cachedIconPath,
                                            contentDescription = sc.label,
                                            size = 40.dp,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sc.label, style = MaterialTheme.typography.titleSmall, color = ShowroomWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = if (sc.isEmulator) "${sc.appLabel} · Emulator" else sc.appLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (sc.isEmulator) ArcadeCyan else ShowroomMuted,
                                                maxLines = 1,
                                            )
                                        }
                                        Icon(Icons.Rounded.Add, contentDescription = "Add shortcut", tint = ArcadeCyan)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ShowroomSurfaceHigh,
                                border = BorderStroke(1.5.dp, ArcadeCyan.copy(alpha = 0.65f)),
                                modifier = Modifier.size(72.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        pickedImageUri != null -> {
                                            AsyncImage(
                                                model = pickedImageUri,
                                                contentDescription = "Website icon preview",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)),
                                            )
                                        }
                                        pickedPackPreviewDrawable != null -> {
                                            SmallAppIcon(
                                                drawable = pickedPackPreviewDrawable,
                                                contentDescription = "Website icon preview",
                                                size = 64.dp,
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = Icons.Rounded.Language,
                                                contentDescription = "Default website icon",
                                                tint = ArcadeCyan,
                                                modifier = Modifier.size(36.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Website Icon", style = MaterialTheme.typography.titleSmall, color = ShowroomWhite)
                                Text(
                                    text = when {
                                        pickedImageUri != null -> "Custom gallery image selected"
                                        pickedPackDrawableName != null -> "Icon pack icon selected"
                                        else -> "Pick an image or icon pack icon (or leave default globe)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShowroomMuted,
                                )
                            }
                            if (pickedImageUri != null || pickedPackDrawableName != null) {
                                IconButton(
                                    onClick = {
                                        pickedImageUri = null
                                        pickedPackPkg = null
                                        pickedPackDrawableName = null
                                        pickedPackPreviewDrawable = null
                                    },
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Reset icon", tint = ShowroomMuted)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("website_pick_image_button"),
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Image", color = ShowroomWhite, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showPackPicker = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("website_pick_icon_pack_button"),
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Icon Pack", color = ShowroomWhite, maxLines = 1)
                            }
                        }

                        OutlinedTextField(
                            value = websiteName,
                            onValueChange = { websiteName = it },
                            label = { Text("Website Name") },
                            placeholder = { Text("YouTube, Reddit, Wiki...") },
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
                            modifier = Modifier.fillMaxWidth().testTag("shortcut_website_name_input"),
                        )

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
                            modifier = Modifier.fillMaxWidth().testTag("shortcut_website_url_input"),
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                onAddWebsite(
                                    websiteName,
                                    websiteUrl,
                                    pickedImageUri,
                                    pickedPackPkg,
                                    pickedPackDrawableName,
                                )
                            },
                            enabled = websiteUrl.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcadeCyan,
                                contentColor = ShowroomBgBottom,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("shortcut_add_website_button"),
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Website to Home")
                        }
                    }
                }
            }
        }
    }

    if (showPackPicker) {
        IconPackIconPickerDialog(
            targetAppName = websiteName.ifBlank { "Website" },
            installedPacks = installedIconPacks,
            initialPackPackage = pickedPackPkg,
            loadEntries = loadIconPackEntries,
            loadDrawable = loadIconPackDrawable,
            onSelectIcon = { packPkg, drawableName ->
                showPackPicker = false
                pickedImageUri = null
                pickedPackPkg = packPkg
                pickedPackDrawableName = drawableName
                pickedPackPreviewDrawable = loadIconPackDrawable(packPkg, drawableName)
            },
            onDismiss = { showPackPicker = false },
        )
    }
}

@Composable
fun AddEmulatorRomDialog(
    detectedEmulators: List<InstalledApp>,
    allApps: List<InstalledApp>,
    onQueryFileName: (Uri) -> String?,
    onTakePersistableRead: (Uri) -> Unit,
    onAddRom: (emulatorApp: InstalledApp, title: String, romUri: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val candidateList = remember(detectedEmulators, allApps) {
        if (detectedEmulators.isNotEmpty()) detectedEmulators + allApps.filterNot { it.isEmulator }
        else allApps
    }
    var selectedEmulator by remember(candidateList) { mutableStateOf(candidateList.firstOrNull()) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var pickedFileName by remember { mutableStateOf<String?>(null) }
    var gameTitle by remember { mutableStateOf("") }

    val romPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onTakePersistableRead(uri)
            pickedUri = uri
            val fileName = onQueryFileName(uri) ?: "Game ROM"
            pickedFileName = fileName
            if (gameTitle.isBlank()) {
                gameTitle = fileName.substringBeforeLast('.').replace('_', ' ').trim().ifBlank { fileName }
            }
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
                .fillMaxWidth(0.94f)
                .widthIn(max = 680.dp)
                .heightIn(max = 560.dp)
                .fillMaxHeight(0.84f)
                .testTag("add_rom_dialog"),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                val isPortrait = maxWidth < 520.dp
                if (isPortrait) {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Game / ROM", style = MaterialTheme.typography.titleLarge, color = ShowroomWhite)
                        }
                        OutlinedButton(
                            onClick = { romPicker.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_rom_file_button"),
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = pickedFileName ?: "Choose ROM / ISO File",
                                color = ShowroomWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedTextField(
                            value = gameTitle,
                            onValueChange = { gameTitle = it },
                            label = { Text("Game Title") },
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
                            modifier = Modifier.fillMaxWidth().testTag("rom_title_input"),
                        )
                        Text(
                            text = selectedEmulator?.let { "Launches with: ${it.label}" } ?: "Select an emulator below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ArcadeCyan,
                        )
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(candidateList, key = { it.packageName }) { app ->
                                val isSelected = selectedEmulator?.packageName == app.packageName
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) ArcadeCyan.copy(alpha = 0.16f) else ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, if (isSelected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedEmulator = app },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SmallAppIcon(drawable = app.icon, cachedIconPath = app.cachedIconPath, contentDescription = app.label, size = 36.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(app.label, style = MaterialTheme.typography.titleSmall, color = ShowroomWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (app.isEmulator) {
                                                Text("Emulator", style = MaterialTheme.typography.labelSmall, color = ArcadeCyan)
                                            }
                                        }
                                        if (isSelected) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ArcadeCyan, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ShowroomOutline),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("Cancel", color = ShowroomWhite)
                            }
                            Button(
                                enabled = selectedEmulator != null && pickedUri != null && gameTitle.isNotBlank(),
                                onClick = {
                                    val emu = selectedEmulator ?: return@Button
                                    val uri = pickedUri ?: return@Button
                                    onAddRom(emu, gameTitle.trim(), uri.toString())
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeCyan,
                                    contentColor = ShowroomBgBottom,
                                ),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_add_rom_button"),
                            ) {
                                Text("Add to Home")
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Add Game / ROM", style = MaterialTheme.typography.titleLarge, color = ShowroomWhite)
                            }

                            OutlinedButton(
                                onClick = { romPicker.launch(arrayOf("*/*")) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_rom_file_button"),
                            ) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = pickedFileName ?: "Choose ROM / ISO File",
                                    color = ShowroomWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            OutlinedTextField(
                                value = gameTitle,
                                onValueChange = { gameTitle = it },
                                label = { Text("Game Title") },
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
                                modifier = Modifier.fillMaxWidth().testTag("rom_title_input"),
                            )

                            Text(
                                text = selectedEmulator?.let { "Launches with: ${it.label}" } ?: "Select an emulator on the right.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ArcadeCyan,
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = onDismiss,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ShowroomOutline),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Text("Cancel", color = ShowroomWhite)
                                }
                                Button(
                                    enabled = selectedEmulator != null && pickedUri != null && gameTitle.isNotBlank(),
                                    onClick = {
                                        val emu = selectedEmulator ?: return@Button
                                        val uri = pickedUri ?: return@Button
                                        onAddRom(emu, gameTitle.trim(), uri.toString())
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ArcadeCyan,
                                        contentColor = ShowroomBgBottom,
                                    ),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("confirm_add_rom_button"),
                                ) {
                                    Text("Add to Home")
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (detectedEmulators.isNotEmpty()) "Choose Emulator" else "No emulators auto-detected — pick any app",
                                style = MaterialTheme.typography.labelLarge,
                                color = ArcadeCyan,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(candidateList, key = { it.packageName }) { app ->
                                    val isSelected = selectedEmulator?.packageName == app.packageName
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) ArcadeCyan.copy(alpha = 0.16f) else ShowroomSurfaceHigh,
                                        border = BorderStroke(1.dp, if (isSelected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedEmulator = app },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            SmallAppIcon(drawable = app.icon, cachedIconPath = app.cachedIconPath, contentDescription = app.label, size = 36.dp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(app.label, style = MaterialTheme.typography.titleSmall, color = ShowroomWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                if (app.isEmulator) {
                                                    Text("Emulator", style = MaterialTheme.typography.labelSmall, color = ArcadeCyan)
                                                }
                                            }
                                            if (isSelected) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ArcadeCyan, modifier = Modifier.size(18.dp))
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
}

@Composable
private fun PickerTabChip(
    label: String,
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
        Box(contentAlignment = Alignment.Center) {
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
fun SearchDrawerItemsDialog(
    displayTiles: List<DisplayTile>,
    appShortcuts: List<AppShortcutInfo>,
    installedApps: List<InstalledApp>,
    onToggleTileInSearch: (DisplayTile, Boolean) -> Unit,
    onToggleAppShortcutInSearch: (AppShortcutInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    val imageLoader = rememberArcadeImageLoader()

    // Custom shortcuts, websites, emulator ROMs/shortcuts, and duplicates from Home
    val customTiles = remember(displayTiles) {
        displayTiles.filter {
            it.tileType == TileType.SHORTCUT ||
                it.tileType == TileType.WEBSITE ||
                !it.romUri.isNullOrBlank() ||
                !it.launchIntentUri.isNullOrBlank() ||
                !it.shortcutId.isNullOrBlank() ||
                (it.isDuplicate && it.tileType != TileType.FOLDER && it.tileType != TileType.APP_DRAWER)
        }.sortedBy { it.displayName.lowercase() }
    }
    val addedShortcutKeys = remember(displayTiles) {
        displayTiles
            .filter { it.showInSearch && !it.shortcutId.isNullOrBlank() }
            .map { "${it.packageName}:${it.shortcutId}" }
            .toSet()
    }
    val installedMap = remember(installedApps) { installedApps.associateBy { it.packageName } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ShowroomOutline),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 620.dp)
                .fillMaxHeight(0.88f)
                .testTag("search_drawer_items_dialog"),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "App Drawer & Search Items",
                            style = MaterialTheme.typography.titleMedium,
                            color = ShowroomWhite,
                        )
                        Text(
                            text = "Add shortcuts, ROMs, and websites using their exact same icon",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ShowroomMuted)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PickerTabChip(
                        label = "Home Items (${customTiles.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f),
                    )
                    PickerTabChip(
                        label = "App Shortcuts (${appShortcuts.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Filter items…", color = ShowroomSubtle) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ArcadeCyan) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArcadeCyan,
                        unfocusedBorderColor = ShowroomOutline,
                        focusedContainerColor = ShowroomSurfaceHigh,
                        unfocusedContainerColor = ShowroomSurfaceHigh,
                        focusedTextColor = ShowroomWhite,
                        unfocusedTextColor = ShowroomWhite,
                        cursorColor = ArcadeCyan,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                )

                if (selectedTab == 0) {
                    val filtered = remember(customTiles, searchQuery) {
                        if (searchQuery.isBlank()) customTiles
                        else customTiles.filter { it.displayName.contains(searchQuery, ignoreCase = true) }
                    }
                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No shortcuts, websites, or ROM tiles added yet.\nEmulator apps already appear automatically in Search with synced icons.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filtered, key = { it.uniqueKey }) { tile ->
                                val useCustomMedia = (tile.mediaType == TileMediaType.IMAGE || tile.mediaType == TileMediaType.GIF) &&
                                    !tile.mediaPath.isNullOrBlank() && File(tile.mediaPath).exists()
                                val useIconPath = !tile.iconPath.isNullOrBlank() && File(tile.iconPath).exists()
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (tile.showInSearch) ArcadeCyan.copy(alpha = 0.65f) else ShowroomOutline.copy(alpha = 0.6f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleTileInSearch(tile, !tile.showInSearch) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        when {
                                            useCustomMedia -> AsyncImage(
                                                model = File(tile.mediaPath!!),
                                                imageLoader = imageLoader,
                                                contentDescription = tile.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(10.dp)),
                                            )
                                            useIconPath -> AsyncImage(
                                                model = File(tile.iconPath!!),
                                                contentDescription = tile.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(10.dp)),
                                            )
                                            tile.tileType == TileType.WEBSITE -> Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(ShowroomSurface),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.Language, contentDescription = tile.displayName, tint = ArcadeCyan, modifier = Modifier.size(22.dp))
                                            }
                                            else -> SmallAppIcon(
                                                drawable = tile.appIcon,
                                                cachedIconPath = if (tile.iconPackPackage.isNullOrBlank()) tile.cachedIconPath else null,
                                                contentDescription = tile.displayName,
                                                size = 40.dp,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(tile.displayName, style = MaterialTheme.typography.titleSmall, color = ShowroomWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            val subtitle = when {
                                                !tile.romUri.isNullOrBlank() -> "Emulator ROM"
                                                tile.tileType == TileType.EMULATOR -> "Emulator Shortcut"
                                                tile.tileType == TileType.WEBSITE -> "Website Shortcut"
                                                tile.isDuplicate -> "Custom Clone"
                                                else -> "Shortcut"
                                            }
                                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ShowroomMuted, maxLines = 1)
                                        }
                                        Switch(
                                            checked = tile.showInSearch,
                                            onCheckedChange = { checked -> onToggleTileInSearch(tile, checked) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = ShowroomBgBottom,
                                                checkedTrackColor = ArcadeCyan,
                                                uncheckedThumbColor = ShowroomMuted,
                                                uncheckedTrackColor = ShowroomSurface,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val filtered = remember(appShortcuts, searchQuery) {
                        if (searchQuery.isBlank()) appShortcuts
                        else appShortcuts.filter {
                            it.label.contains(searchQuery, ignoreCase = true) ||
                                it.appLabel.contains(searchQuery, ignoreCase = true)
                        }
                    }
                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No quick app shortcuts found.\nSet Arcade Desk as your default launcher to browse shortcuts from installed apps & emulators.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(filtered, key = { "${it.packageName}:${it.shortcutId}" }) { sc ->
                                val isAdded = "${sc.packageName}:${sc.shortcutId}" in addedShortcutKeys
                                val fallbackCached = sc.cachedIconPath ?: installedMap[sc.packageName]?.cachedIconPath
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isAdded) ArcadeCyan.copy(alpha = 0.65f) else ShowroomOutline.copy(alpha = 0.6f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleAppShortcutInSearch(sc) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        SmallAppIcon(
                                            drawable = sc.icon,
                                            cachedIconPath = fallbackCached,
                                            contentDescription = sc.label,
                                            size = 40.dp,
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sc.label, style = MaterialTheme.typography.titleSmall, color = ShowroomWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = if (sc.isEmulator) "${sc.appLabel} · Emulator" else sc.appLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (sc.isEmulator) ArcadeCyan else ShowroomMuted,
                                                maxLines = 1,
                                            )
                                        }
                                        Switch(
                                            checked = isAdded,
                                            onCheckedChange = { onToggleAppShortcutInSearch(sc) },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = ShowroomBgBottom,
                                                checkedTrackColor = ArcadeCyan,
                                                uncheckedThumbColor = ShowroomMuted,
                                                uncheckedTrackColor = ShowroomSurface,
                                            ),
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
