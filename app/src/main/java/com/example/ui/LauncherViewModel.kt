package com.example.ui

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDrawerButtonConfig
import com.example.data.AppShortcutInfo
import com.example.data.BackgroundConfig
import com.example.data.BackgroundMode
import com.example.data.DockItemEntity
import com.example.data.DockItemType
import com.example.data.DockStyleConfig
import com.example.data.DuplicateResult
import com.example.data.FolderColorPresets
import com.example.data.FolderIconKey
import com.example.data.FolderItemEntity
import com.example.data.GlowConfig
import com.example.data.HomeWidgetEntity
import com.example.data.IconPackIconEntry
import com.example.data.IconPackInfo
import com.example.data.InstalledApp
import com.example.data.LauncherPrefs
import com.example.data.LauncherRepository
import com.example.data.MusicConfig
import com.example.data.OrientationMode
import com.example.data.PressToPlayConfig
import com.example.data.ShortcutCreatorInfo
import com.example.data.StatusOverlayConfig
import com.example.data.TileEntity
import com.example.data.TileMediaType
import com.example.data.TileType
import com.example.data.WatermarkConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DisplayTile(
    val uniqueKey: String,
    val tileId: Long,
    val packageName: String,
    val displayName: String,
    val appIcon: Drawable?,
    val mediaType: TileMediaType,
    val mediaPath: String?,
    val isDuplicate: Boolean,
    val sortOrder: Int,
    val freeX: Float? = null,
    val freeY: Float? = null,
    val videoWaitEnabled: Boolean = false,
    val videoWaitSeconds: Int = 3,
    val tileType: TileType = TileType.APP,
    val launchIntentUri: String? = null,
    val shortcutId: String? = null,
    val romUri: String? = null,
    val emulatorPackage: String? = null,
    val iconPath: String? = null,
    val iconPackPackage: String? = null,
    val folderIcon: FolderIconKey = FolderIconKey.FOLDER,
    val folderColorArgb: Long = FolderColorPresets.DEFAULT_BLUE,
    val focusBgMode: BackgroundMode? = null,
    val focusBgColorArgb: Long? = null,
    val focusBgMediaPath: String? = null,
    val focusBgAudioEnabled: Boolean = false,
    val focusBgAudioVolume: Float = 0.8f,
    val focusAudioPath: String? = null,
    val focusAudioVolume: Float = 0.8f,
    val cachedIconPath: String? = null,
    val showInSearch: Boolean = false,
)

data class SearchDrawerEntry(
    val uniqueKey: String,
    val packageName: String,
    val label: String,
    val appIcon: Drawable?,
    val mediaType: TileMediaType = TileMediaType.APP_ICON,
    val mediaPath: String? = null,
    val iconPath: String? = null,
    val cachedIconPath: String? = null,
    val iconPackPackage: String? = null,
    val tileType: TileType = TileType.APP,
    val isEmulator: Boolean = false,
    val sourceTile: DisplayTile? = null,
    val installedApp: InstalledApp? = null,
)

enum class LauncherScreen {
    SETUP,
    HOME,
    SETTINGS,
}

sealed interface LauncherEvent {
    data class ShowMessage(val text: String) : LauncherEvent
    data object RequestDefaultLauncher : LauncherEvent
}

enum class HomeWidgetAction {
    PLAY_STORE,
    APP_SETTINGS,
    ANDROID_SETTINGS,
    SEARCH,
}

enum class FolderFocusTarget {
    GRID,
    EDIT,
    CLOSE,
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val setupCompleted: Boolean = false,
    val currentScreen: LauncherScreen = LauncherScreen.HOME,
    val arcadeModeEnabled: Boolean = true,
    val switchModeEnabled: Boolean = false,
    val arcadeAppLimit: Int = LauncherPrefs.ARCADE_MAX_TILES,
    val gridColumns: Int = LauncherPrefs.DEFAULT_GRID_COLUMNS,
    val iconScale: Float = LauncherPrefs.DEFAULT_ICON_SCALE,
    val glowConfig: GlowConfig = GlowConfig(),
    val showLabels: Boolean = false,
    val dockEnabled: Boolean = false,
    val dockLimit: Int = LauncherPrefs.DEFAULT_DOCK_LIMIT,
    val dockStyleConfig: DockStyleConfig = DockStyleConfig(),
    val dockItems: List<DockItemEntity> = emptyList(),
    val dockFocused: Boolean = false,
    val focusedDockIndex: Int = 0,
    val globalIconPack: String? = null,
    val installedIconPacks: List<IconPackInfo> = emptyList(),
    val customFontPath: String? = null,
    val customFontLabel: String? = null,
    val homeWidgetsEnabled: Boolean = false,
    val newSearchStyleEnabled: Boolean = false,
    val webSearchEnabled: Boolean = false,
    val orientationMode: OrientationMode = OrientationMode.LANDSCAPE,
    val playStoreWidgetEnabled: Boolean = false,
    val playStoreWidgetTargetPackage: String? = null,
    val playStoreWidgetTargetLabel: String? = null,
    val appSettingsWidgetEnabled: Boolean = false,
    val androidSettingsWidgetEnabled: Boolean = false,
    val widgetsFocused: Boolean = false,
    val focusedWidgetIndex: Int = 0,
    val backgroundConfig: BackgroundConfig = BackgroundConfig(),
    val homeWidgets: List<HomeWidgetEntity> = emptyList(),
    val musicConfig: MusicConfig = MusicConfig(),
    val watermarkConfig: WatermarkConfig = WatermarkConfig(),
    val pressToPlayConfig: PressToPlayConfig = PressToPlayConfig(),
    val appDrawerButtonConfig: AppDrawerButtonConfig = AppDrawerButtonConfig(),
    val statusOverlayConfig: StatusOverlayConfig = StatusOverlayConfig(),
    val tapToFocusEnabled: Boolean = false,
    val whatsNewEnabled: Boolean = true,
    val lastSeenWhatsNewVersion: Int = 0,
    val isDefaultLauncher: Boolean = false,
    val installedApps: List<InstalledApp> = emptyList(),
    val detectedEmulators: List<InstalledApp> = emptyList(),
    val shortcutCreators: List<ShortcutCreatorInfo> = emptyList(),
    val appShortcuts: List<AppShortcutInfo> = emptyList(),
    val savedTiles: List<TileEntity> = emptyList(),
    val displayTiles: List<DisplayTile> = emptyList(),
    val folderItemsById: Map<Long, List<FolderItemEntity>> = emptyMap(),
    val openFolderId: Long? = null,
    val folderFocusedIndex: Int = 0,
    val folderFocusTarget: FolderFocusTarget = FolderFocusTarget.GRID,
    val contextMenuTile: DisplayTile? = null,
    val editingTile: DisplayTile? = null,
    val showManageAppsSheet: Boolean = false,
    val showSearchWidget: Boolean = false,
    val rearrangeMode: Boolean = false,
    val rearrangeSelectedIndex: Int? = null,
    val controllerActive: Boolean = false,
    val focusedTileIndex: Int = 0,
    val isSavingMedia: Boolean = false,
    val isSavingExtraMedia: Boolean = false,
    val cachedIconPaths: Map<String, String> = emptyMap(),
    val searchDrawerEntries: List<SearchDrawerEntry> = emptyList(),
) {
    val folderTiles: List<DisplayTile>
        get() = displayTiles.filter { it.tileType == TileType.FOLDER }

    val openFolderTile: DisplayTile?
        get() = openFolderId?.let { id -> displayTiles.firstOrNull { it.tileId == id && it.tileType == TileType.FOLDER } }

    val effectiveBackgroundConfig: BackgroundConfig
        get() {
            if (currentScreen == LauncherScreen.HOME &&
                controllerActive &&
                !dockFocused &&
                !widgetsFocused &&
                openFolderId == null
            ) {
                val focused = displayTiles.getOrNull(focusedTileIndex)
                val mode = focused?.focusBgMode
                if (mode != null && mode != BackgroundMode.DEFAULT) {
                    return BackgroundConfig(
                        mode = mode,
                        colorArgb = focused.focusBgColorArgb ?: backgroundConfig.colorArgb,
                        mediaPath = focused.focusBgMediaPath,
                        videoAudioEnabled = focused.focusBgAudioEnabled,
                        videoVolume = focused.focusBgAudioVolume,
                    )
                }
            }
            return backgroundConfig
        }

    val effectiveFocusAudioConfig: MusicConfig
        get() {
            if (currentScreen == LauncherScreen.HOME &&
                controllerActive &&
                !dockFocused &&
                !widgetsFocused &&
                openFolderId == null &&
                !rearrangeMode &&
                !showSearchWidget &&
                contextMenuTile == null &&
                editingTile == null &&
                !showManageAppsSheet
            ) {
                val focused = displayTiles.getOrNull(focusedTileIndex)
                val path = focused?.focusAudioPath
                if (!path.isNullOrBlank()) {
                    return MusicConfig(
                        enabled = true,
                        path = path,
                        label = focused.displayName,
                        volume = focused.focusAudioVolume.coerceIn(0f, 1f),
                    )
                }
            }
            return MusicConfig(enabled = false)
        }

    val shouldMuteGlobalMusic: Boolean
        get() = effectiveFocusAudioConfig.enabled ||
            (currentScreen == LauncherScreen.HOME && effectiveBackgroundConfig.effectiveVideoVolume > 0f) ||
            (currentScreen == LauncherScreen.SETTINGS && backgroundConfig.effectiveVideoVolume > 0f)

    val visibleWidgetActions: List<HomeWidgetAction>
        get() = buildList {
            if (playStoreWidgetEnabled) add(HomeWidgetAction.PLAY_STORE)
            if (appSettingsWidgetEnabled) add(HomeWidgetAction.APP_SETTINGS)
            if (androidSettingsWidgetEnabled) add(HomeWidgetAction.ANDROID_SETTINGS)
            if (homeWidgetsEnabled) add(HomeWidgetAction.SEARCH)
        }
}

