package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrandingWatermark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Shortcut
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BackgroundConfig
import com.example.data.BackgroundMode
import com.example.data.DockItemType
import com.example.data.DockStyleConfig
import com.example.data.GlowConfig
import com.example.data.InstalledApp
import com.example.data.LauncherPrefs
import com.example.data.OrientationMode
import com.example.data.PressToPlayConfig
import com.example.data.StatusOverlayConfig
import com.example.data.TileMediaType
import com.example.data.WatermarkConfig
import com.example.ui.DisplayTile
import com.example.ui.LauncherUiState
import com.example.ui.components.ArcadeSquircleTile
import com.example.ui.components.FolderTileGraphic
import com.example.ui.components.ShowroomBackdrop
import com.example.ui.components.SmallAppIcon
import com.example.ui.components.StatusOverlay
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeDanger
import com.example.ui.theme.ArcadeSuccess
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSubtle
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onBack: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onToggleArcadeMode: (Boolean) -> Unit,
    onToggleSwitchMode: (Boolean) -> Unit,
    onSelectOrientationMode: (OrientationMode) -> Unit,
    onSelectArcadeLimit: (Int) -> Unit,
    onSelectGridColumns: (Int) -> Unit,
    onIconScaleChange: (Float) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onUpdateGlowConfig: (GlowConfig) -> Unit,
    onToggleHomeWidgets: (Boolean) -> Unit,
    onToggleNewSearchStyle: (Boolean) -> Unit,
    onToggleWebSearch: (Boolean) -> Unit,
    onToggleAppSettingsWidget: (Boolean) -> Unit,
    onToggleAndroidSettingsWidget: (Boolean) -> Unit,
    onOpenWidgetPicker: () -> Unit,
    onResizeWidget: (Long, Int, Int) -> Unit,
    onRemoveWidget: (Long) -> Unit,
    onOpenShortcutPicker: () -> Unit,
    onOpenCreateFolder: () -> Unit,
    onEditFolder: (DisplayTile) -> Unit,
    onAddEmulatorApp: (InstalledApp) -> Unit,
    onOpenAddRomDialog: () -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onPickMusic: (Uri) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onClearMusic: () -> Unit,
    onUpdateWatermark: (WatermarkConfig) -> Unit,
    onPickWatermarkMedia: (Uri, TileMediaType) -> Unit,
    onClearWatermark: () -> Unit,
    onOpenManageApps: () -> Unit,
    onRerunSetup: () -> Unit,
    onToggleDock: (Boolean) -> Unit,
    onDockLimitChange: (Int) -> Unit,
    onUpdateDockStyle: (DockStyleConfig) -> Unit,
    onOpenAddDockDialog: () -> Unit,
    onRemoveDockItem: (Long) -> Unit,
    onTogglePlayStoreWidget: (Boolean) -> Unit,
    onSelectPlayStoreTarget: (String?, String?) -> Unit,
    onSelectBackgroundColor: (Long) -> Unit,
    onPickBackgroundMedia: (Uri, TileMediaType) -> Unit,
    onUpdateBackgroundVideoAudio: (Boolean, Float) -> Unit = { _, _ -> },
    onResetBackground: () -> Unit,
    onSelectGlobalIconPack: (String?) -> Unit,
    onImportFont: (Uri) -> Unit,
    onResetFont: () -> Unit,
    onUpdatePressToPlay: (PressToPlayConfig) -> Unit = {},
    onResetPressToPlay: () -> Unit = {},
    onToggleAppDrawerButton: (Boolean) -> Unit = {},
    onUpdateStatusOverlay: (StatusOverlayConfig) -> Unit = {},
    onOpenSearchDrawerItems: () -> Unit = {},
    onToggleTapToFocus: (Boolean) -> Unit = {},
    onToggleWhatsNew: (Boolean) -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
) {
    BackHandler(onBack = onBack)
    var showShortcutTargetPicker by remember { mutableStateOf(false) }

    // Zero-permission pickers
    val musicPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) onPickMusic(uri) }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) onImportFont(uri) }

    val bgImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickBackgroundMedia(uri, TileMediaType.IMAGE) }

    val bgVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickBackgroundMedia(uri, TileMediaType.VIDEO) }

    val wmImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickWatermarkMedia(uri, TileMediaType.IMAGE) }

    val wmGifPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickWatermarkMedia(uri, TileMediaType.GIF) }

    val wmVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickWatermarkMedia(uri, TileMediaType.VIDEO) }

    ShowroomBackdrop(backgroundConfig = uiState.backgroundConfig) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = 820.dp)
                .align(Alignment.TopCenter),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = ShowroomWhite,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ShowroomWhite,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Default launcher
                SettingsCard(
                    title = stringResource(R.string.settings_default_section),
                    icon = if (uiState.isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                    iconTint = if (uiState.isDefaultLauncher) ArcadeSuccess else ArcadeCyan,
                ) {
                    Text(
                        text = stringResource(
                            if (uiState.isDefaultLauncher) R.string.settings_default_desc_active
                            else R.string.settings_default_desc_inactive,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShowroomMuted,
                    )
                    if (!uiState.isDefaultLauncher) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRequestDefaultLauncher,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArcadeCyan,
                                contentColor = ShowroomBgBottom,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_set_default_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.setup_set_default),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }

                // Tap to Focus Mode (OFF by default)
                SettingsCard(
                    title = "Tap to Focus Mode",
                    icon = Icons.Rounded.TouchApp,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = "First tap focuses, second tap opens",
                        subtitle = "Off by default. When on, tapping any app selects it just like a controller (glow, focus background, video, and music). Tap it again to launch.",
                        checked = uiState.tapToFocusEnabled,
                        onCheckedChange = onToggleTapToFocus,
                        testTag = "settings_tap_to_focus_switch",
                    )
                }

                // What's New (ON by default)
                SettingsCard(
                    title = "What's New",
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = "Show What's New on update",
                        subtitle = "On by default. Displays new additions and highlights from previous updates when launching Arcade Desk.",
                        checked = uiState.whatsNewEnabled,
                        onCheckedChange = onToggleWhatsNew,
                        testTag = "settings_whats_new_switch",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenWhatsNew,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_view_whats_new_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ArcadeCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View What's New",
                            style = MaterialTheme.typography.labelLarge,
                            color = ShowroomWhite,
                        )
                    }
                }

                // ALWAYS-ON-SCREEN DOCK (placed at the top so it's immediately visible!)
                SettingsCard(
                    title = "Always-On-Screen Dock",
                    icon = Icons.Rounded.Dock,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = "Enable Dock",
                        subtitle = "Always stays on screen at the bottom of Home. Toggle off anytime. Press X on controller to focus it.",
                        checked = uiState.dockEnabled,
                        onCheckedChange = onToggleDock,
                        testTag = "settings_dock_switch",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LabeledSlider(
                        label = "Dock App Limit",
                        valueText = "${uiState.dockLimit}",
                        value = uiState.dockLimit.toFloat(),
                        valueRange = LauncherPrefs.MIN_DOCK_LIMIT.toFloat()..LauncherPrefs.MAX_DOCK_LIMIT.toFloat(),
                        onValueChange = { v -> onDockLimitChange(v.roundToInt()) },
                        testTag = "settings_dock_limit_slider",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Dock Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ColorSwatchRow(
                        presets = DockStyleConfig.BG_PRESET_COLORS,
                        selectedArgb = uiState.dockStyleConfig.bgColorArgb,
                        onSelect = { argb ->
                            onUpdateDockStyle(uiState.dockStyleConfig.copy(bgColorArgb = argb))
                        },
                        tagPrefix = "dock_bg_color",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LabeledSlider(
                        label = "Dock Opacity",
                        valueText = "${(uiState.dockStyleConfig.bgAlpha * 100).roundToInt()}%",
                        value = uiState.dockStyleConfig.bgAlpha,
                        valueRange = 0.25f..1.0f,
                        onValueChange = { alpha ->
                            onUpdateDockStyle(uiState.dockStyleConfig.copy(bgAlpha = alpha))
                        },
                        testTag = "settings_dock_opacity_slider",
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Dock Border Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ColorSwatchRow(
                        presets = DockStyleConfig.BORDER_PRESET_COLORS,
                        selectedArgb = uiState.dockStyleConfig.borderColorArgb,
                        onSelect = { argb ->
                            onUpdateDockStyle(uiState.dockStyleConfig.copy(borderColorArgb = argb))
                        },
                        tagPrefix = "dock_border_color",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenAddDockDialog,
                        enabled = uiState.dockItems.size < uiState.dockLimit,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShowroomSurfaceHigh,
                            contentColor = ArcadeCyan,
                        ),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_add_dock_item_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add App, Emulator, or Website (${uiState.dockItems.size}/${uiState.dockLimit})")
                    }
                    if (uiState.dockItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.dockItems.forEach { item ->
                                val type = DockItemType.fromStorage(item.itemType)
                                val iconDrawable = remember(item.id, item.target, type, uiState.installedApps) {
                                    if (type == DockItemType.WEBSITE) null
                                    else uiState.installedApps.firstOrNull { it.packageName == item.target }?.icon
                                }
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
                                        if (type == DockItemType.WEBSITE) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(ArcadeCyan.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(Icons.Rounded.Language, contentDescription = null, tint = ArcadeCyan, modifier = Modifier.size(20.dp))
                                            }
                                        } else {
                                            val dockCached = remember(item.target, uiState.installedApps, uiState.cachedIconPaths) {
                                                uiState.installedApps.firstOrNull { it.packageName == item.target }?.cachedIconPath
                                                    ?: uiState.cachedIconPaths[item.target]
                                            }
                                            SmallAppIcon(
                                                drawable = iconDrawable,
                                                cachedIconPath = dockCached,
                                                contentDescription = item.label,
                                                size = 36.dp,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ShowroomWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = when (type) {
                                                    DockItemType.APP -> "App"
                                                    DockItemType.EMULATOR -> "Emulator"
                                                    DockItemType.WEBSITE -> item.target
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ShowroomMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveDockItem(item.id) },
                                            modifier = Modifier.testTag("settings_remove_dock_${item.id}"),
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove from dock", tint = ArcadeDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // BACKGROUND WALLPAPER (Color, Image, Looping Video + Reset Button)
                SettingsCard(
                    title = "Background",
                    icon = Icons.Rounded.Wallpaper,
                    iconTint = ArcadeCyan,
                ) {
                    val modeLabel = when (uiState.backgroundConfig.mode) {
                        BackgroundMode.DEFAULT -> "Default showroom gradient"
                        BackgroundMode.COLOR -> "Custom solid color"
                        BackgroundMode.IMAGE -> "Custom image wallpaper"
                        BackgroundMode.VIDEO -> "Custom looping video wallpaper"
                    }
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Background Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ColorSwatchRow(
                        presets = BackgroundConfig.PRESET_COLORS,
                        selectedArgb = if (uiState.backgroundConfig.mode == BackgroundMode.COLOR) uiState.backgroundConfig.colorArgb else -1L,
                        onSelect = onSelectBackgroundColor,
                        tagPrefix = "bg_color",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SmallPickerChip(
                            icon = Icons.Rounded.Image,
                            label = "Image",
                            onClick = { bgImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).testTag("bg_pick_image"),
                        )
                        SmallPickerChip(
                            icon = Icons.Rounded.VideoLibrary,
                            label = "Video",
                            onClick = { bgVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                            modifier = Modifier.weight(1f).testTag("bg_pick_video"),
                        )
                        OutlinedButton(
                            onClick = onResetBackground,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ArcadeDanger.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("bg_reset_button"),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset background", tint = ArcadeDanger, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = ArcadeDanger, maxLines = 1)
                        }
                    }
                    if (uiState.backgroundConfig.mode == BackgroundMode.VIDEO) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SwitchRow(
                            title = "Play MP4 Audio",
                            subtitle = "Muted by default. Turn on to hear sound from your background video.",
                            checked = uiState.backgroundConfig.videoAudioEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateBackgroundVideoAudio(enabled, uiState.backgroundConfig.videoVolume)
                            },
                            testTag = "settings_global_mp4_audio_switch",
                        )
                        if (uiState.backgroundConfig.videoAudioEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "MP4 Video Volume",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ShowroomMuted,
                                )
                                Text(
                                    text = "${(uiState.backgroundConfig.videoVolume * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArcadeCyan,
                                )
                            }
                            Slider(
                                value = uiState.backgroundConfig.videoVolume,
                                onValueChange = { v ->
                                    onUpdateBackgroundVideoAudio(true, v)
                                },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ArcadeCyan,
                                    activeTrackColor = ArcadeCyan,
                                    inactiveTrackColor = ShowroomOutline,
                                ),
                                modifier = Modifier.testTag("settings_global_mp4_volume_slider"),
                            )
                        }
                    }
                }

                // PRESS TO PLAY TEXT (ON by default — toggle, edit text, pick color, reset)
                SettingsCard(
                    title = "Press to Play",
                    icon = Icons.Rounded.Edit,
                    iconTint = ArcadeCyan,
                ) {
                    val ptp = uiState.pressToPlayConfig
                    var ptpDraft by remember(ptp.text) { mutableStateOf(ptp.text) }
                    SwitchRow(
                        title = "Show Press to Play Text",
                        subtitle = "On by default. Turn off to hide the caption on Home.",
                        checked = ptp.enabled,
                        onCheckedChange = { enabled ->
                            onUpdatePressToPlay(ptp.copy(enabled = enabled))
                        },
                        testTag = "settings_ptp_switch",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = ptpDraft,
                        onValueChange = { next ->
                            ptpDraft = next
                            onUpdatePressToPlay(ptp.copy(text = next.ifBlank { PressToPlayConfig.DEFAULT_TEXT }))
                        },
                        label = { Text("Caption Text") },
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
                            .testTag("settings_ptp_text_input"),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Text Color",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ColorSwatchRow(
                        presets = PressToPlayConfig.PRESET_COLORS,
                        selectedArgb = ptp.colorArgb,
                        onSelect = { color ->
                            onUpdatePressToPlay(ptp.copy(colorArgb = color))
                        },
                        tagPrefix = "ptp_color",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (ptp.enabled) ptp.text else "Hidden",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (ptp.enabled) Color(ptp.colorArgb) else ShowroomMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                ptpDraft = PressToPlayConfig.DEFAULT_TEXT
                                onResetPressToPlay()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ArcadeDanger.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ptp_reset_button"),
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset Press to Play", tint = ArcadeDanger, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", color = ArcadeDanger, maxLines = 1)
                        }
                    }
                }

                // STATUS OVERLAY (OFF by default — Time 12h/24h, Wi-Fi/Mobile Data, Dynamic Battery + Digits)
                SettingsCard(
                    title = "Status Overlay",
                    icon = Icons.Rounded.Schedule,
                    iconTint = ArcadeCyan,
                ) {
                    val statusCfg = uiState.statusOverlayConfig
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0A0D14),
                        border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (statusCfg.enabled) "Live Preview (On)" else "Live Preview (Off)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (statusCfg.enabled) ArcadeCyan else ShowroomMuted,
                            )
                            StatusOverlay(
                                config = statusCfg,
                                forceShowForPreview = true,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchRow(
                        title = "Enable Status Overlay",
                        subtitle = "Off by default. Shows time, Wi-Fi/mobile data, and battery in the top-right corner.",
                        checked = statusCfg.enabled,
                        onCheckedChange = { enabled ->
                            onUpdateStatusOverlay(statusCfg.copy(enabled = enabled))
                        },
                        testTag = "settings_status_overlay_switch",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Time Format",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            false to "12-Hour",
                            true to "24-Hour",
                        ).forEach { (is24h, label) ->
                            val selected = statusCfg.use24Hour == is24h
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ArcadeCyan.copy(alpha = 0.18f) else ShowroomSurfaceHigh,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) ArcadeCyan else ShowroomOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag(if (is24h) "settings_status_time_24h" else "settings_status_time_12h")
                                    .clickable {
                                        onUpdateStatusOverlay(statusCfg.copy(use24Hour = is24h))
                                    },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ArcadeCyan else ShowroomWhite,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchRow(
                        title = "Show Battery Digits",
                        subtitle = "Display exact battery percentage next to the battery icon.",
                        checked = statusCfg.showBatteryPercent,
                        onCheckedChange = { showPct ->
                            onUpdateStatusOverlay(statusCfg.copy(showBatteryPercent = showPct))
                        },
                        testTag = "settings_status_battery_percent_switch",
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusLegendChip(color = Color(0xFF4ADE80), label = "Charging")
                        StatusLegendChip(color = Color.White, label = "51–100%")
                        StatusLegendChip(color = Color(0xFFFACC15), label = "21–50%")
                        StatusLegendChip(color = Color(0xFFF87171), label = "≤ 20%")
                    }
                }

                // Home Widgets: Search Widget + Play Store / Custom App Shortcut + Android AppWidgets (near top for easy discovery)
                SettingsCard(
                    title = "Home Widgets",
                    icon = Icons.Rounded.Widgets,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = "Enable Search Widget",
                        subtitle = "Off by default. Press Y or tap Search; press B on Home to focus Home Widgets.",
                        checked = uiState.homeWidgetsEnabled,
                        onCheckedChange = onToggleHomeWidgets,
                        testTag = "settings_home_widgets_switch",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchRow(
                        title = "App Drawer Tile",
                        subtitle = "Shows an App Drawer tile in your Home grid (like an app) that opens Search. Move or customize it like any other tile.",
                        checked = uiState.appDrawerButtonConfig.enabled,
                        onCheckedChange = onToggleAppDrawerButton,
                        testTag = "settings_app_drawer_button_switch",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val inSearchCount = remember(uiState.displayTiles) {
                        uiState.displayTiles.count { it.showInSearch }
                    }
                    OutlinedButton(
                        onClick = onOpenSearchDrawerItems,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_manage_search_items_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ArcadeCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (inSearchCount > 0) {
                                "Shortcuts & Emulators in Search ($inSearchCount)"
                            } else {
                                "Shortcuts & Emulators in Search"
                            },
                            color = ArcadeCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Search Style",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val isNew = uiState.newSearchStyleEnabled
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (!isNew) ArcadeCyan else ShowroomSurfaceHigh,
                            border = BorderStroke(1.dp, if (!isNew) ArcadeCyan else ShowroomOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onToggleNewSearchStyle(false) }
                                .testTag("settings_search_style_old"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Old Search",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!isNew) ShowroomBgBottom else ShowroomWhite,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isNew) ArcadeCyan else ShowroomSurfaceHigh,
                            border = BorderStroke(1.dp, if (isNew) ArcadeCyan else ShowroomOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onToggleNewSearchStyle(true) }
                                .testTag("settings_search_style_new"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "New Search",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isNew) ShowroomBgBottom else ShowroomWhite,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchRow(
                        title = "Search on Web",
                        subtitle = "Off by default. When on, both Old Search and New Search let you search the web alongside apps.",
                        checked = uiState.webSearchEnabled,
                        onCheckedChange = onToggleWebSearch,
                        testTag = "settings_web_search_switch",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    // Green App Settings Widget toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleAppSettingsWidget(!uiState.appSettingsWidgetEnabled) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1F6E43))
                                .border(1.2.dp, Color(0xFF4ADE80), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Green App Settings Widget",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShowroomWhite,
                            )
                            Text(
                                text = "Opens this launcher's Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = uiState.appSettingsWidgetEnabled,
                            onCheckedChange = onToggleAppSettingsWidget,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ShowroomBgBottom,
                                checkedTrackColor = Color(0xFF4ADE80),
                                uncheckedThumbColor = ShowroomWhite,
                                uncheckedTrackColor = ShowroomSurfaceHigh,
                                uncheckedBorderColor = ShowroomOutline,
                            ),
                            modifier = Modifier.testTag("settings_app_settings_widget_switch"),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    // Gray Android Settings Widget toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleAndroidSettingsWidget(!uiState.androidSettingsWidgetEnabled) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4B5563))
                                .border(1.2.dp, Color(0xFF9CA3AF), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gray Android Settings Widget",
                                style = MaterialTheme.typography.titleMedium,
                                color = ShowroomWhite,
                            )
                            Text(
                                text = "Opens Android system Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = uiState.androidSettingsWidgetEnabled,
                            onCheckedChange = onToggleAndroidSettingsWidget,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ShowroomBgBottom,
                                checkedTrackColor = ArcadeCyan,
                                uncheckedThumbColor = ShowroomWhite,
                                uncheckedTrackColor = ShowroomSurfaceHigh,
                                uncheckedBorderColor = ShowroomOutline,
                            ),
                            modifier = Modifier.testTag("settings_android_settings_widget_switch"),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    // Play Store / Custom App Shortcut Button panel
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ShowroomSurfaceHigh,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (uiState.playStoreWidgetEnabled) ArcadeCyan.copy(alpha = 0.65f) else ShowroomOutline,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SwitchRow(
                                title = "Play Store / App Shortcut",
                                subtitle = "Off by default. Adds a circular shortcut icon right beside Search on Home. Defaults to Play Store, or choose any app.",
                                checked = uiState.playStoreWidgetEnabled,
                                onCheckedChange = onTogglePlayStoreWidget,
                                testTag = "settings_play_store_widget_switch",
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val customPkg = uiState.playStoreWidgetTargetPackage?.takeIf { it.isNotBlank() }
                            val customApp = remember(customPkg, uiState.installedApps) {
                                if (customPkg == null) null
                                else uiState.installedApps.firstOrNull { it.packageName == customPkg }
                            }
                            val targetLabel = if (customPkg != null) {
                                customApp?.label ?: uiState.playStoreWidgetTargetLabel ?: customPkg
                            } else {
                                "Play Store"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (customApp?.icon != null || !customApp?.cachedIconPath.isNullOrBlank()) {
                                    SmallAppIcon(
                                        drawable = customApp?.icon,
                                        cachedIconPath = customApp?.cachedIconPath,
                                        contentDescription = targetLabel,
                                        size = 36.dp,
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(ArcadeCyan.copy(alpha = 0.16f))
                                            .border(1.dp, ArcadeCyan.copy(alpha = 0.5f), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (customPkg == null) Icons.Rounded.Shop else Icons.Rounded.Apps,
                                            contentDescription = targetLabel,
                                            tint = ArcadeCyan,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (customPkg == null) "Play Store (default)" else targetLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ShowroomWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = customPkg ?: "com.android.vending",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShowroomMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val isDefaultStore = customPkg == null
                                OutlinedButton(
                                    onClick = { onSelectPlayStoreTarget(null, null) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = if (isDefaultStore) 1.5.dp else 1.dp,
                                        color = if (isDefaultStore) ArcadeCyan else ShowroomOutline,
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isDefaultStore) ArcadeCyan.copy(alpha = 0.14f) else Color.Transparent,
                                        contentColor = if (isDefaultStore) ArcadeCyan else ShowroomWhite,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("shortcut_widget_pick_play_store"),
                                ) {
                                    Icon(Icons.Rounded.Shop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play Store", maxLines = 1)
                                }
                                Button(
                                    onClick = { showShortcutTargetPicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ArcadeCyan,
                                        contentColor = ShowroomBgBottom,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("shortcut_widget_choose_app"),
                                ) {
                                    Icon(Icons.Rounded.Apps, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Choose App", maxLines = 1)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenWidgetPicker,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShowroomSurfaceHigh,
                            contentColor = ArcadeCyan,
                        ),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_add_widget_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Widget to Home")
                    }
                    if (uiState.homeWidgets.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.homeWidgets.forEach { widget ->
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = widget.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ShowroomWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${widget.widthDp}×${widget.heightDp}dp",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ShowroomMuted,
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            WidgetSizeChip("S", widget.widthDp <= 200) {
                                                onResizeWidget(widget.id, 180, 100)
                                            }
                                            WidgetSizeChip("M", widget.widthDp in 201..300) {
                                                onResizeWidget(widget.id, 260, 130)
                                            }
                                            WidgetSizeChip("L", widget.widthDp > 300) {
                                                onResizeWidget(widget.id, 360, 170)
                                            }
                                        }
                                        IconButton(
                                            onClick = { onRemoveWidget(widget.id) },
                                            modifier = Modifier.testTag("settings_remove_widget_${widget.id}"),
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove widget",
                                                tint = ArcadeDanger,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Display mode & 1-8 grid limit
                SettingsCard(
                    title = stringResource(R.string.settings_mode_section),
                    icon = Icons.Rounded.GridView,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = stringResource(R.string.settings_arcade_mode_title),
                        subtitle = if (uiState.arcadeModeEnabled) {
                            "Clean fixed Arcade rows with unlimited apps, shortcuts, and games."
                        } else {
                            stringResource(R.string.settings_non_arcade_mode_desc)
                        },
                        checked = uiState.arcadeModeEnabled,
                        onCheckedChange = onToggleArcadeMode,
                        testTag = "settings_arcade_mode_switch",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SwitchRow(
                        title = "Switch Mode",
                        subtitle = "Single-row console launcher strip with large tiles and smooth horizontal scrolling.",
                        checked = uiState.switchModeEnabled,
                        onCheckedChange = onToggleSwitchMode,
                        testTag = "settings_switch_mode_switch",
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Screen Orientation",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShowroomWhite,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when (uiState.orientationMode) {
                            OrientationMode.LANDSCAPE -> "Locked to landscape (default). Switch to Portrait or Auto Rotate anytime."
                            OrientationMode.PORTRAIT -> "Portrait mode is experimental and may be buggy."
                            OrientationMode.AUTO -> "Auto rotate enabled between landscape and portrait (portrait is experimental and may be buggy)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (uiState.orientationMode == OrientationMode.LANDSCAPE) ShowroomMuted else ArcadeCyan,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            OrientationMode.LANDSCAPE to "Landscape",
                            OrientationMode.PORTRAIT to "Portrait",
                            OrientationMode.AUTO to "Auto Rotate",
                        ).forEach { (mode, label) ->
                            val selected = uiState.orientationMode == mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ArcadeCyan else ShowroomSurfaceHigh,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) ArcadeCyan else ShowroomOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { onSelectOrientationMode(mode) }
                                    .testTag("orientation_${mode.storageValue.lowercase()}"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) ShowroomBgBottom else ShowroomWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Grid Mode (Apps Per Row): ${uiState.gridColumns}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArcadeCyan,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        (com.example.data.LauncherPrefs.MIN_GRID_COLUMNS..com.example.data.LauncherPrefs.MAX_GRID_COLUMNS).forEach { cols ->
                            val selected = cols == uiState.gridColumns
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ArcadeCyan else ShowroomSurfaceHigh,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) ArcadeCyan else ShowroomOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { onSelectGridColumns(cols) }
                                    .testTag("grid_columns_$cols"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (cols == com.example.data.LauncherPrefs.DEFAULT_GRID_COLUMNS) "$cols*" else "$cols",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) ShowroomBgBottom else ShowroomWhite,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    LabeledSlider(
                        label = "App Icon Size (All Apps)",
                        valueText = "${(uiState.iconScale * 100).roundToInt()}%",
                        value = uiState.iconScale,
                        valueRange = com.example.data.LauncherPrefs.MIN_ICON_SCALE..com.example.data.LauncherPrefs.MAX_ICON_SCALE,
                        onValueChange = onIconScaleChange,
                        testTag = "settings_icon_size_slider",
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        IconSizePresetChip("Small", 0.75f, uiState.iconScale, onIconScaleChange, Modifier.weight(1f))
                        IconSizePresetChip("Default", 1.0f, uiState.iconScale, onIconScaleChange, Modifier.weight(1f))
                        IconSizePresetChip("Large", 1.25f, uiState.iconScale, onIconScaleChange, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    SwitchRow(
                        title = "Show Labels",
                        subtitle = "Off by default. Display app, shortcut, and game names beneath each tile on Home.",
                        checked = uiState.showLabels,
                        onCheckedChange = onToggleShowLabels,
                        testTag = "settings_show_labels_switch",
                    )
                }

                // Manage apps
                SettingsCard(
                    title = stringResource(R.string.settings_apps_section),
                    icon = Icons.Rounded.Apps,
                    iconTint = ArcadeCyan,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (uiState.arcadeModeEnabled) {
                                "${uiState.savedTiles.size} items on Home (unlimited)"
                            } else {
                                stringResource(R.string.settings_apps_subtitle_all, uiState.displayTiles.size)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShowroomMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onOpenManageApps,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShowroomSurfaceHigh,
                                contentColor = ArcadeCyan,
                            ),
                            border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_manage_apps_button"),
                        ) {
                            Text(stringResource(R.string.action_add_apps))
                        }
                    }
                }

                // Customizable Glow Effect (with full disable switch, color swatches, strength & spread)
                SettingsCard(
                    title = "App Glow Effect",
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = if (uiState.glowConfig.enabled) Color(uiState.glowConfig.colorArgb) else ShowroomMuted,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                        ) {
                            SwitchRow(
                                title = "Enable Glow",
                                subtitle = if (uiState.glowConfig.enabled) "Customize color, intensity, and spread below."
                                else "Glow is turned off for a flat minimal look.",
                                checked = uiState.glowConfig.enabled,
                                onCheckedChange = { enabled ->
                                    onUpdateGlowConfig(uiState.glowConfig.copy(enabled = enabled))
                                },
                                testTag = "settings_glow_enabled_switch",
                            )
                        }
                        val previewApp = uiState.installedApps.firstOrNull()
                        ArcadeSquircleTile(
                            mediaType = TileMediaType.APP_ICON,
                            mediaPath = null,
                            appIcon = previewApp?.icon,
                            fallbackIconPath = previewApp?.cachedIconPath,
                            contentDescription = "Glow Preview",
                            glowConfig = uiState.glowConfig,
                            isFocused = false,
                            modifier = Modifier.size(60.dp),
                        )
                    }

                    if (uiState.glowConfig.enabled) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Glow Color",
                            style = MaterialTheme.typography.labelMedium,
                            color = ShowroomMuted,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GlowConfig.PRESET_COLORS.forEach { (name, argb) ->
                                val selected = uiState.glowConfig.colorArgb == argb
                                val swatchColor = Color(argb)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable {
                                            onUpdateGlowConfig(uiState.glowConfig.copy(colorArgb = argb))
                                        }
                                        .testTag("glow_color_${name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 36.dp else 30.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .then(
                                                if (selected) Modifier.border(2.5.dp, Color.White, CircleShape)
                                                else Modifier.border(1.dp, ShowroomOutline, CircleShape),
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = name,
                                                tint = ShowroomBgBottom,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        LabeledSlider(
                            label = "Intensity",
                            valueText = "${(uiState.glowConfig.strength * 100).roundToInt()}%",
                            value = uiState.glowConfig.strength,
                            valueRange = 0.2f..2.0f,
                            onValueChange = { onUpdateGlowConfig(uiState.glowConfig.copy(strength = it)) },
                            testTag = "glow_strength_slider",
                        )
                        LabeledSlider(
                            label = "Spread",
                            valueText = "${(uiState.glowConfig.spread * 100).roundToInt()}%",
                            value = uiState.glowConfig.spread,
                            valueRange = 0.5f..1.8f,
                            onValueChange = { onUpdateGlowConfig(uiState.glowConfig.copy(spread = it)) },
                            testTag = "glow_spread_slider",
                        )
                    }
                }

                // NEW: Background Music Mode (OFF by default) — MP3 or MP4
                SettingsCard(
                    title = "Background Music",
                    icon = Icons.Rounded.MusicNote,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = "Play Background Music",
                        subtitle = "Loops an MP3 or MP4 audio track while on the launcher (off by default).",
                        checked = uiState.musicConfig.enabled,
                        onCheckedChange = onToggleMusic,
                        testTag = "settings_music_switch",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { musicPicker.launch(arrayOf("audio/*", "video/mp4")) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShowroomSurfaceHigh,
                                contentColor = ArcadeCyan,
                            ),
                            border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_pick_music_button"),
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose MP3 / MP4")
                        }
                        if (!uiState.musicConfig.label.isNullOrBlank()) {
                            Text(
                                text = uiState.musicConfig.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = onClearMusic,
                                modifier = Modifier.testTag("settings_clear_music_button"),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove track", tint = ArcadeDanger)
                            }
                        }
                    }
                    if (uiState.musicConfig.enabled || !uiState.musicConfig.path.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LabeledSlider(
                            label = "Volume",
                            valueText = "${(uiState.musicConfig.volume * 100).roundToInt()}%",
                            value = uiState.musicConfig.volume,
                            valueRange = 0f..1f,
                            onValueChange = onMusicVolumeChange,
                            testTag = "music_volume_slider",
                        )
                    }
                }

                // Shortcuts: Add app shortcuts or websites directly as full squircle tiles
                SettingsCard(
                    title = "Shortcuts",
                    icon = Icons.Rounded.Shortcut,
                    iconTint = ArcadeCyan,
                ) {
                    Text(
                        text = "Add app shortcuts or websites directly to Home — they act and look just like apps, and you can pick custom icons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenShortcutPicker,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShowroomSurfaceHigh,
                            contentColor = ArcadeCyan,
                        ),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_add_shortcut_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Shortcut or Website")
                    }
                }

                // Folders: Unlimited console-style tabbed folders with game controller icons
                SettingsCard(
                    title = "Folders",
                    icon = Icons.Rounded.Folder,
                    iconTint = ArcadeCyan,
                ) {
                    val folders = uiState.folderTiles
                    Text(
                        text = "Create as many folders as you want with retro console or folder icons, pick colors, and add apps inside.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShowroomMuted,
                    )
                    if (folders.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            folders.forEach { folder ->
                                val itemCount = uiState.folderItemsById[folder.tileId]?.size ?: 0
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ShowroomSurfaceHigh,
                                    border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditFolder(folder) }
                                        .testTag("settings_folder_item_${folder.tileId}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        FolderTileGraphic(
                                            iconKey = folder.folderIcon,
                                            colorArgb = folder.folderColorArgb,
                                            modifier = Modifier.size(44.dp),
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = folder.displayName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ShowroomWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = if (itemCount == 1) "1 app" else "$itemCount apps",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ShowroomMuted,
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Edit folder",
                                            tint = ArcadeCyan,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenCreateFolder,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShowroomSurfaceHigh,
                            contentColor = ArcadeCyan,
                        ),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_add_folder_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Folder")
                    }
                }

                // Emulator Support: Add detected emulator apps & game ROM tiles
                SettingsCard(
                    title = "Emulator Support",
                    icon = Icons.Rounded.SportsEsports,
                    iconTint = ArcadeCyan,
                ) {
                    Text(
                        text = if (uiState.detectedEmulators.isNotEmpty()) {
                            "Detected ${uiState.detectedEmulators.size} emulator app(s). Add them or launch individual ROMs straight from Home."
                        } else {
                            "Add game ROMs or pick any installed emulator app to launch games straight from Home."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ShowroomMuted,
                    )
                    if (uiState.detectedEmulators.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.detectedEmulators.forEach { emu ->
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
                                        SmallAppIcon(drawable = emu.icon, cachedIconPath = emu.cachedIconPath, contentDescription = emu.label, size = 38.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = emu.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ShowroomWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = emu.packageName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ShowroomMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onAddEmulatorApp(emu) },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Add", color = ArcadeCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenAddRomDialog,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcadeCyan,
                            contentColor = ShowroomBgBottom,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_add_rom_button"),
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Game / ROM from Emulator")
                    }
                }

                // NEW: Watermark Mode (OFF by default) — Image / GIF / Video anywhere or any corner
                SettingsCard(
                    title = "Watermark Mode",
                    icon = Icons.Rounded.BrandingWatermark,
                    iconTint = ArcadeCyan,
                ) {
                    SwitchRow(
                        title = "Show Watermark",
                        subtitle = "Off by default. Place an image, GIF, or muted video in any corner or anywhere on screen.",
                        checked = uiState.watermarkConfig.enabled,
                        onCheckedChange = { enabled ->
                            onUpdateWatermark(uiState.watermarkConfig.copy(enabled = enabled))
                        },
                        testTag = "settings_watermark_switch",
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SmallPickerChip(
                            icon = Icons.Rounded.Image,
                            label = "Image",
                            onClick = { wmImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).testTag("wm_pick_image"),
                        )
                        SmallPickerChip(
                            icon = Icons.Rounded.GifBox,
                            label = "GIF",
                            onClick = { wmGifPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f).testTag("wm_pick_gif"),
                        )
                        SmallPickerChip(
                            icon = Icons.Rounded.VideoLibrary,
                            label = "Video",
                            onClick = { wmVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                            modifier = Modifier.weight(1f).testTag("wm_pick_video"),
                        )
                        if (!uiState.watermarkConfig.path.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onClearWatermark,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ArcadeDanger.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(48.dp).testTag("wm_clear_button"),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear Watermark", tint = ArcadeDanger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Corner Presets",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CornerPresetButton("Top L", 0f, 0f, uiState.watermarkConfig, onUpdateWatermark, Modifier.widthIn(min = 66.dp))
                        CornerPresetButton("Top R", 1f, 0f, uiState.watermarkConfig, onUpdateWatermark, Modifier.widthIn(min = 66.dp))
                        CornerPresetButton("Center", 0.5f, 0.5f, uiState.watermarkConfig, onUpdateWatermark, Modifier.widthIn(min = 70.dp))
                        CornerPresetButton("Bot L", 0f, 1f, uiState.watermarkConfig, onUpdateWatermark, Modifier.widthIn(min = 66.dp))
                        CornerPresetButton("Bot R", 1f, 1f, uiState.watermarkConfig, onUpdateWatermark, Modifier.widthIn(min = 66.dp))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LabeledSlider(
                        label = "Position X",
                        valueText = "${(uiState.watermarkConfig.posX * 100).roundToInt()}%",
                        value = uiState.watermarkConfig.posX,
                        valueRange = 0f..1f,
                        onValueChange = { onUpdateWatermark(uiState.watermarkConfig.copy(posX = it)) },
                        testTag = "wm_pos_x_slider",
                    )
                    LabeledSlider(
                        label = "Position Y",
                        valueText = "${(uiState.watermarkConfig.posY * 100).roundToInt()}%",
                        value = uiState.watermarkConfig.posY,
                        valueRange = 0f..1f,
                        onValueChange = { onUpdateWatermark(uiState.watermarkConfig.copy(posY = it)) },
                        testTag = "wm_pos_y_slider",
                    )
                    LabeledSlider(
                        label = "Size",
                        valueText = "${uiState.watermarkConfig.sizeDp.roundToInt()}dp",
                        value = uiState.watermarkConfig.sizeDp,
                        valueRange = 32f..180f,
                        onValueChange = { onUpdateWatermark(uiState.watermarkConfig.copy(sizeDp = it)) },
                        testTag = "wm_size_slider",
                    )
                    LabeledSlider(
                        label = "Opacity",
                        valueText = "${(uiState.watermarkConfig.alpha * 100).roundToInt()}%",
                        value = uiState.watermarkConfig.alpha,
                        valueRange = 0.15f..1f,
                        onValueChange = { onUpdateWatermark(uiState.watermarkConfig.copy(alpha = it)) },
                        testTag = "wm_alpha_slider",
                    )

                    // Watermark video loop wait (videos always loop; only watermarks are editable in Settings)
                    if (uiState.watermarkConfig.mediaType == TileMediaType.VIDEO &&
                        !uiState.watermarkConfig.path.isNullOrBlank()
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        SwitchRow(
                            title = "Wait Before Looping (Watermark)",
                            subtitle = "Videos always loop. Freeze on final frame before restarting.",
                            checked = uiState.watermarkConfig.videoWaitEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateWatermark(uiState.watermarkConfig.copy(videoWaitEnabled = enabled))
                            },
                            testTag = "wm_video_wait_switch",
                        )
                        if (uiState.watermarkConfig.videoWaitEnabled) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LabeledSlider(
                                label = "Wait Duration",
                                valueText = "${uiState.watermarkConfig.videoWaitSeconds}s",
                                value = uiState.watermarkConfig.videoWaitSeconds.toFloat(),
                                valueRange = com.example.data.LauncherPrefs.MIN_VIDEO_WAIT_SECONDS.toFloat()..com.example.data.LauncherPrefs.MAX_VIDEO_WAIT_SECONDS.toFloat(),
                                onValueChange = { v ->
                                    onUpdateWatermark(uiState.watermarkConfig.copy(videoWaitSeconds = v.roundToInt()))
                                },
                                testTag = "wm_video_wait_slider",
                            )
                        }
                    }
                }

                // Global Icon Pack Selector (System Default + installed packs)
                SettingsCard(
                    title = "Icon Pack",
                    icon = Icons.Rounded.Palette,
                    iconTint = ArcadeCyan,
                ) {
                    Text(
                        text = "Applies globally across Home and Dock. Per-app custom images or icon pack picks override this setting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconPackOptionRow(
                            label = "System Default",
                            subtitle = "Original app icons",
                            iconDrawable = null,
                            selected = uiState.globalIconPack.isNullOrBlank(),
                            onClick = { onSelectGlobalIconPack(null) },
                            testTag = "icon_pack_option_system",
                        )
                        uiState.installedIconPacks.forEach { pack ->
                            IconPackOptionRow(
                                label = pack.label,
                                subtitle = pack.packageName,
                                iconDrawable = pack.icon,
                                selected = uiState.globalIconPack == pack.packageName,
                                onClick = { onSelectGlobalIconPack(pack.packageName) },
                                testTag = "icon_pack_option_${pack.packageName}",
                            )
                        }
                        if (uiState.installedIconPacks.isEmpty()) {
                            Text(
                                text = "No third-party icon packs detected yet. Install any ADW, Nova, or Apex icon pack to use it here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomSubtle,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }

                // Custom Font Import (.ttf / .otf)
                SettingsCard(
                    title = "Custom Font",
                    icon = Icons.Rounded.FontDownload,
                    iconTint = ArcadeCyan,
                ) {
                    Text(
                        text = if (!uiState.customFontLabel.isNullOrBlank()) {
                            "Active font: ${uiState.customFontLabel}"
                        } else {
                            "Using default Arcade Desk typography. Import any .ttf or .otf font file to change the app font."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ShowroomMuted,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                fontPicker.launch(
                                    arrayOf("font/*", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream"),
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShowroomSurfaceHigh,
                                contentColor = ArcadeCyan,
                            ),
                            border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_import_font_button"),
                        ) {
                            Icon(Icons.Rounded.FontDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import Font (.ttf / .otf)")
                        }
                        if (!uiState.customFontPath.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = onResetFont,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ShowroomOutline),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("settings_reset_font_button"),
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset font", tint = ShowroomWhite, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset", color = ShowroomWhite)
                            }
                        }
                    }
                }

                // Re-run setup
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ShowroomSurface,
                    border = BorderStroke(1.dp, ShowroomOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onRerunSetup)
                        .testTag("settings_rerun_setup_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = ShowroomMuted,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_rerun_setup),
                                style = MaterialTheme.typography.titleSmall,
                                color = ShowroomWhite,
                            )
                            Text(
                                text = stringResource(R.string.settings_rerun_setup_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = ShowroomMuted,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showShortcutTargetPicker) {
        ShortcutTargetAppPickerDialog(
            installedApps = uiState.installedApps,
            selectedPackage = uiState.playStoreWidgetTargetPackage,
            onSelectPlayStore = {
                onSelectPlayStoreTarget(null, null)
                onTogglePlayStoreWidget(true)
                showShortcutTargetPicker = false
            },
            onSelectApp = { app ->
                onSelectPlayStoreTarget(app.packageName, app.label)
                onTogglePlayStoreWidget(true)
                showShortcutTargetPicker = false
            },
            onDismiss = { showShortcutTargetPicker = false },
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ShowroomWhite,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ShowroomMuted,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ShowroomBgBottom,
                checkedTrackColor = ArcadeCyan,
                uncheckedThumbColor = ShowroomWhite,
                uncheckedTrackColor = ShowroomSurfaceHigh,
                uncheckedBorderColor = ShowroomOutline,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = ShowroomMuted)
            Text(text = valueText, style = MaterialTheme.typography.labelMedium, color = ArcadeCyan)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ArcadeCyan,
                activeTrackColor = ArcadeCyan,
                inactiveTrackColor = ShowroomOutline,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SmallPickerChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ShowroomSurfaceHigh,
        border = BorderStroke(1.dp, ShowroomOutline),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(icon, contentDescription = label, tint = ArcadeCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = ShowroomWhite, maxLines = 1)
        }
    }
}

@Composable
private fun CornerPresetButton(
    label: String,
    targetX: Float,
    targetY: Float,
    current: WatermarkConfig,
    onUpdate: (WatermarkConfig) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = kotlin.math.abs(current.posX - targetX) < 0.06f && kotlin.math.abs(current.posY - targetY) < 0.06f
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ArcadeCyan.copy(alpha = 0.2f) else ShowroomSurfaceHigh,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ArcadeCyan else ShowroomOutline),
        modifier = modifier
            .height(48.dp)
            .clickable { onUpdate(current.copy(posX = targetX, posY = targetY)) },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) ArcadeCyan else ShowroomWhite,
            )
        }
    }
}

@Composable
private fun IconSizePresetChip(
    label: String,
    targetScale: Float,
    currentScale: Float,
    onSelect: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = kotlin.math.abs(currentScale - targetScale) < 0.05f
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ArcadeCyan else ShowroomSurfaceHigh,
        border = BorderStroke(1.dp, if (selected) ArcadeCyan else ShowroomOutline),
        modifier = modifier
            .height(48.dp)
            .clickable { onSelect(targetScale) }
            .testTag("icon_size_${label.lowercase()}"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ShowroomBgBottom else ShowroomWhite,
            )
        }
    }
}

@Composable
private fun WidgetSizeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ArcadeCyan else ShowroomSurface,
        border = BorderStroke(1.dp, if (selected) ArcadeCyan else ShowroomOutline),
        modifier = Modifier
            .size(48.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ShowroomBgBottom else ShowroomWhite,
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ShowroomSurface,
        border = BorderStroke(1.dp, ShowroomOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = ArcadeCyan,
                )
            }
            content()
        }
    }
}

@Composable
fun ManageAppsDialog(
    installedApps: List<InstalledApp>,
    selectedPackages: Set<String>,
    arcadeModeEnabled: Boolean,
    arcadeAppLimit: Int,
    totalSavedCount: Int,
    onToggleApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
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
                .widthIn(max = 620.dp)
                .heightIn(max = 560.dp)
                .fillMaxHeight(0.84f)
                .testTag("manage_apps_dialog"),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.action_add_apps),
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                        )
                        Text(
                            text = if (arcadeModeEnabled) {
                                "$totalSavedCount items on Home (unlimited)"
                            } else {
                                "All installed apps are visible in All Apps Mode"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ArcadeCyan,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("manage_apps_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = ShowroomWhite,
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_apps_hint), color = ShowroomSubtle) },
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

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(filtered, key = { it.packageName }) { app ->
                        val isSelected = app.packageName in selectedPackages
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) ArcadeCyan.copy(alpha = 0.12f) else ShowroomSurfaceHigh,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) ArcadeCyan.copy(alpha = 0.7f) else ShowroomOutline.copy(alpha = 0.6f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleApp(app) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SmallAppIcon(
                                    drawable = app.icon,
                                    cachedIconPath = app.cachedIconPath,
                                    contentDescription = app.label,
                                    size = 42.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ShowroomWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) ArcadeCyan else ShowroomSurface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = stringResource(R.string.cd_selected),
                                            tint = ShowroomBgBottom,
                                            modifier = Modifier.size(18.dp),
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

@Composable
private fun IconPackOptionRow(
    label: String,
    subtitle: String,
    iconDrawable: android.graphics.drawable.Drawable?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ArcadeCyan.copy(alpha = 0.14f) else ShowroomSurfaceHigh,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.7f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (iconDrawable != null) {
                SmallAppIcon(drawable = iconDrawable, contentDescription = label, size = 34.dp)
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(ArcadeCyan.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = ArcadeCyan,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = ShowroomWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ShowroomMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = ArcadeCyan,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(
    presets: List<Pair<String, Long>>,
    selectedArgb: Long,
    onSelect: (Long) -> Unit,
    tagPrefix: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.forEach { (name, argb) ->
            val selected = selectedArgb == argb
            val swatch = Color(argb)
            val isLight = (swatch.red * 0.299f + swatch.green * 0.587f + swatch.blue * 0.114f) > 0.65f
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onSelect(argb) }
                    .testTag("${tagPrefix}_${name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 36.dp else 30.dp)
                        .clip(CircleShape)
                        .background(swatch)
                        .then(
                            if (selected) Modifier.border(2.5.dp, ArcadeCyan, CircleShape)
                            else Modifier.border(1.dp, ShowroomOutline, CircleShape),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = name,
                            tint = if (isLight) ShowroomBgBottom else Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortcutTargetAppPickerDialog(
    installedApps: List<InstalledApp>,
    selectedPackage: String?,
    onSelectPlayStore: () -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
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
                .widthIn(max = 620.dp)
                .heightIn(max = 560.dp)
                .fillMaxHeight(0.84f)
                .testTag("shortcut_target_picker_dialog"),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Choose Shortcut Button App",
                            style = MaterialTheme.typography.titleLarge,
                            color = ShowroomWhite,
                        )
                        Text(
                            text = "Pick Play Store or any installed app for the top-right shortcut icon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("shortcut_target_picker_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = ShowroomWhite,
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_apps_hint), color = ShowroomSubtle) },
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

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "default_play_store") {
                        val isSelected = selectedPackage.isNullOrBlank()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) ArcadeCyan.copy(alpha = 0.14f) else ShowroomSurfaceHigh,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onSelectPlayStore)
                                .testTag("shortcut_target_option_play_store"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(ArcadeCyan.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shop,
                                        contentDescription = "Play Store",
                                        tint = ArcadeCyan,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Play Store (default)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ShowroomWhite,
                                    )
                                    Text(
                                        text = "com.android.vending",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShowroomMuted,
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = ArcadeCyan,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }

                    items(filtered, key = { it.packageName }) { app ->
                        val isSelected = selectedPackage == app.packageName
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) ArcadeCyan.copy(alpha = 0.14f) else ShowroomSurfaceHigh,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) ArcadeCyan else ShowroomOutline.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectApp(app) }
                                .testTag("shortcut_target_option_${app.packageName}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SmallAppIcon(
                                    drawable = app.icon,
                                    cachedIconPath = app.cachedIconPath,
                                    contentDescription = app.label,
                                    size = 40.dp,
                                )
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
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = ArcadeCyan,
                                        modifier = Modifier.size(22.dp),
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

@Composable
private fun StatusLegendChip(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ShowroomMuted,
            maxLines = 1,
        )
    }
}
