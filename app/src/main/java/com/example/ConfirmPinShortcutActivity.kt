package com.example

import android.app.Activity
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.example.data.LauncherDatabase
import com.example.data.LauncherPrefs
import com.example.data.MediaStorage
import com.example.data.TileEntity
import com.example.data.TileMediaType
import com.example.data.TileType
import kotlinx.coroutines.runBlocking

/**
 * Accepts Android 8+ "Add to Home Screen" pinned shortcut requests from any app
 * or emulator (e.g., Chrome, RetroArch, PPSSPP, Dolphin, Daijisho) and saves
 * them directly as first-class Arcade Desk squircle tiles.
 */
class ConfirmPinShortcutActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            handlePinShortcut(intent)
        }
        finish()
    }

    private fun handlePinShortcut(incoming: Intent?) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || incoming == null) return
        val launcherApps = getSystemService(LauncherApps::class.java) ?: return
        val request = runCatching { launcherApps.getPinItemRequest(incoming) }.getOrNull() ?: return
        if (!request.isValid || request.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT) {
            return
        }
        val info = request.shortcutInfo ?: return
        val accepted = runCatching { request.accept() }.getOrDefault(false)
        if (!accepted) return

        val label = info.shortLabel?.toString()?.ifBlank { null }
            ?: info.longLabel?.toString()?.ifBlank { null }
            ?: info.`package`
        val pkg = info.`package`
        val shortcutId = info.id

        val mediaStorage = MediaStorage(applicationContext)
        val iconDrawable = runCatching {
            launcherApps.getShortcutIconDrawable(info, resources.displayMetrics.densityDpi)
        }.getOrNull()

        runBlocking {
            val iconPath = mediaStorage.saveDrawableAsIcon(iconDrawable)
            val dao = LauncherDatabase.getInstance(applicationContext).launcherDao()
            val prefs = LauncherPrefs(applicationContext)
            val current = dao.getAllTilesOnce()
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
            dao.insertTile(
                TileEntity(
                    packageName = pkg,
                    displayName = label,
                    mediaType = TileMediaType.APP_ICON.storageValue,
                    mediaPath = null,
                    sortOrder = nextOrder,
                    isDuplicate = false,
                    tileType = TileType.SHORTCUT.storageValue,
                    shortcutId = shortcutId,
                    iconPath = iconPath,
                ),
            )
        }

        Toast.makeText(this, "Added \"$label\" to Arcade Desk", Toast.LENGTH_SHORT).show()
    }
}
