package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TileMediaType(val storageValue: String) {
    APP_ICON("APP_ICON"),
    IMAGE("IMAGE"),
    GIF("GIF"),
    VIDEO("VIDEO");

    companion object {
        fun fromStorage(value: String?): TileMediaType =
            entries.firstOrNull { it.storageValue == value } ?: APP_ICON
    }
}

enum class TileType(val storageValue: String) {
    APP("APP"),
    SHORTCUT("SHORTCUT"),
    EMULATOR("EMULATOR"),
    WEBSITE("WEBSITE"),
    FOLDER("FOLDER"),
    APP_DRAWER("APP_DRAWER");

    companion object {
        const val APP_DRAWER_PACKAGE = "internal://app_drawer"
        fun fromStorage(value: String?): TileType =
            entries.firstOrNull { it.storageValue == value } ?: APP
    }
}

enum class FolderIconKey(val storageValue: String, val label: String) {
    FOLDER("FOLDER", "Folder"),
    NES_PAD("NES_PAD", "Retro Pad"),
    N64_PAD("N64_PAD", "Trident Pad"),
    GAME_BOY("GAME_BOY", "Pocket"),
    GAMEPAD("GAMEPAD", "Classic Pad"),
    PRO_CONTROLLER("PRO_CONTROLLER", "Pro Pad"),
    WIDE_HANDHELD("WIDE_HANDHELD", "Wide Handheld"),
    DUAL_PAD("DUAL_PAD", "Dual Grip"),
    DUAL_SCREEN("DUAL_SCREEN", "Dual Screen"),
    ARCADE_STICK("ARCADE_STICK", "Arcade");

    companion object {
        fun fromStorage(value: String?): FolderIconKey =
            entries.firstOrNull { it.storageValue == value } ?: FOLDER
    }
}

object FolderColorPresets {
    const val DEFAULT_BLUE: Long = 0xFF248BFFL
    val palette: List<Pair<String, Long>> = listOf(
        "Blue" to 0xFF248BFFL,
        "Cyan" to 0xFF00B8E6L,
        "Indigo" to 0xFF536DFEL,
        "Green" to 0xFF1CC88AL,
        "Red" to 0xFFFF4D5AL,
        "Amber" to 0xFFFF9F1CL,
        "Purple" to 0xFF9B5DE5L,
        "Slate" to 0xFF2E3545L,
    )
}

@Entity(tableName = "tiles")
data class TileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val displayName: String,
    val mediaType: String = TileMediaType.APP_ICON.storageValue,
    val mediaPath: String? = null,
    val sortOrder: Int = 0,
    val isDuplicate: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    // Optional normalized free-form position (0f..1f) set in Rearrange Mode
    val freeX: Float? = null,
    val freeY: Float? = null,
    // Independent per-tile (and per-clone) video loop wait settings (OFF by default)
    val videoWaitEnabled: Boolean = false,
    val videoWaitSeconds: Int = 3,
    // Tile source metadata (apps, shortcuts, emulator apps / ROMs, websites, folders)
    val tileType: String = TileType.APP.storageValue,
    val launchIntentUri: String? = null,
    val shortcutId: String? = null,
    val romUri: String? = null,
    val emulatorPackage: String? = null,
    val iconPath: String? = null,
    // Per-app icon pack override (overrides global icon pack for this tile only)
    val iconPackPackage: String? = null,
    val iconPackDrawable: String? = null,
    // Folder appearance metadata (used when tileType == FOLDER)
    val folderIcon: String? = null,
    val folderColorArgb: Long? = null,
    // Optional per-app focus background shown when controller focuses this tile
    val focusBgMode: String? = null,
    val focusBgColorArgb: Long? = null,
    val focusBgMediaPath: String? = null,
    // Optional per-app focus MP4 video audio toggle/volume (muted by default)
    val focusBgAudioEnabled: Boolean = false,
    val focusBgAudioVolume: Float = 0.8f,
    // Optional per-app focus audio track (MP3/MP4) played only while controller focuses this app
    val focusAudioPath: String? = null,
    val focusAudioVolume: Float = 0.8f,
    // Optional flag to also display this shortcut/emulator/ROM/website inside App Drawer / Search
    val showInSearch: Boolean = false,
)

@Entity(tableName = "folder_items")
data class FolderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val folderTileId: Long,
    val itemType: String = "APP", // APP | EMULATOR | SHORTCUT | WEBSITE
    val label: String,
    val target: String, // packageName for APP/EMULATOR/SHORTCUT, URL for WEBSITE
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val launchIntentUri: String? = null,
    val shortcutId: String? = null,
    val romUri: String? = null,
    val emulatorPackage: String? = null,
    val iconPath: String? = null,
) {
    fun selectionKey(): String =
        buildSelectionKey(itemType, target, shortcutId, romUri, launchIntentUri)

    companion object {
        fun buildSelectionKey(
            itemType: String,
            target: String,
            shortcutId: String? = null,
            romUri: String? = null,
            launchIntentUri: String? = null,
        ): String = listOf(
            itemType,
            target,
            shortcutId.orEmpty(),
            romUri.orEmpty(),
            launchIntentUri.orEmpty(),
        ).joinToString("|")
    }
}

enum class DockItemType(val storageValue: String) {
    APP("APP"),
    EMULATOR("EMULATOR"),
    WEBSITE("WEBSITE");

    companion object {
        fun fromStorage(value: String?): DockItemType =
            entries.firstOrNull { it.storageValue == value } ?: APP
    }
}

@Entity(tableName = "dock_items")
data class DockItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: String = DockItemType.APP.storageValue,
    val label: String,
    val target: String, // packageName for APP/EMULATOR, URL for WEBSITE
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "home_widgets")
data class HomeWidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appWidgetId: Int,
    val providerPackage: String,
    val providerClass: String,
    val label: String,
    val widthDp: Int = 260,
    val heightDp: Int = 130,
    val freeX: Float = 0.04f,
    val freeY: Float = 0.05f,
    val createdAt: Long = System.currentTimeMillis(),
)