class LauncherViewModel(
    private val repository: LauncherRepository,
) : ViewModel() {

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _cachedIconPaths = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _installedIconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())
    private val _iconPackRevision = MutableStateFlow(0)
    private val _shortcutCreators = MutableStateFlow<List<ShortcutCreatorInfo>>(emptyList())
    private val _appShortcuts = MutableStateFlow<List<AppShortcutInfo>>(emptyList())
    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LauncherEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    @Volatile
    var activeGridColumns: Int = 4

    @Volatile
    var activeFolderColumns: Int = 4

    private var isCompletingSetup: Boolean = false

    init {
        viewModelScope.launch {
            val initialCache = withContext(Dispatchers.IO) { repository.loadCachedAppIconPaths() }
            if (initialCache.isNotEmpty()) {
                _cachedIconPaths.value = initialCache
                _uiState.update { it.copy(cachedIconPaths = initialCache) }
            }
        }
        viewModelScope.launch {
            repository.deduplicatePrimaryTiles()
            if (repository.appDrawerButtonConfig.value.enabled) {
                repository.ensureAppDrawerTile()
            }
        }
        refreshInstalledApps()
        refreshIconPacks()
        refreshDefaultLauncherStatus()

        // Preload active global icon pack appfilter on background thread
        viewModelScope.launch {
            val pack = repository.globalIconPack.value
            if (!pack.isNullOrBlank()) {
                repository.iconPackManager.preloadAppFilter(pack)
                _iconPackRevision.update { it + 1 }
            }
        }

        viewModelScope.launch {
            val basePrefs = combine(
                repository.arcadeModeEnabled,
                repository.arcadeAppLimit,
                repository.gridColumns,
                repository.setupCompleted,
                repository.glowConfig,
            ) { arcadeMode, arcadeLimit, gridCols, setupDone, glow ->
                BasePrefs(arcadeMode, arcadeLimit, gridCols, setupDone, glow)
            }

            val extraPrefs = combine(
                repository.homeWidgetsEnabled,
                repository.showLabels,
                repository.musicConfig,
                repository.watermarkConfig,
                repository.widgetsFlow,
            ) { searchWidgetOn, showLabels, music, watermark, widgets ->
                ExtraPrefs(searchWidgetOn, showLabels, music, watermark, widgets)
            }

            val dockPrefs = combine(
                repository.dockEnabled,
                repository.dockLimit,
                repository.dockItemsFlow,
                repository.globalIconPack,
                _iconPackRevision,
            ) { dockEnabled, dockLimit, dockItems, globalIconPack, packRev ->
                DockPrefs(dockEnabled, dockLimit, dockItems, globalIconPack, packRev)
            }

            val stylePrefs = combine(
                repository.iconScale,
                repository.customFontPath,
                repository.customFontLabel,
                _installedIconPacks,
                repository.dockStyleConfig,
            ) { iconScale, fontPath, fontLabel, iconPacks, dockStyle ->
                StylePrefs(iconScale, fontPath, fontLabel, iconPacks, dockStyle)
            }

            val modeAndSearchPrefs = combine(
                repository.appSettingsWidgetEnabled,
                repository.androidSettingsWidgetEnabled,
                repository.switchModeEnabled,
                repository.newSearchStyleEnabled,
                combine(
                    repository.webSearchEnabled,
                    repository.orientationMode,
                    repository.hiddenPackages,
                    repository.pressToPlayConfig,
                    repository.appDrawerButtonConfig,
                ) { webOn, orient, hidden, ptp, drawerBtn ->
                    SearchTailPrefs(webOn, orient, hidden, ptp, drawerBtn)
                },
            ) { appSettingsOn, androidSettingsOn, switchOn, newSearchOn, tail ->
                ModeAndSearchPrefs(
                    appSettingsOn = appSettingsOn,
                    androidSettingsOn = androidSettingsOn,
                    switchModeOn = switchOn,
                    newSearchOn = newSearchOn,
                    webSearchOn = tail.webSearchOn,
                    orientationMode = tail.orientationMode,
                    hiddenPackages = tail.hiddenPackages,
                    pressToPlayConfig = tail.pressToPlayConfig,
                    appDrawerButtonConfig = tail.appDrawerButtonConfig,
                )
            }

            val extraWidgetPrefs = combine(
                repository.playStoreWidgetEnabled,
                repository.playStoreWidgetTargetPackage,
                repository.playStoreWidgetTargetLabel,
                repository.backgroundConfig,
                modeAndSearchPrefs,
            ) { playStoreOn, targetPkg, targetLabel, bgConfig, modeAndSearch ->
                ExtraWidgetPrefs(
                    playStoreWidgetEnabled = playStoreOn,
                    targetPackage = targetPkg,
                    targetLabel = targetLabel,
                    backgroundConfig = bgConfig,
                    appSettingsWidgetEnabled = modeAndSearch.appSettingsOn,
                    androidSettingsWidgetEnabled = modeAndSearch.androidSettingsOn,
                    switchModeEnabled = modeAndSearch.switchModeOn,
                    newSearchStyleEnabled = modeAndSearch.newSearchOn,
                    webSearchEnabled = modeAndSearch.webSearchOn,
                    orientationMode = modeAndSearch.orientationMode,
                    hiddenPackages = modeAndSearch.hiddenPackages,
                    pressToPlayConfig = modeAndSearch.pressToPlayConfig,
                    appDrawerButtonConfig = modeAndSearch.appDrawerButtonConfig,
                )
            }

            val releasePrefs = combine(
                repository.statusOverlayConfig,
                repository.tapToFocusEnabled,
                repository.whatsNewEnabled,
                repository.lastSeenWhatsNewVersion,
            ) { statusOverlay, tapToFocus, whatsNewOn, lastSeenVersion ->
                ReleasePrefs(statusOverlay, tapToFocus, whatsNewOn, lastSeenVersion)
            }

            val dockAndStyle = combine(
                dockPrefs,
                stylePrefs,
                extraWidgetPrefs,
                repository.folderItemsFlow,
                releasePrefs,
            ) { dock, style, extraWidget, folderItems, release ->
                DockStyleAndFolders(dock, style, extraWidget, folderItems, release)
            }

            combine(
                repository.savedTilesFlow,
                _installedApps,
                basePrefs,
                extraPrefs,
                dockAndStyle,
            ) { saved, installed, base, extra, (dock, style, extraWidget, folderItems, release) ->
                val installedMap = installed.associateBy { it.packageName }
                val cachedPaths = _cachedIconPaths.value
                val display = buildDisplayTiles(
                    saved = saved,
                    installed = installed,
                    installedMap = installedMap,
                    cachedIconPaths = cachedPaths,
                    arcadeMode = base.arcadeMode,
                    globalIconPack = dock.globalIconPack,
                    hiddenPackages = extraWidget.hiddenPackages,
                )
                val searchEntries = buildSearchDrawerEntries(
                    saved = saved,
                    displayTiles = display,
                    installed = installed,
                    cachedIconPaths = cachedPaths,
                    globalIconPack = dock.globalIconPack,
                )
                CombinedData(
                    saved = saved,
                    installed = installed,
                    display = display,
                    searchEntries = searchEntries,
                    folderItems = folderItems,
                    base = base,
                    extra = extra,
                    dock = dock,
                    style = style,
                    extraWidget = extraWidget,
                    release = release,
                )
            }.collect { data ->
                val emulators = data.installed.filter { it.isEmulator }
                _uiState.update { state ->
                    val nextScreen = if (!data.base.setupCompleted) {
                        LauncherScreen.SETUP
                    } else {
                        state.currentScreen
                    }
                    val updatedEditing = state.editingTile?.let { editing ->
                        data.display.firstOrNull {
                            (editing.tileId > 0L && it.tileId == editing.tileId) ||
                                it.uniqueKey == editing.uniqueKey
                        } ?: editing
                    }
                    val clampedFocus = if (data.display.isEmpty()) {
                        0
                    } else {
                        state.focusedTileIndex.coerceIn(0, data.display.lastIndex)
                    }
                    val visibleDock = data.dock.items.take(data.dock.limit)
                    val stillDockFocused = state.dockFocused && data.dock.enabled && visibleDock.isNotEmpty()
                    val clampedDockFocus = if (visibleDock.isEmpty()) {
                        0
                    } else {
                        state.focusedDockIndex.coerceIn(0, visibleDock.lastIndex)
                    }
                    val visibleWidgetsCount = listOf(
                        data.extraWidget.playStoreWidgetEnabled,
                        data.extraWidget.appSettingsWidgetEnabled,
                        data.extraWidget.androidSettingsWidgetEnabled,
                        data.extra.widgetsEnabled,
                    ).count { it }
                    val stillWidgetsFocused = state.widgetsFocused && visibleWidgetsCount > 0
                    val clampedWidgetFocus = if (visibleWidgetsCount == 0) {
                        0
                    } else {
                        state.focusedWidgetIndex.coerceIn(0, visibleWidgetsCount - 1)
                    }
                    state.copy(
                        isLoading = false,
                        setupCompleted = data.base.setupCompleted,
                        currentScreen = nextScreen,
                        arcadeModeEnabled = data.base.arcadeMode,
                        switchModeEnabled = data.extraWidget.switchModeEnabled,
                        arcadeAppLimit = data.base.arcadeLimit,
                        gridColumns = data.base.gridColumns,
                        iconScale = data.style.iconScale,
                        glowConfig = data.base.glow,
                        showLabels = data.extra.showLabels,
                        dockEnabled = data.dock.enabled,
                        dockLimit = data.dock.limit,
                        dockStyleConfig = data.style.dockStyle,
                        dockItems = data.dock.items,
                        dockFocused = stillDockFocused,
                        focusedDockIndex = clampedDockFocus,
                        globalIconPack = data.dock.globalIconPack,
                        installedIconPacks = data.style.iconPacks,
                        customFontPath = data.style.fontPath,
                        customFontLabel = data.style.fontLabel,
                        homeWidgetsEnabled = data.extra.widgetsEnabled,
                        newSearchStyleEnabled = data.extraWidget.newSearchStyleEnabled,
                        webSearchEnabled = data.extraWidget.webSearchEnabled,
                        orientationMode = data.extraWidget.orientationMode,
                        playStoreWidgetEnabled = data.extraWidget.playStoreWidgetEnabled,
                        playStoreWidgetTargetPackage = data.extraWidget.targetPackage,
                        playStoreWidgetTargetLabel = data.extraWidget.targetLabel,
                        appSettingsWidgetEnabled = data.extraWidget.appSettingsWidgetEnabled,
                        androidSettingsWidgetEnabled = data.extraWidget.androidSettingsWidgetEnabled,
                        widgetsFocused = stillWidgetsFocused,
                        focusedWidgetIndex = clampedWidgetFocus,
                        backgroundConfig = data.extraWidget.backgroundConfig,
                        homeWidgets = data.extra.widgets,
                        musicConfig = data.extra.music,
                        watermarkConfig = data.extra.watermark,
                        pressToPlayConfig = data.extraWidget.pressToPlayConfig,
                        appDrawerButtonConfig = data.extraWidget.appDrawerButtonConfig,
                        statusOverlayConfig = data.release.statusOverlay,
                        tapToFocusEnabled = data.release.tapToFocusEnabled,
                        whatsNewEnabled = data.release.whatsNewEnabled,
                        lastSeenWhatsNewVersion = data.release.lastSeenWhatsNewVersion,
                        installedApps = data.installed,
                        detectedEmulators = emulators,
                        savedTiles = data.saved,
                        displayTiles = data.display,
                        folderItemsById = data.folderItems.groupBy { it.folderTileId },
                        openFolderId = state.openFolderId?.takeIf { id ->
                            data.display.any { it.tileId == id && it.tileType == TileType.FOLDER }
                        },
                        folderFocusedIndex = state.openFolderId?.let { id ->
                            val itemsInFolder = data.folderItems.filter { it.folderTileId == id }
                            if (itemsInFolder.isEmpty()) 0 else state.folderFocusedIndex.coerceIn(0, itemsInFolder.lastIndex)
                        } ?: 0,
                        editingTile = updatedEditing,
                        focusedTileIndex = clampedFocus,
                        showSearchWidget = state.showSearchWidget &&
                            (data.extra.widgetsEnabled || data.extraWidget.appDrawerButtonConfig.enabled),
                        cachedIconPaths = _cachedIconPaths.value,
                        searchDrawerEntries = data.searchEntries,
                    )
                }
            }
        }
    }

    private data class BasePrefs(
        val arcadeMode: Boolean,
        val arcadeLimit: Int,
        val gridColumns: Int,
        val setupCompleted: Boolean,
        val glow: GlowConfig,
    )

    private data class ExtraPrefs(
        val widgetsEnabled: Boolean,
        val showLabels: Boolean,
        val music: MusicConfig,
        val watermark: WatermarkConfig,
        val widgets: List<HomeWidgetEntity>,
    )

    private data class DockPrefs(
        val enabled: Boolean,
        val limit: Int,
        val items: List<DockItemEntity>,
        val globalIconPack: String?,
        val packRevision: Int,
    )

    private data class StylePrefs(
        val iconScale: Float,
        val fontPath: String?,
        val fontLabel: String?,
        val iconPacks: List<IconPackInfo>,
        val dockStyle: DockStyleConfig,
    )

    private data class SearchTailPrefs(
        val webSearchOn: Boolean,
        val orientationMode: OrientationMode,
        val hiddenPackages: Set<String>,
        val pressToPlayConfig: PressToPlayConfig,
        val appDrawerButtonConfig: AppDrawerButtonConfig,
    )

    private data class ModeAndSearchPrefs(
        val appSettingsOn: Boolean,
        val androidSettingsOn: Boolean,
        val switchModeOn: Boolean,
        val newSearchOn: Boolean,
        val webSearchOn: Boolean,
        val orientationMode: OrientationMode,
        val hiddenPackages: Set<String>,
        val pressToPlayConfig: PressToPlayConfig,
        val appDrawerButtonConfig: AppDrawerButtonConfig,
    )

    private data class ExtraWidgetPrefs(
        val playStoreWidgetEnabled: Boolean,
        val targetPackage: String?,
        val targetLabel: String?,
        val backgroundConfig: BackgroundConfig,
        val appSettingsWidgetEnabled: Boolean,
        val androidSettingsWidgetEnabled: Boolean,
        val switchModeEnabled: Boolean,
        val newSearchStyleEnabled: Boolean,
        val webSearchEnabled: Boolean,
        val orientationMode: OrientationMode,
        val hiddenPackages: Set<String>,
        val pressToPlayConfig: PressToPlayConfig,
        val appDrawerButtonConfig: AppDrawerButtonConfig,
    )

    private data class ReleasePrefs(
        val statusOverlay: StatusOverlayConfig,
        val tapToFocusEnabled: Boolean,
        val whatsNewEnabled: Boolean,
        val lastSeenWhatsNewVersion: Int,
    )

    private data class DockStyleAndFolders(
        val dock: DockPrefs,
        val style: StylePrefs,
        val extraWidget: ExtraWidgetPrefs,
        val folderItems: List<FolderItemEntity>,
        val release: ReleasePrefs,
    )

    private data class CombinedData(
        val saved: List<TileEntity>,
        val installed: List<InstalledApp>,
        val display: List<DisplayTile>,
        val searchEntries: List<SearchDrawerEntry>,
        val folderItems: List<FolderItemEntity>,
        val base: BasePrefs,
        val extra: ExtraPrefs,
        val dock: DockPrefs,
        val style: StylePrefs,
        val extraWidget: ExtraWidgetPrefs,
        val release: ReleasePrefs,
    )

    private fun resolveTileIcon(
        packageName: String,
        fallbackIcon: Drawable?,
        hasCustomIconPath: Boolean,
        hasPerAppPackOverride: Boolean,
        globalIconPack: String?,
    ): Drawable? {
        if (hasPerAppPackOverride || hasCustomIconPath || globalIconPack.isNullOrBlank()) {
            return fallbackIcon
        }
        return repository.iconPackManager.resolveIconForPackage(globalIconPack, packageName)
            ?: fallbackIcon
    }

    private fun entityToDisplayTile(
        entity: TileEntity,
        app: InstalledApp?,
        cachedIconPath: String?,
        overrideOrder: Int = entity.sortOrder,
        globalIconPack: String? = null,
    ): DisplayTile {
        val mediaType = TileMediaType.fromStorage(entity.mediaType)
        val hasCustomIconPath = !entity.iconPath.isNullOrBlank()
        val hasPerAppOverride = !entity.iconPackPackage.isNullOrBlank()
        val resolvedDrawable = if (mediaType == TileMediaType.APP_ICON) {
            resolveTileIcon(
                packageName = entity.packageName,
                fallbackIcon = app?.icon,
                hasCustomIconPath = hasCustomIconPath,
                hasPerAppPackOverride = hasPerAppOverride,
                globalIconPack = globalIconPack,
            )
        } else {
            app?.icon
        }
        return DisplayTile(
            uniqueKey = "tile_${entity.id}",
            tileId = entity.id,
            packageName = entity.packageName,
            displayName = entity.displayName.ifBlank { app?.label ?: entity.packageName },
            appIcon = resolvedDrawable,
            mediaType = mediaType,
            mediaPath = entity.mediaPath,
            isDuplicate = entity.isDuplicate,
            sortOrder = overrideOrder,
            freeX = entity.freeX,
            freeY = entity.freeY,
            videoWaitEnabled = entity.videoWaitEnabled,
            videoWaitSeconds = entity.videoWaitSeconds,
            tileType = TileType.fromStorage(entity.tileType),
            launchIntentUri = entity.launchIntentUri,
            shortcutId = entity.shortcutId,
            romUri = entity.romUri,
            emulatorPackage = entity.emulatorPackage,
            iconPath = entity.iconPath,
            iconPackPackage = entity.iconPackPackage,
            folderIcon = FolderIconKey.fromStorage(entity.folderIcon),
            folderColorArgb = entity.folderColorArgb ?: FolderColorPresets.DEFAULT_BLUE,
            focusBgMode = entity.focusBgMode?.let { BackgroundMode.fromStorage(it) }
                ?.takeIf { it != BackgroundMode.DEFAULT },
            focusBgColorArgb = entity.focusBgColorArgb,
            focusBgMediaPath = entity.focusBgMediaPath,
            focusBgAudioEnabled = entity.focusBgAudioEnabled,
            focusBgAudioVolume = entity.focusBgAudioVolume,
            focusAudioPath = entity.focusAudioPath,
            focusAudioVolume = entity.focusAudioVolume,
            cachedIconPath = cachedIconPath,
            showInSearch = entity.showInSearch,
        )
    }

    private fun buildSearchDrawerEntries(
        saved: List<TileEntity>,
        displayTiles: List<DisplayTile>,
        installed: List<InstalledApp>,
        cachedIconPaths: Map<String, String>,
        globalIconPack: String?,
    ): List<SearchDrawerEntry> {
        val installedMap = installed.associateBy { it.packageName }
        // Build lookup of every saved DisplayTile by tileId for synced custom media/icons
        val displayById = displayTiles.filter { it.tileId > 0L }.associateBy { it.tileId }

        fun isPrimaryInstalledTile(entity: TileEntity): Boolean {
            val type = TileType.fromStorage(entity.tileType)
            return !entity.isDuplicate && (
                type == TileType.APP ||
                    (type == TileType.EMULATOR && entity.romUri.isNullOrBlank() && entity.launchIntentUri.isNullOrBlank() && entity.shortcutId.isNullOrBlank())
                )
        }

        // Map packageName -> primary saved tile so App Drawer syncs custom icons, GIF/image art, and icon pack overrides
        val primaryTileByPkg = saved
            .filter { isPrimaryInstalledTile(it) }
            .groupBy { it.packageName }
            .mapValues { (_, rows) ->
                rows.sortedWith(
                    compareByDescending<TileEntity> { !it.mediaPath.isNullOrBlank() }
                        .thenByDescending { !it.iconPath.isNullOrBlank() }
                        .thenByDescending { !it.iconPackPackage.isNullOrBlank() }
                        .thenBy { it.sortOrder },
                ).first()
            }

        val entries = mutableListOf<SearchDrawerEntry>()
        val addedKeys = mutableSetOf<String>()

        // 1. All installed apps & emulator apps — synced with any Home tile icon/media/pack override
        installed.forEach { app ->
            val primaryEntity = primaryTileByPkg[app.packageName]
            val primaryDisplay = primaryEntity?.let { displayById[it.id] }
                ?: primaryEntity?.let { entityToDisplayTile(it, app, app.cachedIconPath ?: cachedIconPaths[app.packageName], globalIconPack = globalIconPack) }
            val resolvedMediaType = primaryDisplay?.mediaType ?: TileMediaType.APP_ICON
            val resolvedMediaPath = primaryDisplay?.mediaPath
            val resolvedIconPath = primaryDisplay?.iconPath
            val resolvedPackPkg = primaryDisplay?.iconPackPackage
            val resolvedDrawable = if (resolvedMediaType == TileMediaType.APP_ICON) {
                resolveTileIcon(
                    packageName = app.packageName,
                    fallbackIcon = primaryDisplay?.appIcon ?: app.icon,
                    hasCustomIconPath = !resolvedIconPath.isNullOrBlank(),
                    hasPerAppPackOverride = !resolvedPackPkg.isNullOrBlank(),
                    globalIconPack = globalIconPack,
                )
            } else {
                app.icon
            }
            val key = "app_${app.packageName}"
            if (addedKeys.add(key)) {
                entries += SearchDrawerEntry(
                    uniqueKey = key,
                    packageName = app.packageName,
                    label = primaryDisplay?.displayName?.ifBlank { app.label } ?: app.label,
                    appIcon = resolvedDrawable,
                    mediaType = resolvedMediaType,
                    mediaPath = resolvedMediaPath,
                    iconPath = resolvedIconPath,
                    cachedIconPath = app.cachedIconPath ?: cachedIconPaths[app.packageName],
                    iconPackPackage = resolvedPackPkg,
                    tileType = if (app.isEmulator) TileType.EMULATOR else TileType.APP,
                    isEmulator = app.isEmulator,
                    sourceTile = primaryDisplay,
                    installedApp = app,
                )
            }
        }

        // 2. Saved shortcuts, website shortcuts, emulator ROMs, emulator shortcuts, and duplicates flagged showInSearch = true
        saved.filter { it.showInSearch && !isPrimaryInstalledTile(it) }.forEach { entity ->
            val type = TileType.fromStorage(entity.tileType)
            if (type == TileType.FOLDER || type == TileType.APP_DRAWER) return@forEach
            val iconPkg = entity.emulatorPackage ?: entity.packageName
            val app = installedMap[iconPkg] ?: installedMap[entity.packageName]
            val cached = app?.cachedIconPath ?: cachedIconPaths[iconPkg] ?: cachedIconPaths[entity.packageName]
            val tile = displayById[entity.id]
                ?: entityToDisplayTile(entity, app, cachedIconPath = cached, globalIconPack = globalIconPack)
            val key = "tile_${entity.id}"
            if (addedKeys.add(key)) {
                entries += SearchDrawerEntry(
                    uniqueKey = key,
                    packageName = tile.packageName,
                    label = tile.displayName,
                    appIcon = tile.appIcon,
                    mediaType = tile.mediaType,
                    mediaPath = tile.mediaPath,
                    iconPath = tile.iconPath,
                    cachedIconPath = tile.cachedIconPath,
                    iconPackPackage = tile.iconPackPackage,
                    tileType = tile.tileType,
                    isEmulator = tile.tileType == TileType.EMULATOR || !tile.romUri.isNullOrBlank(),
                    sourceTile = tile,
                    installedApp = app,
                )
            }
        }

        return entries.sortedBy { it.label.lowercase() }
    }

    private fun buildDisplayTiles(
        saved: List<TileEntity>,
        installed: List<InstalledApp>,
        installedMap: Map<String, InstalledApp>,
        cachedIconPaths: Map<String, String>,
        arcadeMode: Boolean,
        globalIconPack: String?,
        hiddenPackages: Set<String>,
    ): List<DisplayTile> {
        // Helper: treat plain EMULATOR tiles (no ROM/shortcut intent) like primary APP tiles so they never duplicate
        fun isPrimaryAppTile(entity: TileEntity): Boolean {
            val type = TileType.fromStorage(entity.tileType)
            return !entity.isDuplicate && (
                type == TileType.APP ||
                    (type == TileType.EMULATOR && entity.romUri.isNullOrBlank() && entity.launchIntentUri.isNullOrBlank())
                )
        }

        if (arcadeMode) {
            // Deduplicate accidental duplicate primary rows while keeping intentional duplicates & custom items
            val seenPrimaryPkgs = mutableSetOf<String>()
            return saved.mapNotNull { entity ->
                if (isPrimaryAppTile(entity)) {
                    if (!seenPrimaryPkgs.add(entity.packageName)) return@mapNotNull null
                }
                val app = installedMap[entity.packageName]
                val iconPkg = entity.emulatorPackage ?: entity.packageName
                val cached = app?.cachedIconPath ?: cachedIconPaths[iconPkg]
                entityToDisplayTile(entity, app, cachedIconPath = cached, globalIconPack = globalIconPack)
            }
        } else {
            val primaryAppByPkg = saved
                .filter { isPrimaryAppTile(it) }
                .groupBy { it.packageName }
                .mapValues { (_, rows) -> rows.first() }
            val duplicatesByPkg = saved
                .filter { it.isDuplicate && TileType.fromStorage(it.tileType) == TileType.APP }
                .groupBy { it.packageName }
            // Only true custom items (shortcuts, websites, folders, ROMs) appear separately from installed apps
            val customTiles = saved.filter {
                val type = TileType.fromStorage(it.tileType)
                type != TileType.APP && !isPrimaryAppTile(it) && !it.isDuplicate
            }

            val result = mutableListOf<DisplayTile>()
            var order = 0

            customTiles.forEach { entity ->
                val app = installedMap[entity.packageName]
                val iconPkg = entity.emulatorPackage ?: entity.packageName
                val cached = app?.cachedIconPath ?: cachedIconPaths[iconPkg]
                result += entityToDisplayTile(entity, app, cachedIconPath = cached, overrideOrder = order++, globalIconPack = globalIconPack)
            }

            installed.forEach { app ->
                if (app.packageName in hiddenPackages) return@forEach
                val primary = primaryAppByPkg[app.packageName]
                val cached = app.cachedIconPath ?: cachedIconPaths[app.packageName]
                result += if (primary != null) {
                    entityToDisplayTile(primary, app, cachedIconPath = cached, overrideOrder = order++, globalIconPack = globalIconPack)
                } else {
                    DisplayTile(
                        uniqueKey = "app_${app.packageName}",
                        tileId = -1L,
                        packageName = app.packageName,
                        displayName = app.label,
                        appIcon = resolveTileIcon(
                            packageName = app.packageName,
                            fallbackIcon = app.icon,
                            hasCustomIconPath = false,
                            hasPerAppPackOverride = false,
                            globalIconPack = globalIconPack,
                        ),
                        mediaType = TileMediaType.APP_ICON,
                        mediaPath = null,
                        isDuplicate = false,
                        sortOrder = order++,
                        tileType = if (app.isEmulator) TileType.EMULATOR else TileType.APP,
                        cachedIconPath = cached,
                    )
                }
                duplicatesByPkg[app.packageName]?.forEach { dup ->
                    result += entityToDisplayTile(dup, app, cachedIconPath = cached, overrideOrder = order++, globalIconPack = globalIconPack)
                }
            }
            return result
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = repository.installedAppRepository.loadLaunchableApps()
            val updatedCache = apps.mapNotNull { app ->
                app.cachedIconPath?.let { app.packageName to it }
            }.toMap()
            _cachedIconPaths.value = _cachedIconPaths.value + updatedCache
            _installedApps.value = apps
            refreshShortcutCatalogs(apps)
        }
    }

    fun refreshShortcutCatalogs(apps: List<InstalledApp> = _installedApps.value) {
        viewModelScope.launch {
            val creators = repository.installedAppRepository.loadLegacyShortcutCreators()
            val shortcuts = repository.installedAppRepository.loadPinnedAppShortcuts(apps)
            _shortcutCreators.value = creators
            _appShortcuts.value = shortcuts
            _uiState.update {
                it.copy(
                    shortcutCreators = creators,
                    appShortcuts = shortcuts,
                )
            }
        }
    }

    fun refreshDefaultLauncherStatus() {
        _uiState.update { it.copy(isDefaultLauncher = repository.installedAppRepository.isDefaultLauncher()) }
    }

    fun requestDefaultLauncher() {
        _events.tryEmit(LauncherEvent.RequestDefaultLauncher)
    }

    fun completeSetup(selectedPackages: List<String>, arcadeMode: Boolean, arcadeLimit: Int) {
        if (isCompletingSetup || selectedPackages.isEmpty()) return
        val appMap = _installedApps.value.associateBy { it.packageName }
        val selectedApps = selectedPackages.distinct().mapNotNull { appMap[it] }
        if (selectedApps.isEmpty()) return
        isCompletingSetup = true
        viewModelScope.launch {
            try {
                repository.completeSetup(selectedApps, arcadeMode, arcadeLimit)
                _uiState.update {
                    it.copy(
                        currentScreen = LauncherScreen.HOME,
                        focusedTileIndex = 0,
                    )
                }
            } finally {
                isCompletingSetup = false
            }
        }
    }

    fun onTileTapped(index: Int, tile: DisplayTile) {
        val state = _uiState.value
        if (state.tapToFocusEnabled && state.displayTiles.isNotEmpty()) {
            val clamped = index.coerceIn(0, state.displayTiles.lastIndex)
            val alreadyFocused = state.controllerActive &&
                !state.dockFocused &&
                !state.widgetsFocused &&
                state.focusedTileIndex == clamped
            if (!alreadyFocused) {
                _uiState.update {
                    it.copy(
                        controllerActive = true,
                        dockFocused = false,
                        widgetsFocused = false,
                        focusedTileIndex = clamped,
                    )
                }
                return
            }
        }
        launchTile(tile)
    }

    fun launchTile(tile: DisplayTile) {
        if (tile.tileType == TileType.APP_DRAWER) {
            openSearchWidget()
            return
        }
        if (tile.tileType == TileType.FOLDER) {
            openFolder(tile.tileId)
            return
        }
        if (tile.tileType == TileType.WEBSITE) {
            val url = tile.launchIntentUri?.takeIf { it.isNotBlank() } ?: tile.packageName
            val ok = repository.installedAppRepository.openWebsite(url)
            if (!ok) {
                _events.tryEmit(LauncherEvent.ShowMessage("Unable to open ${tile.displayName}."))
            } else {
                _uiState.update { it.copy(showSearchWidget = false) }
            }
            return
        }
        val launched = repository.installedAppRepository.launchShortcutOrRom(
            packageName = tile.packageName,
            shortcutId = tile.shortcutId,
            launchIntentUri = tile.launchIntentUri,
            romUri = tile.romUri,
            emulatorPackage = tile.emulatorPackage,
        )
        if (!launched) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to launch ${tile.displayName}."))
        } else {
            _uiState.update { it.copy(showSearchWidget = false) }
        }
    }

    fun launchPackage(packageName: String, label: String) {
        val launched = repository.installedAppRepository.launchApp(packageName)
        if (!launched) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to launch $label."))
        } else {
            _uiState.update { it.copy(showSearchWidget = false) }
        }
    }

    // Shortcuts & Emulator tile creation
    fun addLegacyShortcutTile(
        packageName: String,
        displayName: String,
        launchIntentUri: String,
        iconBitmap: Bitmap?,
        iconDrawable: Drawable?,
        isEmulator: Boolean,
    ) {
        viewModelScope.launch {
            val added = repository.addShortcutTile(
                packageName = packageName,
                displayName = displayName,
                launchIntentUri = launchIntentUri,
                iconBitmap = iconBitmap,
                iconDrawable = iconDrawable,
                isEmulator = isEmulator,
            )
            if (added) {
                _events.tryEmit(LauncherEvent.ShowMessage("Added shortcut \"$displayName\""))
            } else {
                val limit = _uiState.value.arcadeAppLimit
                _events.tryEmit(
                    LauncherEvent.ShowMessage("Grid limit is set to $limit. Raise it in Settings or enable All Apps Mode."),
                )
            }
        }
    }

    fun addAppShortcutTile(shortcut: AppShortcutInfo) {
        viewModelScope.launch {
            val added = repository.addShortcutTile(
                packageName = shortcut.packageName,
                displayName = shortcut.label,
                shortcutId = shortcut.shortcutId,
                iconDrawable = shortcut.icon,
                isEmulator = shortcut.isEmulator,
            )
            if (added) {
                _events.tryEmit(LauncherEvent.ShowMessage("Added shortcut \"${shortcut.label}\""))
            } else {
                val limit = _uiState.value.arcadeAppLimit
                _events.tryEmit(
                    LauncherEvent.ShowMessage("Grid limit is set to $limit. Raise it in Settings or enable All Apps Mode."),
                )
            }
        }
    }

    fun addWebsiteShortcutTile(
        displayName: String,
        url: String,
        galleryImageUri: Uri? = null,
        iconPackPackage: String? = null,
        iconPackDrawable: String? = null,
    ) {
        viewModelScope.launch {
            val drawable = if (galleryImageUri == null && !iconPackPackage.isNullOrBlank() && !iconPackDrawable.isNullOrBlank()) {
                withContext(Dispatchers.IO) {
                    repository.iconPackManager.loadDrawableByName(iconPackPackage, iconPackDrawable)
                }
            } else null
            val added = repository.addWebsiteShortcutTile(
                displayName = displayName,
                rawUrl = url,
                galleryImageUri = galleryImageUri,
                iconPackPackage = iconPackPackage,
                iconPackDrawable = iconPackDrawable,
                iconDrawable = drawable,
            )
            if (added) {
                val label = displayName.trim().ifBlank { url.trim() }
                _events.tryEmit(LauncherEvent.ShowMessage("Added website \"$label\""))
            } else {
                _events.tryEmit(LauncherEvent.ShowMessage("Enter a valid website URL."))
            }
        }
    }

    // Folder actions
    fun openFolder(folderId: Long) {
        if (folderId <= 0L) return
        _uiState.update {
            it.copy(
                contextMenuTile = null,
                editingTile = null,
                openFolderId = folderId,
                folderFocusedIndex = 0,
                folderFocusTarget = FolderFocusTarget.GRID,
            )
        }
    }

    fun closeFolder() {
        _uiState.update {
            it.copy(
                openFolderId = null,
                folderFocusedIndex = 0,
                folderFocusTarget = FolderFocusTarget.GRID,
            )
        }
    }

    fun setFolderColumns(columns: Int) {
        activeFolderColumns = columns.coerceAtLeast(1)
    }

    fun setFolderFocusedIndex(index: Int, activateController: Boolean = false) {
        val state = _uiState.value
        val items = state.openFolderId?.let { state.folderItemsById[it] }.orEmpty()
        val clamped = if (items.isEmpty()) 0 else index.coerceIn(0, items.lastIndex)
        _uiState.update {
            it.copy(
                controllerActive = it.controllerActive || activateController,
                folderFocusedIndex = clamped,
                folderFocusTarget = FolderFocusTarget.GRID,
            )
        }
    }

    fun moveFolderFocus(deltaRow: Int, deltaCol: Int) {
        val state = _uiState.value
        val folderId = state.openFolderId ?: return
        val items = state.folderItemsById[folderId].orEmpty()

        // If folder is empty, D-pad/joystick smoothly moves between Edit and Close pills
        if (items.isEmpty()) {
            val nextTarget = when {
                deltaCol < 0 -> FolderFocusTarget.EDIT
                deltaCol > 0 -> FolderFocusTarget.CLOSE
                state.folderFocusTarget == FolderFocusTarget.GRID -> FolderFocusTarget.EDIT
                else -> state.folderFocusTarget
            }
            _uiState.update {
                it.copy(
                    controllerActive = true,
                    folderFocusedIndex = 0,
                    folderFocusTarget = nextTarget,
                )
            }
            return
        }

        // First press after touch activates glow on the first item immediately
        if (!state.controllerActive) {
            _uiState.update {
                it.copy(
                    controllerActive = true,
                    folderFocusTarget = FolderFocusTarget.GRID,
                )
            }
            return
        }

        val cols = activeFolderColumns.coerceAtLeast(1)
        val count = items.size
        val current = state.folderFocusedIndex.coerceIn(0, count - 1)

        when (state.folderFocusTarget) {
            FolderFocusTarget.EDIT -> {
                when {
                    deltaCol > 0 -> _uiState.update { it.copy(folderFocusTarget = FolderFocusTarget.CLOSE) }
                    deltaRow < 0 -> _uiState.update {
                        it.copy(
                            folderFocusTarget = FolderFocusTarget.GRID,
                            folderFocusedIndex = ((count - 1) / cols) * cols + (current % cols).coerceAtMost((count - 1) % cols),
                        )
                    }
                }
            }
            FolderFocusTarget.CLOSE -> {
                when {
                    deltaCol < 0 -> _uiState.update { it.copy(folderFocusTarget = FolderFocusTarget.EDIT) }
                    deltaRow < 0 -> _uiState.update {
                        it.copy(
                            folderFocusTarget = FolderFocusTarget.GRID,
                            folderFocusedIndex = count - 1,
                        )
                    }
                }
            }
            FolderFocusTarget.GRID -> {
                if (deltaCol != 0) {
                    // Linear wrap makes D-pad & joystick navigation across rows effortless
                    val next = (current + deltaCol).mod(count)
                    _uiState.update { it.copy(folderFocusedIndex = next) }
                } else if (deltaRow != 0) {
                    val row = current / cols
                    val col = current % cols
                    val totalRows = (count + cols - 1) / cols
                    val targetRow = row + deltaRow
                    if (targetRow >= totalRows) {
                        // Pressing Down past the last row moves smoothly onto Edit / Close controls
                        _uiState.update { it.copy(folderFocusTarget = FolderFocusTarget.EDIT) }
                    } else if (targetRow >= 0) {
                        val next = (targetRow * cols + col).coerceIn(0, count - 1)
                        _uiState.update { it.copy(folderFocusedIndex = next) }
                    }
                }
            }
        }
    }

    fun switchOpenFolder(delta: Int) {
        val state = _uiState.value
        val folders = state.folderTiles
        if (folders.size <= 1) return
        val currentIdx = folders.indexOfFirst { it.tileId == state.openFolderId }
        if (currentIdx < 0) return
        val nextIdx = (currentIdx + delta).mod(folders.size)
        _uiState.update {
            it.copy(
                controllerActive = true,
                openFolderId = folders[nextIdx].tileId,
                folderFocusedIndex = 0,
                folderFocusTarget = FolderFocusTarget.GRID,
            )
        }
    }

    /**
     * Handles controller A/Enter inside an open folder.
     * Returns the open folder's [DisplayTile] when Edit should be opened.
     */
    fun onFolderConfirm(): DisplayTile? {
        val state = _uiState.value
        val folder = state.openFolderTile ?: return null
        when (state.folderFocusTarget) {
            FolderFocusTarget.CLOSE -> {
                closeFolder()
                return null
            }
            FolderFocusTarget.EDIT -> {
                closeFolder()
                return folder
            }
            FolderFocusTarget.GRID -> {
                val items = state.folderItemsById[folder.tileId].orEmpty()
                if (items.isEmpty()) {
                    closeFolder()
                    return folder
                }
                val target = items.getOrNull(state.folderFocusedIndex.coerceIn(0, items.lastIndex)) ?: return null
                launchFolderItem(target)
                return null
            }
        }
    }

    fun createFolder(
        name: String,
        iconKey: FolderIconKey,
        colorArgb: Long,
        selectedItems: List<FolderItemEntity>,
    ) {
        viewModelScope.launch {
            val cleanName = name.trim().ifBlank { iconKey.label }
            repository.createFolderTile(cleanName, iconKey, colorArgb, selectedItems)
            _events.tryEmit(LauncherEvent.ShowMessage("Created folder \"$cleanName\""))
        }
    }

    fun updateFolder(
        folderId: Long,
        name: String,
        iconKey: FolderIconKey,
        colorArgb: Long,
        selectedItems: List<FolderItemEntity>,
    ) {
        viewModelScope.launch {
            repository.updateFolderTile(folderId, name, iconKey, colorArgb, selectedItems)
            _events.tryEmit(LauncherEvent.ShowMessage("Updated folder \"${name.trim().ifBlank { iconKey.label }}\""))
        }
    }

    fun deleteFolder(folderId: Long, label: String) {
        viewModelScope.launch {
            repository.removeTileById(folderId)
            _events.tryEmit(LauncherEvent.ShowMessage("Removed folder \"$label\""))
        }
    }

    fun launchFolderItem(item: FolderItemEntity) {
        val ok = when {
            item.itemType == "WEBSITE" -> {
                val url = item.launchIntentUri?.takeIf { it.isNotBlank() } ?: item.target
                repository.installedAppRepository.openWebsite(url)
            }
            item.itemType == "SHORTCUT" ||
                item.itemType == "EMULATOR" ||
                !item.shortcutId.isNullOrBlank() ||
                !item.launchIntentUri.isNullOrBlank() ||
                !item.romUri.isNullOrBlank() -> {
                repository.installedAppRepository.launchShortcutOrRom(
                    packageName = item.target,
                    shortcutId = item.shortcutId,
                    launchIntentUri = item.launchIntentUri,
                    romUri = item.romUri,
                    emulatorPackage = item.emulatorPackage,
                )
            }
            else -> repository.installedAppRepository.launchApp(item.target)
        }
        if (!ok) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open ${item.label}."))
        } else {
            _uiState.update { it.copy(openFolderId = null) }
        }
    }

    fun addEmulatorApp(app: InstalledApp) {
        viewModelScope.launch {
            val added = repository.addEmulatorAppTile(app)
            if (added) {
                _events.tryEmit(LauncherEvent.ShowMessage("Added ${app.label} to Home"))
            } else {
                val limit = _uiState.value.arcadeAppLimit
                _events.tryEmit(
                    LauncherEvent.ShowMessage("Grid limit is set to $limit. Raise it in Settings or enable All Apps Mode."),
                )
            }
        }
    }

    fun addEmulatorRom(emulatorApp: InstalledApp, title: String, romUri: String) {
        viewModelScope.launch {
            val added = repository.addEmulatorRomTile(emulatorApp, title, romUri)
            if (added) {
                _events.tryEmit(LauncherEvent.ShowMessage("Added \"$title\" (${emulatorApp.label})"))
            } else {
                val limit = _uiState.value.arcadeAppLimit
                _events.tryEmit(
                    LauncherEvent.ShowMessage("Grid limit is set to $limit. Raise it in Settings or enable All Apps Mode."),
                )
            }
        }
    }

    fun queryUriDisplayName(uri: Uri): String? = repository.queryUriDisplayName(uri)

    // Home Widgets CRUD
    fun addHomeWidget(
        appWidgetId: Int,
        providerPackage: String,
        providerClass: String,
        label: String,
        widthDp: Int,
        heightDp: Int,
    ) {
        viewModelScope.launch {
            repository.addHomeWidget(
                appWidgetId = appWidgetId,
                providerPackage = providerPackage,
                providerClass = providerClass,
                label = label,
                widthDp = widthDp,
                heightDp = heightDp,
            )
            _events.tryEmit(LauncherEvent.ShowMessage("Added widget \"$label\""))
        }
    }

    fun updateWidgetPosition(id: Long, x: Float, y: Float) {
        val cx = x.coerceIn(0f, 1f)
        val cy = y.coerceIn(0f, 1f)
        _uiState.update { state ->
            state.copy(
                homeWidgets = state.homeWidgets.map {
                    if (it.id == id) it.copy(freeX = cx, freeY = cy) else it
                },
            )
        }
        viewModelScope.launch {
            repository.updateWidgetPosition(id, cx, cy)
        }
    }

    fun updateWidgetSize(id: Long, widthDp: Int, heightDp: Int) {
        val cw = widthDp.coerceIn(140, 480)
        val ch = heightDp.coerceIn(72, 340)
        _uiState.update { state ->
            state.copy(
                homeWidgets = state.homeWidgets.map {
                    if (it.id == id) it.copy(widthDp = cw, heightDp = ch) else it
                },
            )
        }
        viewModelScope.launch {
            repository.updateWidgetSize(id, cw, ch)
        }
    }

    fun removeHomeWidget(id: Long) {
        viewModelScope.launch {
            repository.removeHomeWidget(id)
        }
    }

    fun openContextMenu(tile: DisplayTile) {
        _uiState.update { it.copy(contextMenuTile = tile) }
    }

    fun openContextMenuForFocusedTile() {
        val state = _uiState.value
        val focused = state.displayTiles.getOrNull(state.focusedTileIndex) ?: return
        _uiState.update { it.copy(controllerActive = true, contextMenuTile = focused) }
    }

    fun canToggleShowInSearch(tile: DisplayTile): Boolean {
        return tile.tileType == TileType.SHORTCUT ||
            tile.tileType == TileType.WEBSITE ||
            !tile.romUri.isNullOrBlank() ||
            !tile.launchIntentUri.isNullOrBlank() ||
            !tile.shortcutId.isNullOrBlank() ||
            (tile.isDuplicate && tile.tileType != TileType.FOLDER && tile.tileType != TileType.APP_DRAWER)
    }

    fun toggleTileShowInSearch(tile: DisplayTile, showInSearch: Boolean) {
        viewModelScope.launch {
            val updated = repository.updateTileShowInSearch(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                showInSearch = showInSearch,
            )
            _uiState.update { state ->
                val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(tileId = updated.id, showInSearch = showInSearch)
                } else state.editingTile
                val updatedContext = if (state.contextMenuTile?.uniqueKey == tile.uniqueKey) {
                    state.contextMenuTile.copy(tileId = updated.id, showInSearch = showInSearch)
                } else state.contextMenuTile
                state.copy(editingTile = updatedEditing, contextMenuTile = updatedContext)
            }
            val msg = if (showInSearch) {
                "Added \"${tile.displayName}\" to App Drawer / Search"
            } else {
                "Removed \"${tile.displayName}\" from App Drawer / Search"
            }
            _events.tryEmit(LauncherEvent.ShowMessage(msg))
        }
    }

    fun toggleAppShortcutInSearch(shortcut: AppShortcutInfo) {
        viewModelScope.launch {
            val existing = repository.getSavedTilesOnce().firstOrNull {
                it.packageName == shortcut.packageName && it.shortcutId == shortcut.shortcutId
            }
            if (existing != null) {
                val next = !existing.showInSearch
                repository.updateTileShowInSearch(existing.id, existing.packageName, existing.displayName, next)
                val msg = if (next) {
                    "Added \"${existing.displayName}\" to App Drawer / Search"
                } else {
                    "Removed \"${existing.displayName}\" from App Drawer / Search"
                }
                _events.tryEmit(LauncherEvent.ShowMessage(msg))
            } else {
                repository.addShortcutTile(
                    packageName = shortcut.packageName,
                    displayName = shortcut.label,
                    shortcutId = shortcut.shortcutId,
                    iconDrawable = shortcut.icon,
                    isEmulator = shortcut.isEmulator,
                    showInSearch = true,
                )
                _events.tryEmit(LauncherEvent.ShowMessage("Added \"${shortcut.label}\" to App Drawer / Search"))
            }
        }
    }

    fun launchSearchEntry(entry: SearchDrawerEntry) {
        val tile = entry.sourceTile
        if (tile != null && (tile.tileType == TileType.SHORTCUT || tile.tileType == TileType.WEBSITE || !tile.romUri.isNullOrBlank() || !tile.launchIntentUri.isNullOrBlank() || !tile.shortcutId.isNullOrBlank())) {
            launchTile(tile)
        } else {
            launchPackage(entry.packageName, entry.label)
        }
    }

    fun openContextMenuForSearchEntry(entry: SearchDrawerEntry) {
        val tile = entry.sourceTile
        if (tile != null) {
            _uiState.update { it.copy(contextMenuTile = tile) }
        } else if (entry.installedApp != null) {
            openContextMenuForPackage(entry.installedApp)
        }
    }

    fun openContextMenuForPackage(app: InstalledApp) {
        val state = _uiState.value
        val existing = state.displayTiles.firstOrNull {
            !it.isDuplicate &&
                it.packageName == app.packageName &&
                it.romUri.isNullOrBlank() &&
                (it.tileType == TileType.APP || it.tileType == TileType.EMULATOR)
        }
        val tile = existing ?: DisplayTile(
            uniqueKey = "app_${app.packageName}",
            tileId = -1L,
            packageName = app.packageName,
            displayName = app.label,
            appIcon = app.icon,
            mediaType = TileMediaType.APP_ICON,
            mediaPath = null,
            isDuplicate = false,
            sortOrder = state.displayTiles.size,
            tileType = if (app.isEmulator) TileType.EMULATOR else TileType.APP,
            cachedIconPath = app.cachedIconPath,
        )
        _uiState.update { it.copy(contextMenuTile = tile) }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenuTile = null) }
    }

    fun openEditInfo(tile: DisplayTile) {
        _uiState.update { it.copy(contextMenuTile = null, editingTile = tile) }
    }

    fun dismissEditInfo() {
        _uiState.update { it.copy(editingTile = null) }
    }

    fun openSettings() {
        refreshDefaultLauncherStatus()
        refreshShortcutCatalogs()
        refreshIconPacks()
        _uiState.update {
            it.copy(
                contextMenuTile = null,
                editingTile = null,
                showSearchWidget = false,
                rearrangeMode = false,
                dockFocused = false,
                widgetsFocused = false,
                currentScreen = LauncherScreen.SETTINGS,
            )
        }
    }

    fun enterRearrangeMode(initialTile: DisplayTile? = null) {
        _uiState.update { state ->
            val targetIdx = initialTile?.let { t ->
                state.displayTiles.indexOfFirst { it.uniqueKey == t.uniqueKey }.takeIf { it >= 0 }
            } ?: state.focusedTileIndex
            val clampedIdx = if (state.displayTiles.isEmpty()) 0 else targetIdx.coerceIn(0, state.displayTiles.lastIndex)
            state.copy(
                contextMenuTile = null,
                editingTile = null,
                showSearchWidget = false,
                rearrangeMode = true,
                rearrangeSelectedIndex = if (state.displayTiles.isEmpty()) null else clampedIdx,
                focusedTileIndex = clampedIdx,
            )
        }
    }

    fun exitRearrangeMode() {
        _uiState.update { it.copy(rearrangeMode = false, rearrangeSelectedIndex = null) }
    }

    fun onRearrangeTileTapped(tappedIndex: Int) {
        val state = _uiState.value
        val tiles = state.displayTiles
        if (tappedIndex !in tiles.indices) return
        val selected = state.rearrangeSelectedIndex
        if (selected == null) {
            _uiState.update { it.copy(rearrangeSelectedIndex = tappedIndex, focusedTileIndex = tappedIndex) }
        } else if (selected == tappedIndex) {
            _uiState.update { it.copy(rearrangeSelectedIndex = null) }
        } else {
            swapTileSlots(selected, tappedIndex)
        }
    }

    fun swapTileSlots(fromIndex: Int, toIndex: Int) {
        val state = _uiState.value
        val current = state.displayTiles.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
        val temp = current[fromIndex]
        current[fromIndex] = current[toIndex]
        current[toIndex] = temp
        val reindexed = current.mapIndexed { idx, tile -> tile.copy(sortOrder = idx) }
        _uiState.update {
            it.copy(
                displayTiles = reindexed,
                focusedTileIndex = toIndex,
                rearrangeSelectedIndex = toIndex,
            )
        }
        viewModelScope.launch {
            val orderedIds = reindexed.map { tile ->
                if (tile.tileId > 0L) tile.tileId
                else repository.ensurePersistedTile(tile.tileId, tile.packageName, tile.displayName).id
            }
            repository.persistTileOrder(orderedIds)
        }
    }

    fun moveFocusedTileSlot(delta: Int) {
        val state = _uiState.value
        val count = state.displayTiles.size
        if (count <= 1) return
        val from = (state.rearrangeSelectedIndex ?: state.focusedTileIndex).coerceIn(0, count - 1)
        val to = (from + delta).coerceIn(0, count - 1)
        if (from != to) swapTileSlots(from, to)
    }

    fun moveFocusedTileGrid(deltaRow: Int, deltaCol: Int, columns: Int = activeGridColumns) {
        val safeCols = columns.coerceAtLeast(1)
        val state = _uiState.value
        val count = state.displayTiles.size
        if (count <= 1) return
        val from = (state.rearrangeSelectedIndex ?: state.focusedTileIndex).coerceIn(0, count - 1)
        val row = from / safeCols
        val col = from % safeCols
        val totalRows = (count + safeCols - 1) / safeCols
        val targetRow = (row + deltaRow).coerceIn(0, totalRows - 1)
        val targetCol = (col + deltaCol).coerceIn(0, safeCols - 1)
        val to = (targetRow * safeCols + targetCol).coerceIn(0, count - 1)
        if (from != to) swapTileSlots(from, to)
    }

    fun saveTilePosition(tile: DisplayTile, x: Float, y: Float) {
        val clampedX = x.coerceIn(0f, 1f)
        val clampedY = y.coerceIn(0f, 1f)
        _uiState.update { state ->
            state.copy(
                displayTiles = state.displayTiles.map {
                    if (it.uniqueKey == tile.uniqueKey) it.copy(freeX = clampedX, freeY = clampedY) else it
                },
            )
        }
        viewModelScope.launch {
            repository.saveTilePosition(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                x = clampedX,
                y = clampedY,
            )
        }
    }

    fun nudgeFocusedTile(dx: Float, dy: Float, defaultX: Float, defaultY: Float) {
        when {
            dx < 0f -> moveFocusedTileGrid(0, -1)
            dx > 0f -> moveFocusedTileGrid(0, 1)
            dy < 0f -> moveFocusedTileGrid(-1, 0)
            dy > 0f -> moveFocusedTileGrid(1, 0)
        }
    }

    fun resetAllTilePositions() {
        _uiState.update { state ->
            state.copy(
                displayTiles = state.displayTiles.map { it.copy(freeX = null, freeY = null) },
            )
        }
        viewModelScope.launch {
            repository.resetAllTilePositions()
        }
    }

    fun closeSettings() {
        _uiState.update {
            it.copy(
                showManageAppsSheet = false,
                currentScreen = LauncherScreen.HOME,
            )
        }
    }

    fun openManageAppsSheet() {
        _uiState.update { it.copy(showManageAppsSheet = true) }
    }

    fun closeManageAppsSheet() {
        _uiState.update { it.copy(showManageAppsSheet = false) }
    }

    fun openSearchWidget() {
        val state = _uiState.value
        if (!state.homeWidgetsEnabled && !state.appDrawerButtonConfig.enabled) return
        _uiState.update {
            it.copy(
                contextMenuTile = null,
                editingTile = null,
                showSearchWidget = true,
            )
        }
    }

    fun closeSearchWidget() {
        _uiState.update { it.copy(showSearchWidget = false) }
    }

    fun reopenSetup() {
        _uiState.update {
            it.copy(
                currentScreen = LauncherScreen.SETUP,
                contextMenuTile = null,
                editingTile = null,
                showManageAppsSheet = false,
                showSearchWidget = false,
            )
        }
    }

    fun setArcadeMode(enabled: Boolean) {
        repository.prefs.setArcadeModeEnabled(enabled)
        _uiState.update { it.copy(focusedTileIndex = 0) }
    }

    fun setArcadeAppLimit(limit: Int) {
        repository.prefs.setArcadeAppLimit(limit)
        _uiState.update { it.copy(focusedTileIndex = 0) }
    }

    fun setGridColumns(columns: Int) {
        repository.prefs.setGridColumns(columns)
        activeGridColumns = columns.coerceIn(LauncherPrefs.MIN_GRID_COLUMNS, LauncherPrefs.MAX_GRID_COLUMNS)
        _uiState.update { it.copy(focusedTileIndex = 0) }
    }

    fun setIconScale(scale: Float) {
        repository.prefs.setIconScale(scale)
    }

    fun updateGlowConfig(config: GlowConfig) {
        repository.prefs.updateGlowConfig(config)
    }

    fun setShowLabels(enabled: Boolean) {
        repository.prefs.setShowLabels(enabled)
    }

    fun setHomeWidgetsEnabled(enabled: Boolean) {
        repository.prefs.setHomeWidgetsEnabled(enabled)
        if (!enabled && !_uiState.value.appDrawerButtonConfig.enabled) {
            _uiState.update { it.copy(showSearchWidget = false) }
        }
    }

    fun setAppDrawerButtonEnabled(enabled: Boolean) {
        val current = _uiState.value.appDrawerButtonConfig
        repository.prefs.updateAppDrawerButtonConfig(current.copy(enabled = enabled))
        viewModelScope.launch {
            if (enabled) {
                repository.ensureAppDrawerTile()
            } else {
                repository.removeAppDrawerTile()
            }
        }
        if (!enabled && !_uiState.value.homeWidgetsEnabled) {
            _uiState.update { it.copy(showSearchWidget = false) }
        }
    }

    fun updateAppDrawerButtonPosition(normX: Float, normY: Float) {
        val current = _uiState.value.appDrawerButtonConfig
        repository.prefs.updateAppDrawerButtonConfig(
            current.copy(
                posX = normX.coerceIn(0f, 1f),
                posY = normY.coerceIn(0f, 1f),
            ),
        )
    }

    fun resetAppDrawerButtonPosition() {
        repository.prefs.resetAppDrawerButtonPosition()
        _events.tryEmit(LauncherEvent.ShowMessage("App Drawer button position reset"))
    }

    // Background Music actions
    fun setMusicEnabled(enabled: Boolean) {
        repository.prefs.updateMusicConfig(_uiState.value.musicConfig.copy(enabled = enabled))
    }

    fun setMusicVolume(volume: Float) {
        repository.prefs.updateMusicConfig(_uiState.value.musicConfig.copy(volume = volume))
    }

    fun pickBackgroundMusic(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingExtraMedia = true) }
            val saved = repository.saveBackgroundMusic(uri)
            _uiState.update { it.copy(isSavingExtraMedia = false) }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load audio/video track."))
            } else {
                _events.tryEmit(LauncherEvent.ShowMessage("Playing: ${saved.label}"))
            }
        }
    }

    fun clearBackgroundMusic() {
        viewModelScope.launch {
            repository.clearBackgroundMusic()
        }
    }

    // Watermark actions
    fun updateWatermarkConfig(config: WatermarkConfig) {
        repository.prefs.updateWatermarkConfig(config)
    }

    fun pickWatermarkMedia(uri: Uri, hintType: TileMediaType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingExtraMedia = true) }
            val saved = repository.saveWatermarkMedia(uri, hintType)
            _uiState.update { it.copy(isSavingExtraMedia = false) }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load watermark media."))
            }
        }
    }

    fun clearWatermarkMedia() {
        viewModelScope.launch {
            repository.clearWatermarkMedia()
        }
    }

    fun toggleAppInShowcase(app: InstalledApp) {
        viewModelScope.launch {
            val saved = _uiState.value.savedTiles
            val existing = saved.firstOrNull {
                it.packageName == app.packageName &&
                    !it.isDuplicate &&
                    TileType.fromStorage(it.tileType) == TileType.APP
            }
            if (existing != null) {
                repository.removePrimaryTileForPackage(app.packageName)
            } else {
                repository.prefs.unhidePackage(app.packageName)
                val added = repository.addAppToShowcase(app)
                if (!added) {
                    val limit = _uiState.value.arcadeAppLimit
                    _events.tryEmit(
                        LauncherEvent.ShowMessage("Grid limit is set to $limit. Raise it in Settings or enable All Apps Mode."),
                    )
                }
            }
        }
    }

    fun updateTileMedia(
        tile: DisplayTile,
        uri: Uri,
        hintType: TileMediaType,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingMedia = true) }
            val saved = repository.updateTileMedia(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                uri = uri,
                hintType = hintType,
            )
            _uiState.update { state ->
                val updatedEditing = if (saved != null && state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(mediaType = saved.type, mediaPath = saved.path)
                } else {
                    state.editingTile
                }
                state.copy(isSavingMedia = false, editingTile = updatedEditing)
            }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load selected media."))
            }
        }
    }

    fun updateTileName(tile: DisplayTile, newName: String) {
        viewModelScope.launch {
            repository.updateTileName(
                tileId = tile.tileId,
                packageName = tile.packageName,
                fallbackName = tile.displayName,
                newName = newName,
            )
            _uiState.update { state ->
                val updated = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(displayName = newName.trim().ifBlank { tile.displayName })
                } else {
                    state.editingTile
                }
                state.copy(editingTile = updated)
            }
        }
    }

    fun updateTileVideoWait(tile: DisplayTile, enabled: Boolean, seconds: Int) {
        val clampedSeconds = seconds.coerceIn(
            LauncherPrefs.MIN_VIDEO_WAIT_SECONDS,
            LauncherPrefs.MAX_VIDEO_WAIT_SECONDS,
        )
        _uiState.update { state ->
            val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                state.editingTile.copy(videoWaitEnabled = enabled, videoWaitSeconds = clampedSeconds)
            } else {
                state.editingTile
            }
            val updatedDisplay = state.displayTiles.map {
                if (it.uniqueKey == tile.uniqueKey) {
                    it.copy(videoWaitEnabled = enabled, videoWaitSeconds = clampedSeconds)
                } else it
            }
            state.copy(editingTile = updatedEditing, displayTiles = updatedDisplay)
        }
        viewModelScope.launch {
            repository.updateTileVideoWait(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                enabled = enabled,
                seconds = clampedSeconds,
            )
        }
    }

    fun resetTileMedia(tile: DisplayTile) {
        if (tile.tileId <= 0L) return
        viewModelScope.launch {
            repository.resetTileMedia(tile.tileId)
            _uiState.update { state ->
                val updated = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(
                        mediaType = TileMediaType.APP_ICON,
                        mediaPath = null,
                        iconPath = if (!state.editingTile.iconPackPackage.isNullOrBlank()) null else state.editingTile.iconPath,
                        iconPackPackage = null,
                    )
                } else {
                    state.editingTile
                }
                state.copy(editingTile = updated)
            }
        }
    }

    // Icon pack actions (Global + Per-App override)
    fun refreshIconPacks() {
        viewModelScope.launch {
            val packs = repository.iconPackManager.loadInstalledIconPacks()
            _installedIconPacks.value = packs
        }
    }

    fun setGlobalIconPack(packPackage: String?) {
        repository.prefs.setGlobalIconPack(packPackage)
        viewModelScope.launch {
            repository.iconPackManager.preloadAppFilter(packPackage)
            _iconPackRevision.update { it + 1 }
        }
    }

    suspend fun loadIconPackEntries(packPackage: String): List<IconPackIconEntry> =
        repository.iconPackManager.loadBrowsableIcons(packPackage)

    fun loadIconPackDrawable(packPackage: String, drawableName: String): Drawable? =
        repository.iconPackManager.loadDrawableByName(packPackage, drawableName)

    fun applyTileIconPackIcon(tile: DisplayTile, packPackage: String, drawableName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingMedia = true) }
            val drawable = withContext(Dispatchers.IO) {
                repository.iconPackManager.loadDrawableByName(packPackage, drawableName)
            }
            if (drawable == null) {
                _uiState.update { it.copy(isSavingMedia = false) }
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load that icon from the pack."))
                return@launch
            }
            val savedIconPath = repository.applyTileIconPackOverride(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                packPackage = packPackage,
                drawableName = drawableName,
                drawable = drawable,
            )
            _uiState.update { state ->
                val updated = if (savedIconPath != null && state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(
                        mediaType = TileMediaType.APP_ICON,
                        mediaPath = null,
                        iconPath = savedIconPath,
                        iconPackPackage = packPackage,
                    )
                } else {
                    state.editingTile
                }
                state.copy(isSavingMedia = false, editingTile = updated)
            }
            if (savedIconPath != null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Applied icon for ${tile.displayName}"))
            } else {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not save selected icon."))
            }
        }
    }

    // Custom font importing
    fun importCustomFont(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingExtraMedia = true) }
            val saved = repository.importCustomFont(uri)
            _uiState.update { it.copy(isSavingExtraMedia = false) }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load font file. Please pick a valid .ttf or .otf font."))
            } else {
                _events.tryEmit(LauncherEvent.ShowMessage("Font applied: ${saved.label}"))
            }
        }
    }

    fun resetCustomFont() {
        viewModelScope.launch {
            repository.clearCustomFont()
            _events.tryEmit(LauncherEvent.ShowMessage("Restored default Arcade Desk font"))
        }
    }

    // Dock actions (OFF by default, slider limit 1..10, default 4)
    fun setDockEnabled(enabled: Boolean) {
        repository.prefs.setDockEnabled(enabled)
        if (!enabled) {
            _uiState.update { it.copy(dockFocused = false) }
        }
    }

    fun setDockLimit(limit: Int) {
        repository.prefs.setDockLimit(limit)
    }

    fun updateDockStyle(config: DockStyleConfig) {
        repository.prefs.updateDockStyleConfig(config)
    }

    fun setPlayStoreWidgetEnabled(enabled: Boolean) {
        repository.prefs.setPlayStoreWidgetEnabled(enabled)
    }

    fun setPlayStoreWidgetTarget(packageName: String?, label: String?) {
        repository.prefs.setPlayStoreWidgetTarget(packageName, label)
    }

    fun setAppSettingsWidgetEnabled(enabled: Boolean) {
        repository.prefs.setAppSettingsWidgetEnabled(enabled)
    }

    fun setAndroidSettingsWidgetEnabled(enabled: Boolean) {
        repository.prefs.setAndroidSettingsWidgetEnabled(enabled)
    }

    fun setSwitchModeEnabled(enabled: Boolean) {
        repository.prefs.setSwitchModeEnabled(enabled)
        _uiState.update { it.copy(focusedTileIndex = 0) }
    }

    fun setNewSearchStyleEnabled(enabled: Boolean) {
        repository.prefs.setNewSearchStyleEnabled(enabled)
    }

    fun setWebSearchEnabled(enabled: Boolean) {
        repository.prefs.setWebSearchEnabled(enabled)
    }

    fun setOrientationMode(mode: OrientationMode) {
        repository.prefs.setOrientationMode(mode)
    }

    fun searchWeb(query: String) {
        val ok = repository.installedAppRepository.openWebSearch(query)
        if (!ok) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open web browser."))
        } else {
            _uiState.update { it.copy(showSearchWidget = false) }
        }
    }

    fun openAndroidSettings() {
        val ok = repository.installedAppRepository.openAndroidSettings()
        if (!ok) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open Android Settings."))
        }
    }

    fun toggleWidgetsFocus(): Boolean {
        val state = _uiState.value
        val actions = state.visibleWidgetActions
        if (actions.isEmpty()) return false
        _uiState.update {
            it.copy(
                controllerActive = true,
                dockFocused = false,
                widgetsFocused = !it.widgetsFocused,
                focusedWidgetIndex = it.focusedWidgetIndex.coerceIn(0, actions.lastIndex),
            )
        }
        return true
    }

    fun exitWidgetsFocus() {
        _uiState.update { it.copy(widgetsFocused = false) }
    }

    fun moveWidgetsFocus(delta: Int) {
        val state = _uiState.value
        val actions = state.visibleWidgetActions
        if (actions.isEmpty()) return
        val next = (state.focusedWidgetIndex + delta).coerceIn(0, actions.lastIndex)
        _uiState.update {
            it.copy(
                controllerActive = true,
                dockFocused = false,
                widgetsFocused = true,
                focusedWidgetIndex = next,
            )
        }
    }

    fun onWidgetsConfirm() {
        val state = _uiState.value
        val action = state.visibleWidgetActions.getOrNull(state.focusedWidgetIndex) ?: return
        _uiState.update { it.copy(widgetsFocused = false) }
        when (action) {
            HomeWidgetAction.PLAY_STORE -> openPlayStore()
            HomeWidgetAction.APP_SETTINGS -> openSettings()
            HomeWidgetAction.ANDROID_SETTINGS -> openAndroidSettings()
            HomeWidgetAction.SEARCH -> openSearchWidget()
        }
    }

    fun openPlayStore() {
        val state = _uiState.value
        val targetPkg = state.playStoreWidgetTargetPackage?.takeIf { it.isNotBlank() }
        val ok = if (targetPkg != null) {
            repository.installedAppRepository.launchApp(targetPkg)
        } else {
            repository.installedAppRepository.openPlayStore()
        }
        if (!ok) {
            val targetName = state.playStoreWidgetTargetLabel?.takeIf { it.isNotBlank() } ?: "Play Store"
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open $targetName."))
        }
    }

    fun resolveShortcutTargetIcon(packageName: String?): Drawable? {
        if (packageName.isNullOrBlank()) return null
        val fallback = _uiState.value.installedApps.firstOrNull { it.packageName == packageName }?.icon
        val globalPack = _uiState.value.globalIconPack
        return if (!globalPack.isNullOrBlank()) {
            repository.iconPackManager.resolveIconForPackage(globalPack, packageName) ?: fallback
        } else {
            fallback
        }
    }

    fun setBackgroundColor(colorArgb: Long) {
        viewModelScope.launch {
            repository.setBackgroundColor(colorArgb)
        }
    }

    fun pickBackgroundMedia(uri: Uri, hintType: TileMediaType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingExtraMedia = true) }
            val saved = repository.saveBackgroundMedia(uri, hintType)
            _uiState.update { it.copy(isSavingExtraMedia = false) }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load background media."))
            }
        }
    }

    fun setGlobalBgVideoAudio(enabled: Boolean, volume: Float) {
        repository.setGlobalBackgroundVideoAudio(enabled, volume)
    }

    fun resetBackground() {
        viewModelScope.launch {
            repository.resetBackground()
            _events.tryEmit(LauncherEvent.ShowMessage("Background reset to default"))
        }
    }

    fun updatePressToPlayConfig(config: PressToPlayConfig) {
        repository.prefs.updatePressToPlayConfig(config)
    }

    fun resetPressToPlayConfig() {
        repository.prefs.resetPressToPlayConfig()
        _events.tryEmit(LauncherEvent.ShowMessage("Reset Press to Play to default"))
    }

    fun updateStatusOverlayConfig(config: StatusOverlayConfig) {
        repository.prefs.updateStatusOverlayConfig(config)
    }

    fun setTapToFocusEnabled(enabled: Boolean) {
        repository.prefs.setTapToFocusEnabled(enabled)
    }

    fun setWhatsNewEnabled(enabled: Boolean) {
        repository.prefs.setWhatsNewEnabled(enabled)
    }

    fun markWhatsNewSeen() {
        repository.prefs.markWhatsNewSeen(LauncherPrefs.CURRENT_WHATS_NEW_VERSION)
    }

    fun setTileFocusBgColor(tile: DisplayTile, colorArgb: Long) {
        viewModelScope.launch {
            val saved = repository.updateTileFocusBgColor(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                colorArgb = colorArgb,
            )
            _uiState.update { state ->
                val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(
                        tileId = saved.id,
                        focusBgMode = BackgroundMode.COLOR,
                        focusBgColorArgb = colorArgb,
                        focusBgMediaPath = null,
                    )
                } else state.editingTile
                state.copy(editingTile = updatedEditing)
            }
        }
    }

    fun pickTileFocusBgMedia(tile: DisplayTile, uri: Uri, hintType: TileMediaType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingMedia = true) }
            val saved = repository.updateTileFocusBgMedia(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                uri = uri,
                hintType = hintType,
            )
            _uiState.update { state ->
                val mode = if (saved?.type == TileMediaType.VIDEO) BackgroundMode.VIDEO else BackgroundMode.IMAGE
                val updatedEditing = if (saved != null && state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(
                        focusBgMode = mode,
                        focusBgMediaPath = saved.path,
                    )
                } else state.editingTile
                state.copy(isSavingMedia = false, editingTile = updatedEditing)
            }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load focus background media."))
            }
        }
    }

    fun updateTileFocusBgAudio(tile: DisplayTile, enabled: Boolean, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { state ->
            val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                state.editingTile.copy(focusBgAudioEnabled = enabled, focusBgAudioVolume = clamped)
            } else state.editingTile
            val updatedDisplay = state.displayTiles.map {
                if (it.uniqueKey == tile.uniqueKey) {
                    it.copy(focusBgAudioEnabled = enabled, focusBgAudioVolume = clamped)
                } else it
            }
            state.copy(editingTile = updatedEditing, displayTiles = updatedDisplay)
        }
        viewModelScope.launch {
            repository.updateTileFocusBgAudio(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                enabled = enabled,
                volume = clamped,
            )
        }
    }

    fun resetTileFocusBg(tile: DisplayTile) {
        if (tile.tileId <= 0L) return
        viewModelScope.launch {
            repository.resetTileFocusBg(tile.tileId)
            _uiState.update { state ->
                val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(
                        focusBgMode = null,
                        focusBgColorArgb = null,
                        focusBgMediaPath = null,
                        focusBgAudioEnabled = false,
                    )
                } else state.editingTile
                state.copy(editingTile = updatedEditing)
            }
        }
    }

    fun pickTileFocusAudio(tile: DisplayTile, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingMedia = true) }
            val saved = repository.updateTileFocusAudio(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                uri = uri,
            )
            _uiState.update { state ->
                val updatedEditing = if (saved != null && state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(focusAudioPath = saved.path)
                } else state.editingTile
                state.copy(isSavingMedia = false, editingTile = updatedEditing)
            }
            if (saved == null) {
                _events.tryEmit(LauncherEvent.ShowMessage("Could not load audio/MP4 track."))
            } else {
                _events.tryEmit(LauncherEvent.ShowMessage("Focus audio set: ${saved.label}"))
            }
        }
    }

    fun updateTileFocusAudioVolume(tile: DisplayTile, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { state ->
            val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                state.editingTile.copy(focusAudioVolume = clamped)
            } else state.editingTile
            val updatedDisplay = state.displayTiles.map {
                if (it.uniqueKey == tile.uniqueKey) it.copy(focusAudioVolume = clamped) else it
            }
            state.copy(editingTile = updatedEditing, displayTiles = updatedDisplay)
        }
        viewModelScope.launch {
            repository.updateTileFocusAudioVolume(
                tileId = tile.tileId,
                packageName = tile.packageName,
                displayName = tile.displayName,
                volume = clamped,
            )
        }
    }

    fun clearTileFocusAudio(tile: DisplayTile) {
        if (tile.tileId <= 0L) return
        viewModelScope.launch {
            repository.clearTileFocusAudio(tile.tileId)
            _uiState.update { state ->
                val updatedEditing = if (state.editingTile?.uniqueKey == tile.uniqueKey) {
                    state.editingTile.copy(focusAudioPath = null)
                } else state.editingTile
                state.copy(editingTile = updatedEditing)
            }
        }
    }

    fun addDockItem(type: DockItemType, label: String, target: String) {
        val cleanTarget = target.trim()
        if (cleanTarget.isEmpty()) {
            _events.tryEmit(LauncherEvent.ShowMessage("Please enter a valid target."))
            return
        }
        viewModelScope.launch {
            val added = repository.addDockItem(type, label, cleanTarget)
            if (added) {
                _events.tryEmit(LauncherEvent.ShowMessage("Added \"${label.ifBlank { cleanTarget }}\" to Dock"))
            } else {
                val limit = _uiState.value.dockLimit
                _events.tryEmit(LauncherEvent.ShowMessage("Dock limit reached ($limit). Raise the slider in Settings."))
            }
        }
    }

    fun removeDockItem(id: Long) {
        viewModelScope.launch {
            repository.removeDockItem(id)
        }
    }

    fun launchDockItem(item: DockItemEntity) {
        val type = DockItemType.fromStorage(item.itemType)
        val launched = when (type) {
            DockItemType.APP, DockItemType.EMULATOR ->
                repository.installedAppRepository.launchApp(item.target)
            DockItemType.WEBSITE ->
                repository.installedAppRepository.openWebsite(item.target)
        }
        if (!launched) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open ${item.label}."))
        } else {
            _uiState.update { it.copy(showSearchWidget = false) }
        }
    }

    fun resolveDockIcon(item: DockItemEntity): Drawable? {
        val type = DockItemType.fromStorage(item.itemType)
        if (type == DockItemType.WEBSITE) return null
        val fallback = _uiState.value.installedApps.firstOrNull { it.packageName == item.target }?.icon
        val globalPack = _uiState.value.globalIconPack
        return if (!globalPack.isNullOrBlank()) {
            repository.iconPackManager.resolveIconForPackage(globalPack, item.target) ?: fallback
        } else {
            fallback
        }
    }

    fun toggleDockFocus() {
        val state = _uiState.value
        if (!state.dockEnabled) return
        val visibleCount = state.dockItems.take(state.dockLimit).size
        if (visibleCount == 0) return
        _uiState.update {
            it.copy(
                controllerActive = true,
                dockFocused = !it.dockFocused,
                focusedDockIndex = it.focusedDockIndex.coerceIn(0, visibleCount - 1),
            )
        }
    }

    fun exitDockFocus() {
        _uiState.update { it.copy(dockFocused = false) }
    }

    fun moveDockFocus(delta: Int) {
        val state = _uiState.value
        val visibleCount = state.dockItems.take(state.dockLimit).size
        if (visibleCount == 0) return
        val next = (state.focusedDockIndex + delta).coerceIn(0, visibleCount - 1)
        _uiState.update {
            it.copy(
                controllerActive = true,
                dockFocused = true,
                focusedDockIndex = next,
            )
        }
    }

    fun onDockConfirm() {
        val state = _uiState.value
        val visible = state.dockItems.take(state.dockLimit)
        visible.getOrNull(state.focusedDockIndex)?.let { launchDockItem(it) }
    }

    fun duplicateTile(tile: DisplayTile) {
        viewModelScope.launch {
            when (
                repository.duplicateTile(
                    sourceId = tile.tileId,
                    packageName = tile.packageName,
                    displayName = tile.displayName,
                )
            ) {
                is DuplicateResult.Success -> {
                    _uiState.update { it.copy(contextMenuTile = null, editingTile = null) }
                    _events.tryEmit(
                        LauncherEvent.ShowMessage("Duplicated! Hold the copy to give it its own image, GIF, or video."),
                    )
                }
                DuplicateResult.ArcadeLimitReached -> {
                    val limit = _uiState.value.arcadeAppLimit
                    _events.tryEmit(
                        LauncherEvent.ShowMessage("Grid limit is set to $limit. Raise it in Settings or enable All Apps Mode."),
                    )
                }
                DuplicateResult.NotFound -> {
                    _events.tryEmit(LauncherEvent.ShowMessage("Could not duplicate this tile."))
                }
            }
        }
    }

    fun canUninstallTile(tile: DisplayTile): Boolean {
        return tile.tileType != TileType.WEBSITE &&
            tile.tileType != TileType.FOLDER &&
            tile.tileType != TileType.SHORTCUT &&
            tile.tileType != TileType.APP_DRAWER &&
            tile.romUri.isNullOrBlank() &&
            tile.packageName.isNotBlank() &&
            tile.packageName != repository.ownPackageName
    }

    fun openAppInfo(tile: DisplayTile) {
        _uiState.update { it.copy(contextMenuTile = null, editingTile = null) }
        if (!canUninstallTile(tile)) {
            _events.tryEmit(LauncherEvent.ShowMessage("No Android app settings available for this item."))
            return
        }
        val ok = repository.openAppInfo(tile.packageName)
        if (!ok) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open App Info."))
        }
    }

    fun uninstallTile(tile: DisplayTile) {
        _uiState.update { it.copy(contextMenuTile = null, editingTile = null) }
        if (!canUninstallTile(tile)) {
            _events.tryEmit(LauncherEvent.ShowMessage("This item cannot be uninstalled from the phone."))
            return
        }
        val launched = repository.uninstallPackage(tile.packageName)
        if (!launched) {
            _events.tryEmit(LauncherEvent.ShowMessage("Unable to open Android uninstall dialog."))
        }
    }

    fun removeTile(tile: DisplayTile) {
        val state = _uiState.value
        viewModelScope.launch {
            if (tile.tileId > 0L) {
                repository.removeTileById(tile.tileId)
            }
            if (!state.arcadeModeEnabled &&
                !tile.isDuplicate &&
                (tile.tileType == TileType.APP || tile.tileType == TileType.EMULATOR) &&
                tile.romUri.isNullOrBlank()
            ) {
                repository.prefs.hidePackage(tile.packageName)
            }
            _uiState.update { it.copy(contextMenuTile = null, editingTile = null) }
            _events.tryEmit(LauncherEvent.ShowMessage("Removed \"${tile.displayName}\" from launcher."))
        }
    }

    // Controller navigation — zero on-screen hints or overlay pills
    fun setControllerConnected(connected: Boolean) {
        if (connected) {
            _uiState.update { it.copy(controllerActive = true) }
        }
    }

    fun activateControllerMode() {
        if (!_uiState.value.controllerActive) {
            _uiState.update { it.copy(controllerActive = true) }
        }
    }

    fun stepFocusLinear(delta: Int) {
        val state = _uiState.value
        val count = state.displayTiles.size
        if (count == 0) return
        val next = (state.focusedTileIndex + delta).coerceIn(0, count - 1)
        _uiState.update { it.copy(controllerActive = true, focusedTileIndex = next) }
    }

    fun moveFocus(deltaRow: Int, deltaCol: Int, columns: Int = activeGridColumns) {
        val state = _uiState.value
        val count = state.displayTiles.size
        if (count == 0) return

        // In Switch Mode, navigation moves along the single horizontal carousel row
        if (state.switchModeEnabled) {
            val step = if (deltaCol != 0) deltaCol else deltaRow
            val next = (state.focusedTileIndex + step).coerceIn(0, count - 1)
            _uiState.update {
                it.copy(controllerActive = true, focusedTileIndex = next)
            }
            return
        }

        val safeCols = columns.coerceAtLeast(1)
        val current = state.focusedTileIndex.coerceIn(0, count - 1)
        val row = current / safeCols
        val col = current % safeCols
        val totalRows = (count + safeCols - 1) / safeCols

        val targetRow = (row + deltaRow).coerceIn(0, totalRows - 1)
        val targetCol = (col + deltaCol).coerceIn(0, safeCols - 1)
        val nextIndex = (targetRow * safeCols + targetCol).coerceIn(0, count - 1)

        _uiState.update {
            it.copy(controllerActive = true, focusedTileIndex = nextIndex)
        }
    }

    fun onControllerConfirm() {
        val state = _uiState.value
        if (!state.controllerActive) {
            _uiState.update { it.copy(controllerActive = true) }
            return
        }
        state.displayTiles.getOrNull(state.focusedTileIndex)?.let { launchTile(it) }
    }

    fun onControllerYAction() {
        val state = _uiState.value
        _uiState.update { it.copy(controllerActive = true) }
        if (state.homeWidgetsEnabled) {
            openSearchWidget()
        } else {
            state.displayTiles.getOrNull(state.focusedTileIndex)?.let { openEditInfo(it) }
        }
    }

    class Factory(private val repository: LauncherRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LauncherViewModel(repository) as T
        }
    }
}
