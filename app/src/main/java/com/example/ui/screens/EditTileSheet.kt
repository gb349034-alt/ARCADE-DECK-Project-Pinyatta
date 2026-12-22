package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.material3.TextButton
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
import com.example.data.GlowConfig
import com.example.data.LauncherPrefs
import com.example.data.TileMediaType
import com.example.data.TileType
import com.example.ui.DisplayTile
import com.example.ui.components.ArcadeSquircleTile
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeDanger
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSubtle
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite
import kotlin.math.roundToInt

@Composable
fun EditTileDialog(
    tile: DisplayTile,
    isSavingMedia: Boolean,
    glowConfig: GlowConfig,
    onPickMedia: (Uri, TileMediaType) -> Unit,
    onOpenIconPackPicker: () -> Unit,
    onUpdateVideoWait: (Boolean, Int) -> Unit,
    onResetMedia: () -> Unit,
    onSaveName: (String) -> Unit,
    onDuplicate: () -> Unit,
    onRemove: () -> Unit,
    onSetFocusBgColor: (Long) -> Unit = {},
    onPickFocusBgMedia: (Uri, TileMediaType) -> Unit = { _, _ -> },
    onUpdateFocusBgAudio: (Boolean, Float) -> Unit = { _, _ -> },
    onResetFocusBg: () -> Unit = {},
    onPickFocusAudio: (Uri) -> Unit = {},
    onUpdateFocusAudioVolume: (Float) -> Unit = {},
    onClearFocusAudio: () -> Unit = {},
    canToggleShowInSearch: Boolean = false,
    onToggleShowInSearch: (Boolean) -> Unit = {},
    onDismiss: () -> Unit,
) {
    var editedName by remember(tile.uniqueKey) { mutableStateOf(tile.displayName) }
    var showImageSourceChoice by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Pickers for Image, GIF, and Video
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickMedia(uri, TileMediaType.IMAGE)
    }
    val gifPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickMedia(uri, TileMediaType.GIF)
    }
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickMedia(uri, TileMediaType.VIDEO)
    }
    val focusBgImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickFocusBgMedia(uri, TileMediaType.IMAGE)
    }
    val focusBgVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickFocusBgMedia(uri, TileMediaType.VIDEO)
    }
    val focusAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onPickFocusAudio(uri)
    }

    Dialog(
        onDismissRequest = {
            if (editedName.trim() != tile.displayName && editedName.isNotBlank()) {
                onSaveName(editedName)
            }
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.dp, ShowroomOutline),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .testTag("edit_tile_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.action_edit_info),
                    style = MaterialTheme.typography.titleLarge,
                    color = ShowroomWhite,
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Live glowing squircle preview (plays GIF/video immediately!)
                Box(contentAlignment = Alignment.Center) {
                    ArcadeSquircleTile(
                        mediaType = tile.mediaType,
                        mediaPath = tile.mediaPath,
                        appIcon = tile.appIcon,
                        contentDescription = stringResource(R.string.cd_tile_preview, tile.displayName),
                        glowConfig = glowConfig,
                        isFocused = false,
                        videoWaitEnabled = tile.videoWaitEnabled,
                        videoWaitSeconds = tile.videoWaitSeconds,
                        iconPath = tile.iconPath,
                        fallbackIconPath = if (tile.iconPackPackage.isNullOrBlank()) tile.cachedIconPath else null,
                        isWebsite = tile.tileType == TileType.WEBSITE,
                        isAppDrawer = tile.tileType == TileType.APP_DRAWER,
                        folderIcon = if (tile.tileType == TileType.FOLDER) tile.folderIcon else null,
                        folderColorArgb = tile.folderColorArgb,
                        modifier = Modifier.size(132.dp),
                    )
                    if (isSavingMedia) {
                        Box(
                            modifier = Modifier
                                .size(132.dp)
                                .background(
                                    ShowroomBgBottom.copy(alpha = 0.65f),
                                    RoundedCornerShape(26.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = ArcadeCyan)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = ArcadeCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.45f)),
                ) {
                    val mediaText = when {
                        tile.mediaType == TileMediaType.APP_ICON && !tile.iconPackPackage.isNullOrBlank() -> "Icon Pack (Custom)"
                        tile.mediaType == TileMediaType.APP_ICON -> stringResource(R.string.label_media_type_icon)
                        tile.mediaType == TileMediaType.IMAGE -> stringResource(R.string.label_media_type_image)
                        tile.mediaType == TileMediaType.GIF -> stringResource(R.string.label_media_type_gif)
                        else -> stringResource(R.string.label_media_type_video)
                    }
                    val typeTag = when {
                        !tile.romUri.isNullOrBlank() -> " · Emulator ROM"
                        tile.tileType == TileType.EMULATOR -> " · Emulator"
                        tile.tileType == TileType.WEBSITE -> " · Website"
                        tile.tileType == TileType.FOLDER -> " · Folder"
                        tile.tileType == TileType.SHORTCUT -> " · Shortcut"
                        tile.tileType == TileType.APP_DRAWER -> " · App Drawer"
                        else -> ""
                    }
                    Text(
                        text = "$mediaText$typeTag",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArcadeCyan,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Media picker buttons: Image | GIF | Video
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MediaPickerTile(
                        icon = Icons.Rounded.Image,
                        label = stringResource(R.string.media_pick_image),
                        selected = tile.mediaType == TileMediaType.IMAGE || !tile.iconPackPackage.isNullOrBlank(),
                        onClick = { showImageSourceChoice = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_image_button"),
                    )
                    MediaPickerTile(
                        icon = Icons.Rounded.GifBox,
                        label = stringResource(R.string.media_pick_gif),
                        selected = tile.mediaType == TileMediaType.GIF,
                        onClick = {
                            gifPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_gif_button"),
                    )
                    MediaPickerTile(
                        icon = Icons.Rounded.VideoLibrary,
                        label = stringResource(R.string.media_pick_video),
                        selected = tile.mediaType == TileMediaType.VIDEO,
                        onClick = {
                            videoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_video_button"),
                    )
                }

                if (tile.mediaType == TileMediaType.VIDEO) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ShowroomSurfaceHigh,
                        border = BorderStroke(1.dp, ShowroomOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateVideoWait(!tile.videoWaitEnabled, tile.videoWaitSeconds)
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Wait Before Looping",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ShowroomWhite,
                                    )
                                    Text(
                                        text = "Videos always loop. Freeze on final frame before restarting.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShowroomMuted,
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = tile.videoWaitEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateVideoWait(enabled, tile.videoWaitSeconds)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ShowroomBgBottom,
                                        checkedTrackColor = ArcadeCyan,
                                        uncheckedThumbColor = ShowroomWhite,
                                        uncheckedTrackColor = ShowroomSurface,
                                        uncheckedBorderColor = ShowroomOutline,
                                    ),
                                    modifier = Modifier.testTag("tile_video_wait_switch"),
                                )
                            }
                            if (tile.videoWaitEnabled) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Wait Duration",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ShowroomMuted,
                                    )
                                    Text(
                                        text = "${tile.videoWaitSeconds}s",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ArcadeCyan,
                                    )
                                }
                                Slider(
                                    value = tile.videoWaitSeconds.toFloat(),
                                    onValueChange = { v ->
                                        onUpdateVideoWait(true, v.roundToInt())
                                    },
                                    valueRange = LauncherPrefs.MIN_VIDEO_WAIT_SECONDS.toFloat()..LauncherPrefs.MAX_VIDEO_WAIT_SECONDS.toFloat(),
                                    colors = SliderDefaults.colors(
                                        thumbColor = ArcadeCyan,
                                        activeTrackColor = ArcadeCyan,
                                        inactiveTrackColor = ShowroomOutline,
                                    ),
                                    modifier = Modifier.testTag("tile_video_wait_slider"),
                                )
                            }
                        }
                    }
                }

                if ((tile.mediaType != TileMediaType.APP_ICON || !tile.iconPackPackage.isNullOrBlank()) && tile.tileId > 0L) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = onResetMedia,
                        modifier = Modifier.testTag("reset_media_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = ShowroomMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.media_reset_icon),
                            color = ShowroomMuted,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    label = { Text(stringResource(R.string.label_custom_name)) },
                    supportingText = {
                        Text(
                            text = stringResource(R.string.label_custom_name_hint),
                            color = ShowroomSubtle,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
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
                        .testTag("edit_tile_name_input"),
                )

                // Per-app Focus Background (shown when controller highlights this app)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ShowroomSurfaceHigh,
                    border = BorderStroke(1.dp, ShowroomOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Focus Background",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ShowroomWhite,
                                )
                                Text(
                                    text = when (tile.focusBgMode) {
                                        BackgroundMode.COLOR -> "Custom color when focused"
                                        BackgroundMode.IMAGE -> "Custom image when focused"
                                        BackgroundMode.VIDEO -> "Custom video when focused"
                                        else -> "Uses global background"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShowroomMuted,
                                )
                            }
                            if (tile.focusBgMode != null && tile.tileId > 0L) {
                                TextButton(
                                    onClick = onResetFocusBg,
                                    modifier = Modifier.testTag("edit_focus_bg_reset_button"),
                                ) {
                                    Text("Reset", color = ArcadeDanger)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BackgroundConfig.PRESET_COLORS.forEach { (name, argb) ->
                                val selected = tile.focusBgMode == BackgroundMode.COLOR && tile.focusBgColorArgb == argb
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb))
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) ArcadeCyan else ShowroomOutline,
                                            shape = CircleShape,
                                        )
                                        .clickable { onSetFocusBgColor(argb) }
                                        .testTag("edit_focus_bg_color_$name"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = name,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    focusBgImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (tile.focusBgMode == BackgroundMode.IMAGE) ArcadeCyan else ShowroomOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("edit_focus_bg_image_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = if (tile.focusBgMode == BackgroundMode.IMAGE) ArcadeCyan else ShowroomWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Image",
                                    color = if (tile.focusBgMode == BackgroundMode.IMAGE) ArcadeCyan else ShowroomWhite,
                                    maxLines = 1,
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    focusBgVideoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (tile.focusBgMode == BackgroundMode.VIDEO) ArcadeCyan else ShowroomOutline,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("edit_focus_bg_video_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = if (tile.focusBgMode == BackgroundMode.VIDEO) ArcadeCyan else ShowroomWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Video",
                                    color = if (tile.focusBgMode == BackgroundMode.VIDEO) ArcadeCyan else ShowroomWhite,
                                    maxLines = 1,
                                )
                            }
                        }
                        if (tile.focusBgMode == BackgroundMode.VIDEO) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateFocusBgAudio(!tile.focusBgAudioEnabled, tile.focusBgAudioVolume)
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = if (tile.focusBgAudioEnabled) ArcadeCyan else ShowroomMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Play MP4 Audio",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ShowroomWhite,
                                    )
                                    Text(
                                        text = "Muted by default. Plays video sound while focused.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShowroomMuted,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = tile.focusBgAudioEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateFocusBgAudio(enabled, tile.focusBgAudioVolume)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ShowroomBgBottom,
                                        checkedTrackColor = ArcadeCyan,
                                        uncheckedThumbColor = ShowroomWhite,
                                        uncheckedTrackColor = ShowroomSurface,
                                        uncheckedBorderColor = ShowroomOutline,
                                    ),
                                    modifier = Modifier.testTag("edit_focus_bg_mp4_audio_switch"),
                                )
                            }
                            if (tile.focusBgAudioEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "MP4 Volume",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ShowroomMuted,
                                    )
                                    Text(
                                        text = "${(tile.focusBgAudioVolume * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ArcadeCyan,
                                    )
                                }
                                Slider(
                                    value = tile.focusBgAudioVolume,
                                    onValueChange = { v -> onUpdateFocusBgAudio(true, v) },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = ArcadeCyan,
                                        activeTrackColor = ArcadeCyan,
                                        inactiveTrackColor = ShowroomOutline,
                                    ),
                                    modifier = Modifier.testTag("edit_focus_bg_mp4_volume_slider"),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Per-app Focus Audio (plays MP3 or MP4 audio track ONLY when controller focuses this app)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ShowroomSurfaceHigh,
                    border = BorderStroke(1.dp, ShowroomOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val hasFocusAudio = !tile.focusAudioPath.isNullOrBlank()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = if (hasFocusAudio) ArcadeCyan else ShowroomMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Focus Audio",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ShowroomWhite,
                                    )
                                    Text(
                                        text = if (hasFocusAudio) "Plays when controller selects this app" else "None · MP3 or MP4 audio",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShowroomMuted,
                                    )
                                }
                            }
                            if (hasFocusAudio && tile.tileId > 0L) {
                                TextButton(
                                    onClick = onClearFocusAudio,
                                    modifier = Modifier.testTag("edit_focus_audio_clear_button"),
                                ) {
                                    Text("Clear", color = ArcadeDanger)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                focusAudioPicker.launch(arrayOf("audio/*", "video/mp4"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (hasFocusAudio) ArcadeCyan else ShowroomOutline,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("edit_focus_audio_pick_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = if (hasFocusAudio) ArcadeCyan else ShowroomWhite,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasFocusAudio) "Change Audio / MP4" else "Pick Audio or MP4",
                                color = if (hasFocusAudio) ArcadeCyan else ShowroomWhite,
                                maxLines = 1,
                            )
                        }
                        if (hasFocusAudio) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Focus Audio Volume",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ShowroomMuted,
                                )
                                Text(
                                    text = "${(tile.focusAudioVolume * 100f).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArcadeCyan,
                                )
                            }
                            Slider(
                                value = tile.focusAudioVolume,
                                onValueChange = { v -> onUpdateFocusAudioVolume(v) },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ArcadeCyan,
                                    activeTrackColor = ArcadeCyan,
                                    inactiveTrackColor = ShowroomOutline,
                                ),
                                modifier = Modifier.testTag("edit_focus_audio_volume_slider"),
                            )
                        }
                    }
                }

                if (canToggleShowInSearch) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ShowroomSurfaceHigh,
                        border = BorderStroke(1.dp, ShowroomOutline.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show in App Drawer / Search",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ShowroomWhite,
                                )
                                Text(
                                    text = "Uses this exact same icon in App Drawer & Search.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShowroomMuted,
                                )
                            }
                            Switch(
                                checked = tile.showInSearch,
                                onCheckedChange = onToggleShowInSearch,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ShowroomBgBottom,
                                    checkedTrackColor = ArcadeCyan,
                                    uncheckedThumbColor = ShowroomMuted,
                                    uncheckedTrackColor = ShowroomSurface,
                                ),
                                modifier = Modifier.testTag("edit_show_in_search_switch"),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Duplicate + Remove actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDuplicate,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArcadeCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("edit_duplicate_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = ArcadeCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Duplicate",
                            color = ArcadeCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (tile.tileId > 0L) {
                        OutlinedButton(
                            onClick = onRemove,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ArcadeDanger.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("edit_remove_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = ArcadeDanger,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Remove",
                                color = ArcadeDanger,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (editedName.trim() != tile.displayName && editedName.isNotBlank()) {
                            onSaveName(editedName)
                        }
                        onDismiss()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArcadeCyan,
                        contentColor = ShowroomBgBottom,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("edit_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_done),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showImageSourceChoice) {
        ImageSourceChoiceDialog(
            appName = tile.displayName,
            onChooseIconPack = {
                showImageSourceChoice = false
                onOpenIconPackPicker()
            },
            onChooseGalleryImage = {
                showImageSourceChoice = false
                imagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onDismiss = { showImageSourceChoice = false },
        )
    }
}

@Composable
private fun MediaPickerTile(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) ArcadeCyan.copy(alpha = 0.16f) else ShowroomSurfaceHigh,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ArcadeCyan else ShowroomOutline,
        ),
        modifier = modifier
            .height(74.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ArcadeCyan else ShowroomWhite,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ArcadeCyan else ShowroomMuted,
                maxLines = 1,
            )
        }
    }
}
