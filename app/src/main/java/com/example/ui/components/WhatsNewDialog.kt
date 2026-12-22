package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeSuccess
import com.example.ui.theme.ShowroomBgBottom
import com.example.ui.theme.ShowroomMuted
import com.example.ui.theme.ShowroomOutline
import com.example.ui.theme.ShowroomSurface
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite

private data class WhatsNewItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val tint: Color = ArcadeCyan,
)

private val LATEST_UPDATE_ITEMS = listOf(
    WhatsNewItem(
        icon = Icons.Rounded.TouchApp,
        title = "Tap to Focus Mode (OFF by default)",
        description = "Turn it on in Settings to make touch work like your controller. The first tap selects an app with glow, focus background video, and focus music; tap again to open.",
        tint = ArcadeCyan,
    ),
    WhatsNewItem(
        icon = Icons.Rounded.AutoAwesome,
        title = "What's New Summary (ON by default)",
        description = "Shows the newest additions and previous updates right after launching. Turn it off anytime or reopen it from Settings.",
        tint = ArcadeSuccess,
    ),
)

private val PREVIOUS_UPDATE_ITEMS = listOf(
    WhatsNewItem(
        icon = Icons.Rounded.BatteryChargingFull,
        title = "Status Overlay (OFF by default)",
        description = "Live 12h or 24h clock, Wi-Fi / Mobile Data icon switching, and dynamic color-changing battery indicator with optional percentage digits.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.Sync,
        title = "Synced Icons & Shortcuts in App Drawer",
        description = "App Drawer and Search now sync your custom tile icons, GIFs, and icon packs. You can also add shortcuts, websites, and emulator ROMs directly to Search.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.Folder,
        title = "Full-Screen Landscape Folder Editor",
        description = "Bigger, easier-to-tap multi-column folder picker that supports apps, emulators, ROMs, shortcuts, and websites.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.MusicNote,
        title = "Per-App Focus Audio & MP4 Volume",
        description = "Play music only while focused on a specific app, and enable MP4 background video audio globally or per app.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.GridView,
        title = "App Drawer Home Tile & Cached Icons",
        description = "App Drawer now appears as a movable Home grid tile opening Search, and app icons are cached locally on disk so existing icons always load reliably.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.Palette,
        title = "Press to Play Customization",
        description = "Change the Press to Play text and color, or hide it completely from Settings.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.Wallpaper,
        title = "Per-App Focus Backgrounds",
        description = "Set a custom image, color, or video background for any app when selected, reverting back to your global wallpaper when you move off it.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.DeleteOutline,
        title = "Uninstall Prompt & App Info",
        description = "Uninstalling now opens the Android uninstall dialog, and App Info opens Android's app details screen.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.SportsEsports,
        title = "Search Editing & L/R Shortcut",
        description = "Hold apps in Search or press L / R on your controller to open the same quick edit menu as on Home.",
    ),
    WhatsNewItem(
        icon = Icons.Rounded.Search,
        title = "Console Search & Quick Filters",
        description = "Full D-pad and joystick navigation inside Search with letter jump filters and optional web search.",
    ),
)

@Composable
fun WhatsNewDialog(
    onGotIt: () -> Unit,
    onDisable: () -> Unit,
) {
    Dialog(
        onDismissRequest = onGotIt,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = ShowroomSurface,
            border = BorderStroke(1.2.dp, ArcadeCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 640.dp)
                .heightIn(max = 620.dp)
                .padding(vertical = 12.dp)
                .testTag("whats_new_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(ArcadeCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "What's New",
                            tint = ArcadeCyan,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "What's New in Arcade Desk",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = ShowroomWhite,
                        )
                        Text(
                            text = "Latest features plus highlights from previous updates",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShowroomMuted,
                        )
                    }
                    IconButton(
                        onClick = onGotIt,
                        modifier = Modifier.testTag("whats_new_close_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close What's New",
                            tint = ShowroomWhite,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable list of new and previous updates
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WhatsNewSectionHeader(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "New in This Update",
                        tint = ArcadeCyan,
                    )
                    LATEST_UPDATE_ITEMS.forEach { item ->
                        WhatsNewItemRow(item = item, highlighted = true)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(color = ShowroomOutline.copy(alpha = 0.55f))
                    Spacer(modifier = Modifier.height(4.dp))

                    WhatsNewSectionHeader(
                        icon = Icons.Rounded.History,
                        title = "From Previous Updates",
                        tint = ShowroomMuted,
                    )
                    PREVIOUS_UPDATE_ITEMS.forEach { item ->
                        WhatsNewItemRow(item = item, highlighted = false)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Footer actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDisable,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ShowroomOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whats_new_disable_button"),
                    ) {
                        Text(
                            text = "Don't show again",
                            style = MaterialTheme.typography.labelLarge,
                            color = ShowroomWhite,
                            maxLines = 1,
                        )
                    }
                    Button(
                        onClick = onGotIt,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcadeCyan,
                            contentColor = ShowroomBgBottom,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("whats_new_got_it_button"),
                    ) {
                        Text(
                            text = "Got it",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatsNewSectionHeader(
    icon: ImageVector,
    title: String,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
        )
    }
}

@Composable
private fun WhatsNewItemRow(
    item: WhatsNewItem,
    highlighted: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = if (highlighted) item.tint.copy(alpha = 0.12f) else ShowroomSurfaceHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) item.tint.copy(alpha = 0.50f) else ShowroomOutline.copy(alpha = 0.55f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(item.tint.copy(alpha = if (highlighted) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.tint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ShowroomWhite,
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = ShowroomMuted,
                )
            }
        }
    }
}
