package com.example.data

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface DuplicateResult {
    data class Success(val newTileId: Long) : DuplicateResult
    data object ArcadeLimitReached : DuplicateResult
    data object NotFound : DuplicateResult
}

class LauncherRepository(
    private val dao: LauncherDao,
    val installedAppRepository: InstalledAppRepository,
    private val mediaStorage: MediaStorage,
    val prefs: LauncherPrefs,
    val iconPackManager: IconPackManager,
) {
    private val tileWriteMutex = Mutex()
    val savedTilesFlow: Flow<List<TileEntity>> = dao.observeAllTiles()
    val folderItemsFlow: Flow<List<FolderItemEntity>> = dao.observeAllFolderItems()
    val widgetsFlow: Flow<List<HomeWidgetEntity>> = dao.observeWidgets()
    val dockItemsFlow: Flow<List<DockItemEntity>> = dao.observeDockItems()
    val setupCompleted: StateFlow<Boolean> = prefs.setupCompleted
    val arcadeModeEnabled: StateFlow<Boolean> = prefs.arcadeModeEnabled
    val arcadeAppLimit: StateFlow<Int> = prefs.arcadeAppLimit
    val gridColumns: StateFlow<Int> = prefs.gridColumns
    val iconScale: StateFlow<Float> = prefs.iconScale
    val glowConfig: StateFlow<GlowConfig> = prefs.glowConfig
    val showLabels: StateFlow<Boolean> = prefs.showLabels
    val dockEnabled: StateFlow<Boolean> = prefs.dockEnabled
    val dockLimit: StateFlow<Int> = prefs.dockLimit
    val dockStyleConfig: StateFlow<DockStyleConfig> = prefs.dockStyleConfig
    val globalIconPack: StateFlow<String?> = prefs.globalIconPack
    val customFontPath: StateFlow<String?> = prefs.customFontPath
    val customFontLabel: StateFlow<String?> = prefs.customFontLabel
    val homeWidgetsEnabled: StateFlow<Boolean> = prefs.homeWidgetsEnabled
    val playStoreWidgetEnabled: StateFlow<Boolean> = prefs.playStoreWidgetEnabled
    val playStoreWidgetTargetPackage: StateFlow<String?> = prefs.playStoreWidgetTargetPackage
    val playStoreWidgetTargetLabel: StateFlow<String?> = prefs.playStoreWidgetTargetLabel
    val appSettingsWidgetEnabled: StateFlow<Boolean> = prefs.appSettingsWidgetEnabled
    val androidSettingsWidgetEnabled: StateFlow<Boolean> = prefs.androidSettingsWidgetEnabled
    val switchModeEnabled: StateFlow<Boolean> = prefs.switchModeEnabled
    val newSearchStyleEnabled: StateFlow<Boolean> = prefs.newSearchStyleEnabled
    val webSearchEnabled: StateFlow<Boolean> = prefs.webSearchEnabled
    val orientationMode: StateFlow<OrientationMode> = prefs.orientationMode
    val backgroundConfig: StateFlow<BackgroundConfig> = prefs.backgroundConfig
    val musicConfig: StateFlow<MusicConfig> = prefs.musicConfig
    val watermarkConfig: StateFlow<WatermarkConfig> = prefs.watermarkConfig
    val pressToPlayConfig: StateFlow<PressToPlayConfig> = prefs.pressToPlayConfig
    val appDrawerButtonConfig: StateFlow<AppDrawerButtonConfig> = prefs.appDrawerButtonConfig
    val statusOverlayConfig: StateFlow<StatusOverlayConfig> = prefs.statusOverlayConfig
    val tapToFocusEnabled: StateFlow<Boolean> = prefs.tapToFocusEnabled
    val whatsNewEnabled: StateFlow<Boolean> = prefs.whatsNewEnabled
    val lastSeenWhatsNewVersion: StateFlow<Int> = prefs.lastSeenWhatsNewVersion
    val hiddenPackages: StateFlow<Set<String>> = prefs.hiddenPackages
    val ownPackageName: String
        get() = installedAppRepository.ownPackageName

    suspend fun ensureAppDrawerTile() = tileWriteMutex.withLock {
        val existing = dao.getAllTilesOnce().filter {
            TileType.fromStorage(it.tileType) == TileType.APP_DRAWER
        }
        if (existing.isNotEmpty()) {
            // Keep only one primary App Drawer tile if any accidental dupe occurred
            existing.drop(1).filter { !it.isDuplicate }.forEach { dao.deleteTileById(it.id) }
            return@withLock
        }
        val nextOrder = dao.getMaxSortOrder() + 1
        dao.insertTile(
            TileEntity(
                packageName = TileType.APP_DRAWER_PACKAGE,
                displayName = "App Drawer",
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = TileType.APP_DRAWER.storageValue,
            ),
        )
    }

    suspend fun removeAppDrawerTile() = tileWriteMutex.withLock {
        val existing = dao.getAllTilesOnce().filter {
            TileType.fromStorage(it.tileType) == TileType.APP_DRAWER
        }
        existing.forEach { tile ->
            dao.deleteTileById(tile.id)
            val oldPath = tile.mediaPath
            if (!oldPath.isNullOrBlank() && dao.countReferencesToMedia(oldPath) == 0) {
                mediaStorage.deleteMediaFile(oldPath)
            }
            val oldFocusBg = tile.focusBgMediaPath
            if (!oldFocusBg.isNullOrBlank() && dao.countReferencesToFocusBg(oldFocusBg) == 0) {
                mediaStorage.deleteBackgroundFile(oldFocusBg)
            }
            val oldFocusAudio = tile.focusAudioPath
            if (!oldFocusAudio.isNullOrBlank() && dao.countReferencesToFocusAudio(oldFocusAudio) == 0) {
                mediaStorage.deleteFocusAudioFile(oldFocusAudio)
            }
        }
    }

    fun loadCachedAppIconPaths(): Map<String, String> = installedAppRepository.loadCachedAppIconPaths()

    fun uninstallPackage(packageName: String): Boolean =
        installedAppRepository.uninstallApp(packageName)

    fun openAppInfo(packageName: String): Boolean =
        installedAppRepository.openAppInfo(packageName)

    fun queryUriDisplayName(uri: Uri): String? = mediaStorage.queryDisplayNamePublic(uri)

    // Dock CRUD
    suspend fun addDockItem(type: DockItemType, label: String, target: String): Boolean {
        val current = dao.getDockItemsOnce()
        val limit = prefs.dockLimit.value.coerceIn(LauncherPrefs.MIN_DOCK_LIMIT, LauncherPrefs.MAX_DOCK_LIMIT)
        if (current.size >= limit) return false
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        dao.insertDockItem(
            DockItemEntity(
                itemType = type.storageValue,
                label = label.trim().ifBlank { target },
                target = target.trim(),
                sortOrder = nextOrder,
            ),
        )
        return true
    }

    suspend fun removeDockItem(id: Long) {
        if (id <= 0L) return
        dao.deleteDockItemById(id)
    }

    // Per-app icon pack override (saves icon PNG locally so it stays independent for this app only)
    suspend fun applyTileIconPackOverride(
        tileId: Long,
        packageName: String,
        displayName: String,
        packPackage: String,
        drawableName: String,
        drawable: Drawable,
    ): String? {
        val savedIconPath = mediaStorage.saveDrawableAsIcon(drawable) ?: return null
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val oldMedia = persisted.mediaPath
        val oldIcon = persisted.iconPath
        dao.updateTile(
            persisted.copy(
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                iconPath = savedIconPath,
                iconPackPackage = packPackage,
                iconPackDrawable = drawableName,
            ),
        )
        if (!oldMedia.isNullOrBlank() && dao.countReferencesToMedia(oldMedia) == 0) {
            mediaStorage.deleteMediaFile(oldMedia)
        }
        if (!oldIcon.isNullOrBlank() && oldIcon != savedIconPath && dao.countReferencesToIcon(oldIcon) == 0) {
            mediaStorage.deleteIconFile(oldIcon)
        }
        return savedIconPath
    }

    // Custom font import & reset
    suspend fun importCustomFont(uri: Uri): SavedFont? {
        val saved = mediaStorage.copyFontFromUri(uri) ?: return null
        val oldPath = prefs.customFontPath.value
        prefs.setCustomFont(saved.path, saved.label)
        if (!oldPath.isNullOrBlank() && oldPath != saved.path) {
            mediaStorage.deleteFontFile(oldPath)
        }
        return saved
    }

    suspend fun clearCustomFont() {
        val oldPath = prefs.customFontPath.value
        prefs.setCustomFont(null, null)
        mediaStorage.deleteFontFile(oldPath)
    }

    // Background Wallpaper (Color / Image / Video / Reset)
    suspend fun saveBackgroundMedia(uri: Uri, hintType: TileMediaType): SavedMedia? {
        val saved = mediaStorage.copyBackgroundFromUri(uri, hintType) ?: return null
        val oldPath = prefs.backgroundConfig.value.mediaPath
        val mode = if (saved.type == TileMediaType.VIDEO) BackgroundMode.VIDEO else BackgroundMode.IMAGE
        prefs.updateBackgroundConfig(
            prefs.backgroundConfig.value.copy(
                mode = mode,
                mediaPath = saved.path,
            ),
        )
        if (!oldPath.isNullOrBlank() && oldPath != saved.path) {
            mediaStorage.deleteBackgroundFile(oldPath)
        }
        return saved
    }

    suspend fun setBackgroundColor(colorArgb: Long) {
        val oldPath = prefs.backgroundConfig.value.mediaPath
        prefs.updateBackgroundConfig(
            BackgroundConfig(
                mode = BackgroundMode.COLOR,
                colorArgb = colorArgb,
                mediaPath = null,
            ),
        )
        mediaStorage.deleteBackgroundFile(oldPath)
    }

    suspend fun resetBackground() {
        val oldPath = prefs.backgroundConfig.value.mediaPath
        prefs.updateBackgroundConfig(BackgroundConfig())
        mediaStorage.deleteBackgroundFile(oldPath)
    }

    fun setGlobalBackgroundVideoAudio(enabled: Boolean, volume: Float) {
        val current = prefs.backgroundConfig.value
        prefs.updateBackgroundConfig(
            current.copy(
                videoAudioEnabled = enabled,
                videoVolume = volume.coerceIn(0f, 1f),
            ),
        )
    }

    // Per-app Focus Background (Color / Image / Video / Reset)
    suspend fun updateTileFocusBgColor(
        tileId: Long,
        packageName: String,
        displayName: String,
        colorArgb: Long,
    ): TileEntity {
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val oldPath = persisted.focusBgMediaPath
        val updated = persisted.copy(
            focusBgMode = BackgroundMode.COLOR.storageValue,
            focusBgColorArgb = colorArgb,
            focusBgMediaPath = null,
        )
        dao.updateTile(updated)
        if (!oldPath.isNullOrBlank() && dao.countReferencesToFocusBg(oldPath) == 0) {
            mediaStorage.deleteBackgroundFile(oldPath)
        }
        return updated
    }

    suspend fun updateTileFocusBgMedia(
        tileId: Long,
        packageName: String,
        displayName: String,
        uri: Uri,
        hintType: TileMediaType,
    ): SavedMedia? {
        val saved = mediaStorage.copyBackgroundFromUri(uri, hintType) ?: return null
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val oldPath = persisted.focusBgMediaPath
        val mode = if (saved.type == TileMediaType.VIDEO) BackgroundMode.VIDEO else BackgroundMode.IMAGE
        dao.updateTile(
            persisted.copy(
                focusBgMode = mode.storageValue,
                focusBgMediaPath = saved.path,
            ),
        )
        if (!oldPath.isNullOrBlank() && oldPath != saved.path && dao.countReferencesToFocusBg(oldPath) == 0) {
            mediaStorage.deleteBackgroundFile(oldPath)
        }
        return saved
    }

    suspend fun resetTileFocusBg(tileId: Long) {
        if (tileId <= 0L) return
        val existing = dao.getTileById(tileId) ?: return
        val oldPath = existing.focusBgMediaPath
        dao.updateTile(
            existing.copy(
                focusBgMode = null,
                focusBgColorArgb = null,
                focusBgMediaPath = null,
                focusBgAudioEnabled = false,
            ),
        )
        if (!oldPath.isNullOrBlank() && dao.countReferencesToFocusBg(oldPath) == 0) {
            mediaStorage.deleteBackgroundFile(oldPath)
        }
    }

    suspend fun updateTileFocusBgAudio(
        tileId: Long,
        packageName: String,
        displayName: String,
        enabled: Boolean,
        volume: Float,
    ): TileEntity {
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val updated = persisted.copy(
            focusBgAudioEnabled = enabled,
            focusBgAudioVolume = volume.coerceIn(0f, 1f),
        )
        dao.updateTile(updated)
        return updated
    }

    // Per-app Focus Audio (plays only when controller highlights this tile on Home)
    suspend fun updateTileFocusAudio(
        tileId: Long,
        packageName: String,
        displayName: String,
        uri: Uri,
    ): SavedMusic? {
        val saved = mediaStorage.copyFocusAudioFromUri(uri) ?: return null
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val oldPath = persisted.focusAudioPath
        dao.updateTile(
            persisted.copy(
                focusAudioPath = saved.path,
            ),
        )
        if (!oldPath.isNullOrBlank() && oldPath != saved.path && dao.countReferencesToFocusAudio(oldPath) == 0) {
            mediaStorage.deleteFocusAudioFile(oldPath)
        }
        return saved
    }

    suspend fun updateTileFocusAudioVolume(
        tileId: Long,
        packageName: String,
        displayName: String,
        volume: Float,
    ): TileEntity {
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val updated = persisted.copy(
            focusAudioVolume = volume.coerceIn(0f, 1f),
        )
        dao.updateTile(updated)
        return updated
    }

    suspend fun clearTileFocusAudio(tileId: Long) {
        if (tileId <= 0L) return
        val existing = dao.getTileById(tileId) ?: return
        val oldPath = existing.focusAudioPath
        dao.updateTile(
            existing.copy(
                focusAudioPath = null,
            ),
        )
        if (!oldPath.isNullOrBlank() && dao.countReferencesToFocusAudio(oldPath) == 0) {
            mediaStorage.deleteFocusAudioFile(oldPath)
        }
    }

    // Home widgets CRUD
    suspend fun addHomeWidget(
        appWidgetId: Int,
        providerPackage: String,
        providerClass: String,
        label: String,
        widthDp: Int,
        heightDp: Int,
    ): Long {
        val existing = dao.getWidgetsOnce()
        val offsetStep = (existing.size % 4) * 0.05f
        return dao.insertWidget(
            HomeWidgetEntity(
                appWidgetId = appWidgetId,
                providerPackage = providerPackage,
                providerClass = providerClass,
                label = label,
                widthDp = widthDp.coerceIn(140, 480),
                heightDp = heightDp.coerceIn(72, 340),
                freeX = (0.04f + offsetStep).coerceIn(0f, 0.72f),
                freeY = (0.06f + offsetStep).coerceIn(0f, 0.72f),
            ),
        )
    }

    suspend fun updateWidgetPosition(id: Long, x: Float, y: Float) {
        dao.updateWidgetPosition(id, x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
    }

    suspend fun updateWidgetSize(id: Long, widthDp: Int, heightDp: Int) {
        dao.updateWidgetSize(id, widthDp.coerceIn(140, 480), heightDp.coerceIn(72, 340))
    }

    suspend fun removeHomeWidget(id: Long) {
        dao.deleteWidgetById(id)
    }

    // Shortcuts & Emulator tiles — unlimited in Arcade Mode
    suspend fun addShortcutTile(
        packageName: String,
        displayName: String,
        launchIntentUri: String? = null,
        shortcutId: String? = null,
        iconBitmap: Bitmap? = null,
        iconDrawable: Drawable? = null,
        isEmulator: Boolean = false,
        showInSearch: Boolean = false,
    ): Boolean {
        val current = dao.getAllTilesOnce()
        val iconPath = when {
            iconBitmap != null -> mediaStorage.saveBitmapAsIcon(iconBitmap)
            iconDrawable != null -> mediaStorage.saveDrawableAsIcon(iconDrawable)
            else -> null
        }
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        dao.insertTile(
            TileEntity(
                packageName = packageName,
                displayName = displayName.ifBlank { packageName },
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = if (isEmulator) TileType.EMULATOR.storageValue else TileType.SHORTCUT.storageValue,
                launchIntentUri = launchIntentUri,
                shortcutId = shortcutId,
                iconPath = iconPath,
                showInSearch = showInSearch,
            ),
        )
        return true
    }

    suspend fun addWebsiteShortcutTile(
        displayName: String,
        rawUrl: String,
        galleryImageUri: Uri? = null,
        iconPackPackage: String? = null,
        iconPackDrawable: String? = null,
        iconDrawable: Drawable? = null,
    ): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val normalizedUrl = if (trimmed.contains("://")) trimmed else "https://$trimmed"
        val current = dao.getAllTilesOnce()
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val savedMedia = if (galleryImageUri != null) {
            mediaStorage.copyMediaFromUri(galleryImageUri, TileMediaType.IMAGE)
        } else null
        val savedIconPath = if (savedMedia == null && iconDrawable != null) {
            mediaStorage.saveDrawableAsIcon(iconDrawable)
        } else null
        val cleanName = displayName.trim().ifBlank {
            normalizedUrl.removePrefix("https://").removePrefix("http://").removePrefix("www.").substringBefore('/')
                .ifBlank { normalizedUrl }
        }
        dao.insertTile(
            TileEntity(
                packageName = normalizedUrl,
                displayName = cleanName,
                mediaType = savedMedia?.type?.storageValue ?: TileMediaType.APP_ICON.storageValue,
                mediaPath = savedMedia?.path,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = TileType.WEBSITE.storageValue,
                launchIntentUri = normalizedUrl,
                iconPath = savedIconPath,
                iconPackPackage = if (savedIconPath != null) iconPackPackage else null,
                iconPackDrawable = if (savedIconPath != null) iconPackDrawable else null,
            ),
        )
        return true
    }

    // Folders CRUD — unlimited folders with apps, emulators, ROMs, shortcuts & websites
    suspend fun createFolderTile(
        name: String,
        iconKey: FolderIconKey,
        colorArgb: Long,
        initialItems: List<FolderItemEntity> = emptyList(),
    ): Long {
        val current = dao.getAllTilesOnce()
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val cleanName = name.trim().ifBlank { iconKey.label }
        val folderId = dao.insertTile(
            TileEntity(
                packageName = "folder_${System.currentTimeMillis()}",
                displayName = cleanName,
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = TileType.FOLDER.storageValue,
                folderIcon = iconKey.storageValue,
                folderColorArgb = colorArgb,
            ),
        )
        if (initialItems.isNotEmpty()) {
            val items = initialItems
                .distinctBy { it.selectionKey() }
                .mapIndexed { idx, item ->
                    item.copy(
                        id = 0,
                        folderTileId = folderId,
                        label = item.label.ifBlank { item.target },
                        sortOrder = idx,
                        createdAt = System.currentTimeMillis(),
                    )
                }
            dao.insertFolderItems(items)
        }
        return folderId
    }

    suspend fun updateFolderTile(
        folderId: Long,
        name: String,
        iconKey: FolderIconKey,
        colorArgb: Long,
        selectedItems: List<FolderItemEntity>,
    ) {
        val existing = dao.getTileById(folderId) ?: return
        dao.updateTile(
            existing.copy(
                displayName = name.trim().ifBlank { existing.displayName },
                folderIcon = iconKey.storageValue,
                folderColorArgb = colorArgb,
            ),
        )
        val currentItems = dao.getFolderItemsOnce(folderId)
        val desiredUnique = selectedItems.distinctBy { it.selectionKey() }
        val desiredKeys = desiredUnique.map { it.selectionKey() }.toSet()

        currentItems.filter { it.selectionKey() !in desiredKeys }.forEach {
            dao.deleteFolderItemById(it.id)
        }
        val existingKeys = currentItems.map { it.selectionKey() }.toSet()
        var nextOrder = (currentItems.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val newItems = desiredUnique
            .filter { it.selectionKey() !in existingKeys }
            .map { item ->
                item.copy(
                    id = 0,
                    folderTileId = folderId,
                    label = item.label.ifBlank { item.target },
                    sortOrder = nextOrder++,
                    createdAt = System.currentTimeMillis(),
                )
            }
        if (newItems.isNotEmpty()) {
            dao.insertFolderItems(newItems)
        }
    }

    suspend fun toggleAppInFolder(folderId: Long, packageName: String, label: String): Boolean {
        val current = dao.getFolderItemsOnce(folderId)
        val existing = current.firstOrNull { it.itemType == "APP" && it.target == packageName }
        return if (existing != null) {
            dao.deleteFolderItemById(existing.id)
            false
        } else {
            val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
            dao.insertFolderItem(
                FolderItemEntity(
                    folderTileId = folderId,
                    itemType = "APP",
                    label = label.ifBlank { packageName },
                    target = packageName,
                    sortOrder = nextOrder,
                ),
            )
            true
        }
    }

    suspend fun removeFolderItem(itemId: Long) {
        if (itemId <= 0L) return
        dao.deleteFolderItemById(itemId)
    }

    suspend fun addEmulatorAppTile(app: InstalledApp): Boolean {
        val current = dao.getAllTilesOnce()
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        dao.insertTile(
            TileEntity(
                packageName = app.packageName,
                displayName = app.label,
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = TileType.EMULATOR.storageValue,
                emulatorPackage = app.packageName,
            ),
        )
        return true
    }

    suspend fun addEmulatorRomTile(
        emulatorApp: InstalledApp,
        gameTitle: String,
        romUri: String,
    ): Boolean {
        val current = dao.getAllTilesOnce()
        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val cleanTitle = gameTitle.trim()
            .ifBlank { "ROM Game" }
        val iconPath = emulatorApp.icon?.let { mediaStorage.saveDrawableAsIcon(it) }
        dao.insertTile(
            TileEntity(
                packageName = emulatorApp.packageName,
                displayName = cleanTitle,
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = TileType.EMULATOR.storageValue,
                romUri = romUri,
                emulatorPackage = emulatorApp.packageName,
                iconPath = iconPath,
            ),
        )
        return true
    }

    suspend fun persistTileOrder(orderedIds: List<Long>) {
        orderedIds.forEachIndexed { index, id ->
            if (id > 0L) {
                dao.updateTileSortOrder(id, index)
            }
        }
    }

    suspend fun saveBackgroundMusic(uri: Uri): SavedMusic? {
        val saved = mediaStorage.copyMusicFromUri(uri) ?: return null
        val oldPath = prefs.musicConfig.value.path
        prefs.updateMusicConfig(
            prefs.musicConfig.value.copy(
                enabled = true,
                path = saved.path,
                label = saved.label,
            ),
        )
        if (!oldPath.isNullOrBlank() && oldPath != saved.path) {
            mediaStorage.deleteMusicFile(oldPath)
        }
        return saved
    }

    suspend fun clearBackgroundMusic() {
        val oldPath = prefs.musicConfig.value.path
        prefs.updateMusicConfig(MusicConfig(enabled = false, path = null, label = null, volume = prefs.musicConfig.value.volume))
        mediaStorage.deleteMusicFile(oldPath)
    }

    suspend fun saveWatermarkMedia(uri: Uri, hintType: TileMediaType): SavedMedia? {
        val saved = mediaStorage.copyWatermarkFromUri(uri, hintType) ?: return null
        val oldPath = prefs.watermarkConfig.value.path
        prefs.updateWatermarkConfig(
            prefs.watermarkConfig.value.copy(
                enabled = true,
                mediaType = saved.type,
                path = saved.path,
            ),
        )
        if (!oldPath.isNullOrBlank() && oldPath != saved.path) {
            mediaStorage.deleteWatermarkFile(oldPath)
        }
        return saved
    }

    suspend fun clearWatermarkMedia() {
        val oldPath = prefs.watermarkConfig.value.path
        prefs.updateWatermarkConfig(
            prefs.watermarkConfig.value.copy(
                enabled = false,
                path = null,
                mediaType = TileMediaType.IMAGE,
            ),
        )
        mediaStorage.deleteWatermarkFile(oldPath)
    }

    suspend fun getSavedTilesOnce(): List<TileEntity> = dao.getAllTilesOnce()

    /**
     * Automatically cleans up any accidentally duplicated non-duplicate primary APP tiles
     * (e.g., from rapid double-tapping Continue during Setup or earlier races).
     * Leaves intentional duplicates (isDuplicate = true), shortcuts, websites, folders, and ROMs untouched.
     */
    suspend fun deduplicatePrimaryTiles() = tileWriteMutex.withLock {
        val all = dao.getAllTilesOnce()
        val grouped = all
            .filter { !it.isDuplicate && TileType.fromStorage(it.tileType) == TileType.APP }
            .groupBy { it.packageName }

        grouped.values.forEach { rows ->
            if (rows.size <= 1) return@forEach
            val keep = rows.sortedWith(
                compareByDescending<TileEntity> { !it.mediaPath.isNullOrBlank() }
                    .thenByDescending { !it.iconPath.isNullOrBlank() }
                    .thenByDescending { !it.iconPackPackage.isNullOrBlank() }
                    .thenBy { it.sortOrder }
                    .thenBy { it.id },
            ).first()
            rows.filter { it.id != keep.id }.forEach { extra ->
                dao.deleteTileById(extra.id)
            }
        }
    }

    suspend fun completeSetup(selectedApps: List<InstalledApp>, arcadeMode: Boolean, arcadeLimit: Int) =
        tileWriteMutex.withLock {
            val clampedLimit = arcadeLimit.coerceIn(LauncherPrefs.ARCADE_MIN_TILES, LauncherPrefs.ARCADE_MAX_TILES)
            val current = dao.getAllTilesOnce()
            // Keep existing custom media only for primary APP tiles (never collide with shortcuts/folders/websites/ROMs)
            val existingByPkg = current
                .filter { !it.isDuplicate && TileType.fromStorage(it.tileType) == TileType.APP }
                .groupBy { it.packageName }
                .mapValues { (_, rows) ->
                    rows.sortedWith(
                        compareByDescending<TileEntity> { !it.mediaPath.isNullOrBlank() }
                            .thenByDescending { !it.iconPath.isNullOrBlank() }
                            .thenBy { it.sortOrder },
                    ).first()
                }
            val toKeep = selectedApps.distinctBy { it.packageName }

            val newRows = toKeep.mapIndexed { index, app ->
                val existing = existingByPkg[app.packageName]
                if (existing != null) {
                    existing.copy(
                        id = 0,
                        tileType = TileType.APP.storageValue,
                        displayName = existing.displayName.ifBlank { app.label },
                        sortOrder = index,
                        isDuplicate = false,
                    )
                } else {
                    TileEntity(
                        packageName = app.packageName,
                        displayName = app.label,
                        mediaType = TileMediaType.APP_ICON.storageValue,
                        mediaPath = null,
                        sortOrder = index,
                        isDuplicate = false,
                        tileType = TileType.APP.storageValue,
                    )
                }
            }

            val retainedPaths = newRows.mapNotNull { it.mediaPath }.toSet()
            current.mapNotNull { it.mediaPath }.forEach { path ->
                if (path !in retainedPaths) {
                    mediaStorage.deleteMediaFile(path)
                }
            }

            val finalRows = if (prefs.appDrawerButtonConfig.value.enabled) {
                newRows + TileEntity(
                    packageName = TileType.APP_DRAWER_PACKAGE,
                    displayName = "App Drawer",
                    mediaType = TileMediaType.APP_ICON.storageValue,
                    mediaPath = null,
                    sortOrder = newRows.size,
                    isDuplicate = false,
                    tileType = TileType.APP_DRAWER.storageValue,
                )
            } else {
                newRows
            }

            dao.deleteAllTiles()
            if (finalRows.isNotEmpty()) {
                dao.insertTiles(finalRows)
            }
            prefs.setArcadeAppLimit(clampedLimit)
            prefs.setArcadeModeEnabled(arcadeMode)
            prefs.setSetupCompleted(true)
        }

    suspend fun ensurePersistedTile(
        existingId: Long,
        packageName: String,
        displayName: String,
    ): TileEntity = tileWriteMutex.withLock {
        if (existingId > 0L) {
            dao.getTileById(existingId)?.let { return@withLock it }
        }
        // Prevent creating a second primary row for the same app package
        val existingPrimary = dao.getAllTilesOnce().firstOrNull {
            !it.isDuplicate &&
                it.packageName == packageName &&
                TileType.fromStorage(it.tileType) == TileType.APP
        }
        if (existingPrimary != null) return@withLock existingPrimary

        val nextOrder = dao.getMaxSortOrder() + 1
        val entity = TileEntity(
            packageName = packageName,
            displayName = displayName,
            mediaType = TileMediaType.APP_ICON.storageValue,
            mediaPath = null,
            sortOrder = nextOrder,
            isDuplicate = false,
            tileType = TileType.APP.storageValue,
        )
        val newId = dao.insertTile(entity)
        return@withLock entity.copy(id = newId)
    }

    suspend fun addAppToShowcase(app: InstalledApp): Boolean = tileWriteMutex.withLock {
        val current = dao.getAllTilesOnce()
        val alreadyExists = current.any {
            !it.isDuplicate &&
                it.packageName == app.packageName &&
                TileType.fromStorage(it.tileType) == TileType.APP
        }
        if (alreadyExists) return@withLock true

        val nextOrder = (current.maxOfOrNull { it.sortOrder } ?: -1) + 1
        dao.insertTile(
            TileEntity(
                packageName = app.packageName,
                displayName = app.label,
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                sortOrder = nextOrder,
                isDuplicate = false,
                tileType = TileType.APP.storageValue,
            ),
        )
        return@withLock true
    }

    suspend fun removeTileById(tileId: Long) {
        if (tileId <= 0L) return
        val existing = dao.getTileById(tileId) ?: return
        if (TileType.fromStorage(existing.tileType) == TileType.FOLDER) {
            dao.deleteFolderItemsByFolderId(tileId)
        }
        dao.deleteTileById(tileId)
        if (TileType.fromStorage(existing.tileType) == TileType.APP_DRAWER && !existing.isDuplicate) {
            prefs.updateAppDrawerButtonConfig(prefs.appDrawerButtonConfig.value.copy(enabled = false))
        }
        val oldPath = existing.mediaPath
        if (!oldPath.isNullOrBlank() && dao.countReferencesToMedia(oldPath) == 0) {
            mediaStorage.deleteMediaFile(oldPath)
        }
        val oldIcon = existing.iconPath
        if (!oldIcon.isNullOrBlank() && dao.countReferencesToIcon(oldIcon) == 0) {
            mediaStorage.deleteIconFile(oldIcon)
        }
        val oldFocusBg = existing.focusBgMediaPath
        if (!oldFocusBg.isNullOrBlank() && dao.countReferencesToFocusBg(oldFocusBg) == 0) {
            mediaStorage.deleteBackgroundFile(oldFocusBg)
        }
        val oldFocusAudio = existing.focusAudioPath
        if (!oldFocusAudio.isNullOrBlank() && dao.countReferencesToFocusAudio(oldFocusAudio) == 0) {
            mediaStorage.deleteFocusAudioFile(oldFocusAudio)
        }
    }

    suspend fun removePrimaryTileForPackage(packageName: String) {
        val tiles = dao.getAllTilesOnce()
        val match = tiles.firstOrNull { it.packageName == packageName && !it.isDuplicate }
            ?: tiles.firstOrNull { it.packageName == packageName }
            ?: return
        removeTileById(match.id)
    }

    suspend fun updateTileName(tileId: Long, packageName: String, fallbackName: String, newName: String) {
        val persisted = ensurePersistedTile(tileId, packageName, fallbackName)
        dao.updateTile(persisted.copy(displayName = newName.trim().ifBlank { fallbackName }))
    }

    suspend fun updateTileMedia(
        tileId: Long,
        packageName: String,
        displayName: String,
        uri: Uri,
        hintType: TileMediaType,
    ): SavedMedia? {
        val saved = mediaStorage.copyMediaFromUri(uri, hintType) ?: return null
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        val oldPath = persisted.mediaPath
        dao.updateTile(
            persisted.copy(
                mediaType = saved.type.storageValue,
                mediaPath = saved.path,
            ),
        )
        if (!oldPath.isNullOrBlank() && oldPath != saved.path && dao.countReferencesToMedia(oldPath) == 0) {
            mediaStorage.deleteMediaFile(oldPath)
        }
        return saved
    }

    suspend fun resetTileMedia(tileId: Long) {
        if (tileId <= 0L) return
        val existing = dao.getTileById(tileId) ?: return
        val oldPath = existing.mediaPath
        val clearIconOverride = !existing.iconPackPackage.isNullOrBlank()
        val oldIcon = if (clearIconOverride) existing.iconPath else null
        dao.updateTile(
            existing.copy(
                mediaType = TileMediaType.APP_ICON.storageValue,
                mediaPath = null,
                iconPath = if (clearIconOverride) null else existing.iconPath,
                iconPackPackage = null,
                iconPackDrawable = null,
            ),
        )
        if (!oldPath.isNullOrBlank() && dao.countReferencesToMedia(oldPath) == 0) {
            mediaStorage.deleteMediaFile(oldPath)
        }
        if (!oldIcon.isNullOrBlank() && dao.countReferencesToIcon(oldIcon) == 0) {
            mediaStorage.deleteIconFile(oldIcon)
        }
    }

    suspend fun duplicateTile(
        sourceId: Long,
        packageName: String,
        displayName: String,
    ): DuplicateResult {
        val current = dao.getAllTilesOnce()
        val source = if (sourceId > 0L) dao.getTileById(sourceId) else null
        // Copy media file so each duplicate owns an independent file
        val copiedMediaPath = if (source?.mediaPath != null) {
            mediaStorage.duplicateMediaFile(source.mediaPath)
        } else {
            null
        }
        val copiedIconPath = if (source?.iconPath != null) {
            mediaStorage.duplicateIconFile(source.iconPath)
        } else {
            null
        }
        val baseOrder = source?.sortOrder ?: (current.maxOfOrNull { it.sortOrder } ?: -1)
        val newTile = TileEntity(
            packageName = source?.packageName ?: packageName,
            displayName = source?.displayName ?: displayName,
            mediaType = if (copiedMediaPath != null) source?.mediaType ?: TileMediaType.APP_ICON.storageValue else TileMediaType.APP_ICON.storageValue,
            mediaPath = copiedMediaPath,
            sortOrder = baseOrder + 1,
            isDuplicate = true,
            createdAt = System.currentTimeMillis(),
            tileType = source?.tileType ?: TileType.APP.storageValue,
            launchIntentUri = source?.launchIntentUri,
            shortcutId = source?.shortcutId,
            romUri = source?.romUri,
            emulatorPackage = source?.emulatorPackage,
            iconPath = copiedIconPath,
            iconPackPackage = source?.iconPackPackage,
            iconPackDrawable = source?.iconPackDrawable,
            folderIcon = source?.folderIcon,
            folderColorArgb = source?.folderColorArgb,
            focusBgMode = source?.focusBgMode,
            focusBgColorArgb = source?.focusBgColorArgb,
            focusBgMediaPath = source?.focusBgMediaPath,
            focusBgAudioEnabled = source?.focusBgAudioEnabled ?: false,
            focusBgAudioVolume = source?.focusBgAudioVolume ?: 0.8f,
            focusAudioPath = source?.focusAudioPath,
            focusAudioVolume = source?.focusAudioVolume ?: 0.8f,
        )
        // Shift subsequent tiles cleanly if inserted between items
        current.filter { it.sortOrder > baseOrder }.forEach { item ->
            dao.updateTile(item.copy(sortOrder = item.sortOrder + 1))
        }
        val newId = dao.insertTile(newTile)
        if (source != null && TileType.fromStorage(source.tileType) == TileType.FOLDER) {
            val folderItems = dao.getFolderItemsOnce(source.id)
            if (folderItems.isNotEmpty()) {
                dao.insertFolderItems(folderItems.map { it.copy(id = 0, folderTileId = newId) })
            }
        }
        return DuplicateResult.Success(newId)
    }

    suspend fun saveTilePosition(
        tileId: Long,
        packageName: String,
        displayName: String,
        x: Float,
        y: Float,
    ) {
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        dao.updateTilePosition(
            id = persisted.id,
            x = x.coerceIn(0f, 1f),
            y = y.coerceIn(0f, 1f),
        )
    }

    suspend fun resetAllTilePositions() {
        dao.resetAllFreePositions()
    }

    suspend fun updateTileVideoWait(
        tileId: Long,
        packageName: String,
        displayName: String,
        enabled: Boolean,
        seconds: Int,
    ) {
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        dao.updateTileVideoWait(
            id = persisted.id,
            enabled = enabled,
            seconds = seconds.coerceIn(
                LauncherPrefs.MIN_VIDEO_WAIT_SECONDS,
                LauncherPrefs.MAX_VIDEO_WAIT_SECONDS,
            ),
        )
    }

    suspend fun updateTileShowInSearch(
        tileId: Long,
        packageName: String,
        displayName: String,
        showInSearch: Boolean,
    ): TileEntity {
        val persisted = ensurePersistedTile(tileId, packageName, displayName)
        dao.updateTileShowInSearch(persisted.id, showInSearch)
        return persisted.copy(showInSearch = showInSearch)
    }
}
