package com.example

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.hardware.input.InputManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppWidgetHelper
import com.example.data.AvailableWidgetInfo
import com.example.data.BackgroundMusicPlayer
import com.example.data.IconPackManager
import com.example.data.InstalledAppRepository
import com.example.data.LauncherDatabase
import com.example.data.LauncherPrefs
import com.example.data.LauncherRepository
import com.example.data.MediaStorage
import com.example.data.OrientationMode
import com.example.data.ShortcutCreatorInfo
import com.example.ui.DisplayTile
import com.example.ui.LauncherEvent
import com.example.ui.LauncherScreen
import com.example.ui.LauncherViewModel
import com.example.ui.components.ShowroomBackdrop
import com.example.ui.components.WhatsNewDialog
import com.example.ui.screens.AddDockItemDialog
import com.example.ui.screens.AddEmulatorRomDialog
import com.example.ui.screens.EditTileDialog
import com.example.ui.screens.FolderEditorDialog
import com.example.ui.screens.FolderOpenOverlay
import com.example.ui.screens.IconPackIconPickerDialog
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.ManageAppsDialog
import com.example.ui.screens.SearchDrawerItemsDialog
import com.example.ui.screens.SearchOverlayController
import com.example.ui.screens.SearchWidgetOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.ShortcutPickerDialog
import com.example.ui.screens.TileHoldMenuDialog
import com.example.ui.screens.UninstallConfirmDialog
import com.example.ui.screens.WidgetPickerDialog
import com.example.ui.theme.ArcadeCyan
import com.example.ui.theme.ArcadeDeskTheme
import com.example.ui.theme.ShowroomSurfaceHigh
import com.example.ui.theme.ShowroomWhite
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

class MainActivity : ComponentActivity(), InputManager.InputDeviceListener {

    private lateinit var installedAppRepository: InstalledAppRepository
    private lateinit var appWidgetHost: AppWidgetHost
    private val backgroundMusicPlayer = BackgroundMusicPlayer()
    private val focusAudioPlayer = BackgroundMusicPlayer()
    private var inputManager: InputManager? = null
    private var lastStickMoveTimeMs = 0L
    private var isResumed = false
    private var defaultSlotPositions: List<Pair<Float, Float>> = emptyList()

    private var pendingWidgetInfo: AvailableWidgetInfo? = null
    private var pendingAppWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var pendingShortcutCreator: ShortcutCreatorInfo? = null
    private var hasExtraOverlayOpen: Boolean = false
    private var onEditFolderRequested: ((DisplayTile) -> Unit)? = null
    private val searchOverlayController = SearchOverlayController()

    private val viewModel: LauncherViewModel by viewModels {
        val db = LauncherDatabase.getInstance(applicationContext)
        val mediaStorage = MediaStorage(applicationContext)
        installedAppRepository = InstalledAppRepository(applicationContext, mediaStorage)
        val repository = LauncherRepository(
            dao = db.launcherDao(),
            installedAppRepository = installedAppRepository,
            mediaStorage = mediaStorage,
            prefs = LauncherPrefs(applicationContext),
            iconPackManager = IconPackManager(applicationContext),
        )
        LauncherViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        applyImmersiveKioskBars()

        appWidgetHost = AppWidgetHelper.createHost(applicationContext)
        inputManager = getSystemService(INPUT_SERVICE) as? InputManager
        inputManager?.registerInputDeviceListener(this, null)
        checkConnectedControllers()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            ArcadeDeskTheme(customFontPath = uiState.customFontPath) {
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                var showWidgetPicker by remember { mutableStateOf(false) }
                var availableWidgets by remember { mutableStateOf<List<AvailableWidgetInfo>>(emptyList()) }
                var isLoadingWidgets by remember { mutableStateOf(false) }
                var showShortcutPicker by remember { mutableStateOf(false) }
                var showAddRomDialog by remember { mutableStateOf(false) }
                var showSearchDrawerItems by remember { mutableStateOf(false) }
                var showAddDockDialog by remember { mutableStateOf(false) }
                var iconPackPickerTile by remember { mutableStateOf<DisplayTile?>(null) }
                var showCreateFolderDialog by remember { mutableStateOf(false) }
                var editingFolderTile by remember { mutableStateOf<DisplayTile?>(null) }
                var pendingUninstallTile by remember { mutableStateOf<DisplayTile?>(null) }
                var showWhatsNewDialog by remember { mutableStateOf(false) }

                hasExtraOverlayOpen = showWidgetPicker ||
                    showShortcutPicker ||
                    showAddRomDialog ||
                    showSearchDrawerItems ||
                    showAddDockDialog ||
                    iconPackPickerTile != null ||
                    showCreateFolderDialog ||
                    editingFolderTile != null ||
                    pendingUninstallTile != null ||
                    showWhatsNewDialog
                onEditFolderRequested = { folder -> editingFolderTile = folder }

                val defaultLauncherPicker = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult(),
                ) {
                    viewModel.refreshDefaultLauncherStatus()
                }

                // Widget configure launcher
                val widgetConfigureLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult(),
                ) { result ->
                    val info = pendingWidgetInfo
                    val widgetId = pendingAppWidgetId
                    pendingWidgetInfo = null
                    pendingAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                    if (result.resultCode == Activity.RESULT_OK && info != null && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        viewModel.addHomeWidget(
                            appWidgetId = widgetId,
                            providerPackage = info.providerPackage,
                            providerClass = info.providerClass,
                            label = info.widgetLabel,
                            widthDp = info.minWidthDp,
                            heightDp = info.minHeightDp,
                        )
                    } else if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        runCatching { appWidgetHost.deleteAppWidgetId(widgetId) }
                    }
                }

                fun finalizeBoundWidget(widgetId: Int, info: AvailableWidgetInfo) {
                    val configure = info.info.configure
                    if (configure != null) {
                        pendingWidgetInfo = info
                        pendingAppWidgetId = widgetId
                        val cfgIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                            component = configure
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                        }
                        runCatching { widgetConfigureLauncher.launch(cfgIntent) }
                            .onFailure {
                                pendingWidgetInfo = null
                                pendingAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                viewModel.addHomeWidget(
                                    appWidgetId = widgetId,
                                    providerPackage = info.providerPackage,
                                    providerClass = info.providerClass,
                                    label = info.widgetLabel,
                                    widthDp = info.minWidthDp,
                                    heightDp = info.minHeightDp,
                                )
                            }
                    } else {
                        viewModel.addHomeWidget(
                            appWidgetId = widgetId,
                            providerPackage = info.providerPackage,
                            providerClass = info.providerClass,
                            label = info.widgetLabel,
                            widthDp = info.minWidthDp,
                            heightDp = info.minHeightDp,
                        )
                    }
                }

                // Widget bind consent launcher
                val widgetBindLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult(),
                ) { result ->
                    val info = pendingWidgetInfo
                    val widgetId = pendingAppWidgetId
                    pendingWidgetInfo = null
                    pendingAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                    if (result.resultCode == Activity.RESULT_OK && info != null && widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        finalizeBoundWidget(widgetId, info)
                    } else if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        runCatching { appWidgetHost.deleteAppWidgetId(widgetId) }
                    }
                }

                // Legacy ACTION_CREATE_SHORTCUT result launcher
                val createShortcutLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult(),
                ) { result ->
                    val creator = pendingShortcutCreator
                    pendingShortcutCreator = null
                    val data = result.data
                    if (result.resultCode != Activity.RESULT_OK || data == null || creator == null) {
                        return@rememberLauncherForActivityResult
                    }
                    @Suppress("DEPRECATION")
                    val shortcutIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        data.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT, Intent::class.java)
                    } else {
                        data.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT)
                    }
                    if (shortcutIntent == null) return@rememberLauncherForActivityResult

                    @Suppress("DEPRECATION")
                    val name = data.getStringExtra(Intent.EXTRA_SHORTCUT_NAME)?.ifBlank { null }
                        ?: creator.shortcutLabel

                    @Suppress("DEPRECATION")
                    val iconBitmap: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        data.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON, Bitmap::class.java)
                    } else {
                        data.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON)
                    }

                    @Suppress("DEPRECATION")
                    val iconRes: Intent.ShortcutIconResource? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        data.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource::class.java)
                    } else {
                        data.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE)
                    }

                    val fallbackDrawable = if (iconBitmap == null && iconRes != null) {
                        runCatching {
                            val res = packageManager.getResourcesForApplication(iconRes.packageName)
                            val id = res.getIdentifier(iconRes.resourceName, null, null)
                            if (id != 0) res.getDrawable(id, null) else creator.icon
                        }.getOrNull() ?: creator.icon
                    } else {
                        creator.icon
                    }

                    viewModel.addLegacyShortcutTile(
                        packageName = creator.packageName,
                        displayName = name,
                        launchIntentUri = shortcutIntent.toUri(Intent.URI_INTENT_SCHEME),
                        iconBitmap = iconBitmap,
                        iconDrawable = if (iconBitmap == null) fallbackDrawable else null,
                        isEmulator = creator.isEmulator,
                    )
                }

                // Keep Background Music synced (auto-pauses when Focus Audio or unmuted MP4 audio plays)
                LaunchedEffect(uiState.musicConfig, uiState.shouldMuteGlobalMusic) {
                    backgroundMusicPlayer.update(uiState.musicConfig, isResumed && !uiState.shouldMuteGlobalMusic)
                }

                // Play per-app Focus Audio ONLY when controller focuses that app on Home
                LaunchedEffect(uiState.effectiveFocusAudioConfig) {
                    focusAudioPlayer.update(uiState.effectiveFocusAudioConfig, isResumed)
                }

                // Apply Screen Orientation dynamically (Landscape default, Portrait experimental, Auto Rotate)
                LaunchedEffect(uiState.orientationMode) {
                    requestedOrientation = when (uiState.orientationMode) {
                        OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                        OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                    }
                }

                // Auto-show What's New dialog once per release when enabled (ON by default)
                LaunchedEffect(
                    uiState.isLoading,
                    uiState.setupCompleted,
                    uiState.currentScreen,
                    uiState.whatsNewEnabled,
                    uiState.lastSeenWhatsNewVersion,
                ) {
                    if (!uiState.isLoading &&
                        uiState.setupCompleted &&
                        uiState.currentScreen == LauncherScreen.HOME &&
                        uiState.whatsNewEnabled &&
                        uiState.lastSeenWhatsNewVersion < LauncherPrefs.CURRENT_WHATS_NEW_VERSION
                    ) {
                        showWhatsNewDialog = true
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.events.collectLatest { event ->
                        when (event) {
                            is LauncherEvent.ShowMessage -> {
                                snackbarHostState.showSnackbar(
                                    message = event.text,
                                    duration = SnackbarDuration.Short,
                                )
                            }
                            LauncherEvent.RequestDefaultLauncher -> {
                                val intent = installedAppRepository.createRequestDefaultLauncherIntent()
                                runCatching { defaultLauncherPicker.launch(intent) }
                                    .onFailure {
                                        snackbarHostState.showSnackbar("Open Android Settings → Default Apps → Home app.")
                                    }
                            }
                        }
                    }
                }

                BackHandler(enabled = uiState.currentScreen == LauncherScreen.HOME && uiState.setupCompleted) {
                    when {
                        uiState.rearrangeMode -> viewModel.exitRearrangeMode()
                        uiState.openFolderId != null -> viewModel.closeFolder()
                        uiState.showSearchWidget -> viewModel.closeSearchWidget()
                        uiState.editingTile != null -> viewModel.dismissEditInfo()
                        uiState.contextMenuTile != null -> viewModel.dismissContextMenu()
                        uiState.showManageAppsSheet -> viewModel.closeManageAppsSheet()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        uiState.isLoading -> ShowroomBackdrop { }
                        uiState.currentScreen == LauncherScreen.SETUP -> {
                            SetupScreen(
                                installedApps = uiState.installedApps,
                                initialSelectedPackages = uiState.savedTiles
                                    .filter {
                                        !it.isDuplicate &&
                                            com.example.data.TileType.fromStorage(it.tileType) == com.example.data.TileType.APP
                                    }
                                    .map { it.packageName }
                                    .distinct(),
                                initialArcadeMode = uiState.arcadeModeEnabled,
                                initialArcadeLimit = uiState.arcadeAppLimit,
                                isDefaultLauncher = uiState.isDefaultLauncher,
                                onRequestDefaultLauncher = viewModel::requestDefaultLauncher,
                                onCompleteSetup = viewModel::completeSetup,
                            )
                        }
                        uiState.currentScreen == LauncherScreen.SETTINGS -> {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = viewModel::closeSettings,
                                onRequestDefaultLauncher = viewModel::requestDefaultLauncher,
                                onToggleArcadeMode = viewModel::setArcadeMode,
                                onToggleSwitchMode = viewModel::setSwitchModeEnabled,
                                onSelectOrientationMode = viewModel::setOrientationMode,
                                onSelectArcadeLimit = viewModel::setArcadeAppLimit,
                                onSelectGridColumns = viewModel::setGridColumns,
                                onIconScaleChange = viewModel::setIconScale,
                                onToggleShowLabels = viewModel::setShowLabels,
                                onUpdateGlowConfig = viewModel::updateGlowConfig,
                                onToggleHomeWidgets = viewModel::setHomeWidgetsEnabled,
                                onToggleNewSearchStyle = viewModel::setNewSearchStyleEnabled,
                                onToggleWebSearch = viewModel::setWebSearchEnabled,
                                onToggleAppSettingsWidget = viewModel::setAppSettingsWidgetEnabled,
                                onToggleAndroidSettingsWidget = viewModel::setAndroidSettingsWidgetEnabled,
                                onOpenWidgetPicker = {
                                    showWidgetPicker = true
                                    isLoadingWidgets = true
                                    scope.launch {
                                        availableWidgets = AppWidgetHelper.loadAvailableWidgets(applicationContext)
                                        isLoadingWidgets = false
                                    }
                                },
                                onResizeWidget = viewModel::updateWidgetSize,
                                onRemoveWidget = { id ->
                                    uiState.homeWidgets.firstOrNull { it.id == id }?.let { w ->
                                        runCatching { appWidgetHost.deleteAppWidgetId(w.appWidgetId) }
                                    }
                                    viewModel.removeHomeWidget(id)
                                },
                                onOpenShortcutPicker = {
                                    viewModel.refreshShortcutCatalogs()
                                    viewModel.refreshIconPacks()
                                    showShortcutPicker = true
                                },
                                onOpenCreateFolder = { showCreateFolderDialog = true },
                                onEditFolder = { folder -> editingFolderTile = folder },
                                onAddEmulatorApp = viewModel::addEmulatorApp,
                                onOpenAddRomDialog = { showAddRomDialog = true },
                                onToggleMusic = viewModel::setMusicEnabled,
                                onPickMusic = viewModel::pickBackgroundMusic,
                                onMusicVolumeChange = viewModel::setMusicVolume,
                                onClearMusic = viewModel::clearBackgroundMusic,
                                onUpdateWatermark = viewModel::updateWatermarkConfig,
                                onPickWatermarkMedia = viewModel::pickWatermarkMedia,
                                onClearWatermark = viewModel::clearWatermarkMedia,
                                onOpenManageApps = viewModel::openManageAppsSheet,
                                onRerunSetup = viewModel::reopenSetup,
                                onToggleDock = viewModel::setDockEnabled,
                                onDockLimitChange = viewModel::setDockLimit,
                                onUpdateDockStyle = viewModel::updateDockStyle,
                                onOpenAddDockDialog = { showAddDockDialog = true },
                                onRemoveDockItem = viewModel::removeDockItem,
                                onTogglePlayStoreWidget = viewModel::setPlayStoreWidgetEnabled,
                                onSelectPlayStoreTarget = viewModel::setPlayStoreWidgetTarget,
                                onSelectBackgroundColor = viewModel::setBackgroundColor,
                                onPickBackgroundMedia = viewModel::pickBackgroundMedia,
                                onUpdateBackgroundVideoAudio = viewModel::setGlobalBgVideoAudio,
                                onResetBackground = viewModel::resetBackground,
                                onSelectGlobalIconPack = viewModel::setGlobalIconPack,
                                onImportFont = viewModel::importCustomFont,
                                onResetFont = viewModel::resetCustomFont,
                                onUpdatePressToPlay = viewModel::updatePressToPlayConfig,
                                onResetPressToPlay = viewModel::resetPressToPlayConfig,
                                onToggleAppDrawerButton = viewModel::setAppDrawerButtonEnabled,
                                onUpdateStatusOverlay = viewModel::updateStatusOverlayConfig,
                                onOpenSearchDrawerItems = {
                                    viewModel.refreshShortcutCatalogs()
                                    showSearchDrawerItems = true
                                },
                                onToggleTapToFocus = viewModel::setTapToFocusEnabled,
                                onToggleWhatsNew = viewModel::setWhatsNewEnabled,
                                onOpenWhatsNew = { showWhatsNewDialog = true },
                            )
                        }
                        else -> {
                            LauncherHomeScreen(
                                uiState = uiState,
                                appWidgetHost = appWidgetHost,
                                onTileClick = viewModel::onTileTapped,
                                onTileLongPress = viewModel::openContextMenu,
                                onOpenSearch = viewModel::openSearchWidget,
                                onOpenPlayStore = viewModel::openPlayStore,
                                onOpenAppSettings = viewModel::openSettings,
                                onOpenAndroidSettings = viewModel::openAndroidSettings,
                                resolveShortcutIcon = viewModel::resolveShortcutTargetIcon,
                                onColumnsChanged = { cols -> viewModel.activeGridColumns = cols },
                                onRearrangeTileTapped = viewModel::onRearrangeTileTapped,
                                onMoveSelectedSlot = viewModel::moveFocusedTileSlot,
                                onSwapTiles = viewModel::swapTileSlots,
                                onExitRearrangeMode = viewModel::exitRearrangeMode,
                                onOpenManageApps = viewModel::openManageAppsSheet,
                                onSaveWidgetPosition = viewModel::updateWidgetPosition,
                                onRemoveWidget = { id ->
                                    uiState.homeWidgets.firstOrNull { it.id == id }?.let { w ->
                                        runCatching { appWidgetHost.deleteAppWidgetId(w.appWidgetId) }
                                    }
                                    viewModel.removeHomeWidget(id)
                                },
                                resolveDockIcon = viewModel::resolveDockIcon,
                                onDockItemClick = viewModel::launchDockItem,
                                onDockItemLongPress = { item -> viewModel.removeDockItem(item.id) },
                                onOpenDockSettings = viewModel::openSettings,
                            )
                        }
                    }

                    uiState.contextMenuTile?.let { tile ->
                        TileHoldMenuDialog(
                            tile = tile,
                            glowConfig = uiState.glowConfig,
                            canUninstall = viewModel.canUninstallTile(tile),
                            canToggleShowInSearch = viewModel.canToggleShowInSearch(tile),
                            onDismiss = viewModel::dismissContextMenu,
                            onEditInfo = { viewModel.openEditInfo(tile) },
                            onDuplicate = { viewModel.duplicateTile(tile) },
                            onRearrange = { viewModel.enterRearrangeMode(tile) },
                            onOpenSettings = viewModel::openSettings,
                            onToggleShowInSearch = {
                                viewModel.toggleTileShowInSearch(tile, !tile.showInSearch)
                                viewModel.dismissContextMenu()
                            },
                            onAppInfo = { viewModel.openAppInfo(tile) },
                            onRemove = { viewModel.removeTile(tile) },
                            onUninstall = {
                                viewModel.dismissContextMenu()
                                pendingUninstallTile = tile
                            },
                            onEditFolder = {
                                viewModel.dismissContextMenu()
                                editingFolderTile = tile
                            },
                        )
                    }

                    pendingUninstallTile?.let { tile ->
                        UninstallConfirmDialog(
                            tile = tile,
                            onConfirm = {
                                pendingUninstallTile = null
                                if (viewModel.canUninstallTile(tile)) {
                                    launchSystemUninstall(tile.packageName)
                                } else {
                                    viewModel.uninstallTile(tile)
                                }
                            },
                            onDismiss = { pendingUninstallTile = null },
                        )
                    }

                    uiState.editingTile?.let { tile ->
                        EditTileDialog(
                            tile = tile,
                            isSavingMedia = uiState.isSavingMedia,
                            glowConfig = uiState.glowConfig,
                            onPickMedia = { uri, type -> viewModel.updateTileMedia(tile, uri, type) },
                            onOpenIconPackPicker = {
                                viewModel.refreshIconPacks()
                                iconPackPickerTile = tile
                            },
                            onUpdateVideoWait = { enabled, seconds -> viewModel.updateTileVideoWait(tile, enabled, seconds) },
                            onResetMedia = { viewModel.resetTileMedia(tile) },
                            onSaveName = { name -> viewModel.updateTileName(tile, name) },
                            onDuplicate = { viewModel.duplicateTile(tile) },
                            onRemove = { viewModel.removeTile(tile) },
                            onSetFocusBgColor = { color -> viewModel.setTileFocusBgColor(tile, color) },
                            onPickFocusBgMedia = { uri, type -> viewModel.pickTileFocusBgMedia(tile, uri, type) },
                            onUpdateFocusBgAudio = { enabled, volume -> viewModel.updateTileFocusBgAudio(tile, enabled, volume) },
                            onResetFocusBg = { viewModel.resetTileFocusBg(tile) },
                            onPickFocusAudio = { uri -> viewModel.pickTileFocusAudio(tile, uri) },
                            onUpdateFocusAudioVolume = { volume -> viewModel.updateTileFocusAudioVolume(tile, volume) },
                            onClearFocusAudio = { viewModel.clearTileFocusAudio(tile) },
                            canToggleShowInSearch = viewModel.canToggleShowInSearch(tile),
                            onToggleShowInSearch = { show -> viewModel.toggleTileShowInSearch(tile, show) },
                            onDismiss = viewModel::dismissEditInfo,
                        )
                    }

                    if (showAddDockDialog) {
                        AddDockItemDialog(
                            installedApps = uiState.installedApps,
                            detectedEmulators = uiState.detectedEmulators,
                            currentDockCount = uiState.dockItems.size,
                            dockLimit = uiState.dockLimit,
                            onAddItem = viewModel::addDockItem,
                            onDismiss = { showAddDockDialog = false },
                        )
                    }

                    iconPackPickerTile?.let { targetTile ->
                        IconPackIconPickerDialog(
                            targetAppName = targetTile.displayName,
                            installedPacks = uiState.installedIconPacks,
                            initialPackPackage = targetTile.iconPackPackage ?: uiState.globalIconPack,
                            loadEntries = viewModel::loadIconPackEntries,
                            loadDrawable = viewModel::loadIconPackDrawable,
                            onSelectIcon = { packPkg, drawableName ->
                                iconPackPickerTile = null
                                viewModel.applyTileIconPackIcon(targetTile, packPkg, drawableName)
                            },
                            onDismiss = { iconPackPickerTile = null },
                        )
                    }

                    if (uiState.showManageAppsSheet) {
                        ManageAppsDialog(
                            installedApps = uiState.installedApps,
                            selectedPackages = uiState.savedTiles
                                .filterNot { it.isDuplicate }
                                .map { it.packageName }
                                .toSet(),
                            arcadeModeEnabled = uiState.arcadeModeEnabled,
                            arcadeAppLimit = uiState.arcadeAppLimit,
                            totalSavedCount = uiState.savedTiles.size,
                            onToggleApp = viewModel::toggleAppInShowcase,
                            onDismiss = viewModel::closeManageAppsSheet,
                        )
                    }

                    if (showWidgetPicker) {
                        WidgetPickerDialog(
                            widgets = availableWidgets,
                            isLoading = isLoadingWidgets,
                            onSelectWidget = { info ->
                                showWidgetPicker = false
                                val manager = AppWidgetManager.getInstance(applicationContext) ?: return@WidgetPickerDialog
                                val newId = appWidgetHost.allocateAppWidgetId()
                                val allowed = runCatching {
                                    manager.bindAppWidgetIdIfAllowed(newId, info.componentName)
                                }.getOrDefault(false)
                                if (allowed) {
                                    finalizeBoundWidget(newId, info)
                                } else {
                                    pendingWidgetInfo = info
                                    pendingAppWidgetId = newId
                                    val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newId)
                                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.componentName)
                                    }
                                    runCatching { widgetBindLauncher.launch(bindIntent) }
                                        .onFailure {
                                            pendingWidgetInfo = null
                                            pendingAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                                            runCatching { appWidgetHost.deleteAppWidgetId(newId) }
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Unable to bind widget on this device.")
                                            }
                                        }
                                }
                            },
                            onDismiss = { showWidgetPicker = false },
                        )
                    }

                    if (showShortcutPicker) {
                        ShortcutPickerDialog(
                            creators = uiState.shortcutCreators,
                            appShortcuts = uiState.appShortcuts,
                            isDefaultLauncher = uiState.isDefaultLauncher,
                            installedIconPacks = uiState.installedIconPacks,
                            loadIconPackEntries = viewModel::loadIconPackEntries,
                            loadIconPackDrawable = viewModel::loadIconPackDrawable,
                            onPickCreator = { creator ->
                                showShortcutPicker = false
                                pendingShortcutCreator = creator
                                val intent = Intent(Intent.ACTION_CREATE_SHORTCUT).apply {
                                    component = creator.componentName
                                }
                                runCatching { createShortcutLauncher.launch(intent) }
                                    .onFailure {
                                        pendingShortcutCreator = null
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Could not open ${creator.shortcutLabel}.")
                                        }
                                    }
                            },
                            onPickAppShortcut = { sc ->
                                showShortcutPicker = false
                                viewModel.addAppShortcutTile(sc)
                            },
                            onAddWebsite = { name, url, imgUri, packPkg, packDrawable ->
                                showShortcutPicker = false
                                viewModel.addWebsiteShortcutTile(name, url, imgUri, packPkg, packDrawable)
                            },
                            onDismiss = { showShortcutPicker = false },
                        )
                    }

                    uiState.openFolderTile?.let { folder ->
                        FolderOpenOverlay(
                            folder = folder,
                            items = uiState.folderItemsById[folder.tileId].orEmpty(),
                            installedApps = uiState.installedApps,
                            cachedIconPaths = uiState.cachedIconPaths,
                            controllerActive = uiState.controllerActive,
                            focusedIndex = uiState.folderFocusedIndex,
                            focusTarget = uiState.folderFocusTarget,
                            folderCount = uiState.folderTiles.size,
                            tapToFocusEnabled = uiState.tapToFocusEnabled,
                            onSwitchFolder = viewModel::switchOpenFolder,
                            onColumnsChanged = viewModel::setFolderColumns,
                            onFocusedIndexChange = { idx ->
                                viewModel.setFolderFocusedIndex(idx, activateController = uiState.tapToFocusEnabled)
                            },
                            onLaunchItem = viewModel::launchFolderItem,
                            onEditFolder = {
                                viewModel.closeFolder()
                                editingFolderTile = folder
                            },
                            onDismiss = viewModel::closeFolder,
                        )
                    }

                    if (showCreateFolderDialog) {
                        FolderEditorDialog(
                            installedApps = uiState.installedApps,
                            savedTiles = uiState.savedTiles,
                            appShortcuts = uiState.appShortcuts,
                            cachedIconPaths = uiState.cachedIconPaths,
                            onSave = { name, iconKey, colorArgb, selectedItems ->
                                showCreateFolderDialog = false
                                viewModel.createFolder(name, iconKey, colorArgb, selectedItems)
                            },
                            onDismiss = { showCreateFolderDialog = false },
                        )
                    }

                    editingFolderTile?.let { folder ->
                        val existingItems = remember(folder.tileId, uiState.folderItemsById) {
                            uiState.folderItemsById[folder.tileId].orEmpty()
                        }
                        FolderEditorDialog(
                            installedApps = uiState.installedApps,
                            savedTiles = uiState.savedTiles,
                            appShortcuts = uiState.appShortcuts,
                            cachedIconPaths = uiState.cachedIconPaths,
                            existingFolder = folder,
                            initialItems = existingItems,
                            onSave = { name, iconKey, colorArgb, selectedItems ->
                                editingFolderTile = null
                                viewModel.updateFolder(folder.tileId, name, iconKey, colorArgb, selectedItems)
                            },
                            onDelete = {
                                editingFolderTile = null
                                viewModel.deleteFolder(folder.tileId, folder.displayName)
                            },
                            onDismiss = { editingFolderTile = null },
                        )
                    }

                    if (showAddRomDialog) {
                        AddEmulatorRomDialog(
                            detectedEmulators = uiState.detectedEmulators,
                            allApps = uiState.installedApps,
                            onQueryFileName = viewModel::queryUriDisplayName,
                            onTakePersistableRead = { uri: Uri ->
                                runCatching {
                                    contentResolver.takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                                    )
                                }
                            },
                            onAddRom = { emu, title, romUri ->
                                showAddRomDialog = false
                                viewModel.addEmulatorRom(emu, title, romUri)
                            },
                            onDismiss = { showAddRomDialog = false },
                        )
                    }

                    if (showSearchDrawerItems) {
                        SearchDrawerItemsDialog(
                            displayTiles = uiState.displayTiles,
                            appShortcuts = uiState.appShortcuts,
                            installedApps = uiState.installedApps,
                            onToggleTileInSearch = viewModel::toggleTileShowInSearch,
                            onToggleAppShortcutInSearch = viewModel::toggleAppShortcutInSearch,
                            onDismiss = { showSearchDrawerItems = false },
                        )
                    }

                    if (uiState.showSearchWidget && (uiState.homeWidgetsEnabled || uiState.appDrawerButtonConfig.enabled)) {
                        SearchWidgetOverlay(
                            entries = uiState.searchDrawerEntries,
                            useNewSearchStyle = uiState.newSearchStyleEnabled,
                            webSearchEnabled = uiState.webSearchEnabled,
                            glowColor = androidx.compose.ui.graphics.Color(uiState.glowConfig.colorArgb),
                            tapToFocusEnabled = uiState.tapToFocusEnabled,
                            controller = searchOverlayController,
                            onLaunchEntry = viewModel::launchSearchEntry,
                            onHoldEntry = viewModel::openContextMenuForSearchEntry,
                            onSearchWeb = viewModel::searchWeb,
                            onDismiss = viewModel::closeSearchWidget,
                        )
                    }

                    if (showWhatsNewDialog) {
                        WhatsNewDialog(
                            onGotIt = {
                                showWhatsNewDialog = false
                                viewModel.markWhatsNewSeen()
                            },
                            onDisable = {
                                showWhatsNewDialog = false
                                viewModel.setWhatsNewEnabled(false)
                                viewModel.markWhatsNewSeen()
                            },
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(16.dp),
                            containerColor = ShowroomSurfaceHigh,
                            contentColor = ShowroomWhite,
                            actionColor = ArcadeCyan,
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { appWidgetHost.startListening() }
    }

    override fun onStop() {
        runCatching { appWidgetHost.stopListening() }
        super.onStop()
    }

    private fun launchSystemUninstall(packageName: String) {
        if (packageName.isBlank() || packageName == this.packageName) return
        val pkgUri = Uri.fromParts("package", packageName, null)
        val startedDelete = runCatching {
            val intent = installedAppRepository.createUninstallIntent(packageName)
            startActivity(intent)
            true
        }.getOrDefault(false)
        if (startedDelete) return
        val startedLegacy = runCatching {
            @Suppress("DEPRECATION")
            val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE, pkgUri)
            startActivity(intent)
            true
        }.getOrDefault(false)
        if (startedLegacy) return
        runCatching {
            val settingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri)
            startActivity(settingsIntent)
        }
    }

    private fun applyImmersiveKioskBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun checkConnectedControllers() {
        val hasGamepad = InputDevice.getDeviceIds().any { deviceId ->
            val device = InputDevice.getDevice(deviceId) ?: return@any false
            val sources = device.sources
            (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        }
        viewModel.setControllerConnected(hasGamepad)
    }

    override fun onInputDeviceAdded(deviceId: Int) = checkConnectedControllers()
    override fun onInputDeviceRemoved(deviceId: Int) = checkConnectedControllers()
    override fun onInputDeviceChanged(deviceId: Int) = checkConnectedControllers()

    override fun onResume() {
        super.onResume()
        isResumed = true
        applyImmersiveKioskBars()
        viewModel.refreshInstalledApps()
        viewModel.refreshDefaultLauncherStatus()
        checkConnectedControllers()
        val state = viewModel.uiState.value
        backgroundMusicPlayer.update(state.musicConfig, !state.shouldMuteGlobalMusic)
        focusAudioPlayer.update(state.effectiveFocusAudioConfig, true)
    }

    override fun onPause() {
        isResumed = false
        backgroundMusicPlayer.pause()
        focusAudioPlayer.pause()
        super.onPause()
    }

    override fun onDestroy() {
        backgroundMusicPlayer.release()
        focusAudioPlayer.release()
        inputManager?.unregisterInputDeviceListener(this)
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.dismissContextMenu()
        viewModel.dismissEditInfo()
        viewModel.closeManageAppsSheet()
        viewModel.closeSearchWidget()
        if (viewModel.uiState.value.setupCompleted &&
            viewModel.uiState.value.currentScreen == LauncherScreen.SETTINGS
        ) {
            viewModel.closeSettings()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val state = viewModel.uiState.value
            val isSearchOpenActive = state.currentScreen == LauncherScreen.HOME &&
                state.showSearchWidget &&
                (state.homeWidgetsEnabled || state.appDrawerButtonConfig.enabled) &&
                state.contextMenuTile == null &&
                state.editingTile == null &&
                !hasExtraOverlayOpen
            val isFolderOpenActive = state.currentScreen == LauncherScreen.HOME &&
                state.openFolderId != null &&
                state.contextMenuTile == null &&
                state.editingTile == null &&
                !state.showManageAppsSheet &&
                !state.showSearchWidget &&
                !hasExtraOverlayOpen
            val isHomeGridActive = state.currentScreen == LauncherScreen.HOME &&
                state.contextMenuTile == null &&
                state.editingTile == null &&
                !state.showManageAppsSheet &&
                !state.showSearchWidget &&
                state.openFolderId == null &&
                !hasExtraOverlayOpen

            if (isSearchOpenActive) {
                if (searchOverlayController.isTyping()) {
                    if (event.keyCode == KeyEvent.KEYCODE_BUTTON_B) {
                        searchOverlayController.clearInputFocus()
                        return true
                    }
                    return super.dispatchKeyEvent(event)
                }
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        searchOverlayController.move(-1, 0)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        searchOverlayController.move(1, 0)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        searchOverlayController.move(0, -1)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        searchOverlayController.move(0, 1)
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_L1 -> {
                        searchOverlayController.cycleLetter(-1)
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_R1 -> {
                        searchOverlayController.cycleLetter(1)
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_L2,
                    KeyEvent.KEYCODE_BUTTON_R2,
                    KeyEvent.KEYCODE_BUTTON_START,
                    KeyEvent.KEYCODE_MENU -> {
                        searchOverlayController.holdFocusedApp()
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_Y,
                    KeyEvent.KEYCODE_BUTTON_SELECT -> {
                        searchOverlayController.toggleKeyboard()
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_X -> {
                        searchOverlayController.triggerWebSearch()
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_A,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        searchOverlayController.confirm()
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_B,
                    KeyEvent.KEYCODE_BACK -> {
                        viewModel.closeSearchWidget()
                        return true
                    }
                }
            }

            if (isFolderOpenActive) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> {
                        viewModel.moveFolderFocus(-1, 0)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_DOWN -> {
                        viewModel.moveFolderFocus(1, 0)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        viewModel.moveFolderFocus(0, -1)
                        return true
                    }
                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        viewModel.moveFolderFocus(0, 1)
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_L1 -> {
                        viewModel.switchOpenFolder(-1)
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_R1 -> {
                        viewModel.switchOpenFolder(1)
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_Y,
                    KeyEvent.KEYCODE_BUTTON_SELECT -> {
                        state.openFolderTile?.let { folder ->
                            viewModel.closeFolder()
                            onEditFolderRequested?.invoke(folder)
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_A,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        val emptyFolder = viewModel.onFolderConfirm()
                        if (emptyFolder != null) {
                            onEditFolderRequested?.invoke(emptyFolder)
                        }
                        return true
                    }
                    KeyEvent.KEYCODE_BUTTON_B,
                    KeyEvent.KEYCODE_BACK -> {
                        viewModel.closeFolder()
                        return true
                    }
                }
            }

            if (isHomeGridActive) {
                if (state.rearrangeMode) {
                    val slot = defaultSlotPositions.getOrElse(state.focusedTileIndex) { 0.5f to 0.4f }
                    when (event.keyCode) {
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            viewModel.nudgeFocusedTile(0f, -0.04f, slot.first, slot.second)
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            viewModel.nudgeFocusedTile(0f, 0.04f, slot.first, slot.second)
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            viewModel.nudgeFocusedTile(-0.035f, 0f, slot.first, slot.second)
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            viewModel.nudgeFocusedTile(0.035f, 0f, slot.first, slot.second)
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_L1 -> {
                            viewModel.moveFocusedTileSlot(-1)
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_R1 -> {
                            viewModel.moveFocusedTileSlot(1)
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_A,
                        KeyEvent.KEYCODE_BUTTON_B,
                        KeyEvent.KEYCODE_BUTTON_START,
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER -> {
                            viewModel.exitRearrangeMode()
                            return true
                        }
                    }
                } else {
                    when (event.keyCode) {
                        // X button toggles focus onto/off the Dock when enabled
                        KeyEvent.KEYCODE_BUTTON_X -> {
                            viewModel.toggleDockFocus()
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_UP -> {
                            when {
                                state.dockFocused -> viewModel.exitDockFocus()
                                !state.widgetsFocused -> viewModel.moveFocus(-1, 0)
                            }
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_DOWN -> {
                            when {
                                state.widgetsFocused -> viewModel.exitWidgetsFocus()
                                !state.dockFocused -> viewModel.moveFocus(1, 0)
                            }
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_LEFT -> {
                            when {
                                state.widgetsFocused -> viewModel.moveWidgetsFocus(-1)
                                state.dockFocused -> viewModel.moveDockFocus(-1)
                                else -> viewModel.moveFocus(0, -1)
                            }
                            return true
                        }
                        KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            when {
                                state.widgetsFocused -> viewModel.moveWidgetsFocus(1)
                                state.dockFocused -> viewModel.moveDockFocus(1)
                                else -> viewModel.moveFocus(0, 1)
                            }
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_L1 -> {
                            when {
                                state.widgetsFocused -> viewModel.moveWidgetsFocus(-1)
                                state.dockFocused -> viewModel.moveDockFocus(-1)
                                else -> viewModel.openContextMenuForFocusedTile()
                            }
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_R1 -> {
                            when {
                                state.widgetsFocused -> viewModel.moveWidgetsFocus(1)
                                state.dockFocused -> viewModel.moveDockFocus(1)
                                else -> viewModel.openContextMenuForFocusedTile()
                            }
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_L2,
                        KeyEvent.KEYCODE_BUTTON_R2 -> {
                            if (!state.widgetsFocused && !state.dockFocused) {
                                viewModel.openContextMenuForFocusedTile()
                                return true
                            }
                        }
                        // B button focuses/unfocuses the Home Widgets bar (or exits Dock focus if no widgets)
                        KeyEvent.KEYCODE_BUTTON_B -> {
                            when {
                                state.visibleWidgetActions.isNotEmpty() -> {
                                    viewModel.toggleWidgetsFocus()
                                    return true
                                }
                                state.dockFocused -> {
                                    viewModel.exitDockFocus()
                                    return true
                                }
                            }
                        }
                        // Start button opens Settings silently
                        KeyEvent.KEYCODE_BUTTON_START,
                        KeyEvent.KEYCODE_MENU -> {
                            viewModel.openSettings()
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_Y,
                        KeyEvent.KEYCODE_BUTTON_SELECT -> {
                            viewModel.onControllerYAction()
                            return true
                        }
                        KeyEvent.KEYCODE_BUTTON_A,
                        KeyEvent.KEYCODE_DPAD_CENTER,
                        KeyEvent.KEYCODE_ENTER,
                        KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                            when {
                                state.widgetsFocused -> viewModel.onWidgetsConfirm()
                                state.dockFocused -> viewModel.onDockConfirm()
                                else -> viewModel.onControllerConfirm()
                            }
                            return true
                        }
                    }
                }
            } else if (event.keyCode == KeyEvent.KEYCODE_BUTTON_B) {
                when {
                    state.openFolderId != null -> {
                        viewModel.closeFolder()
                        return true
                    }
                    state.showSearchWidget -> {
                        viewModel.closeSearchWidget()
                        return true
                    }
                    state.editingTile != null -> {
                        viewModel.dismissEditInfo()
                        return true
                    }
                    state.contextMenuTile != null -> {
                        viewModel.dismissContextMenu()
                        return true
                    }
                    state.showManageAppsSheet -> {
                        viewModel.closeManageAppsSheet()
                        return true
                    }
                    state.currentScreen == LauncherScreen.SETTINGS -> {
                        viewModel.closeSettings()
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val isJoystick = (event.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK ||
            (event.source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
        if (!isJoystick || event.action != MotionEvent.ACTION_MOVE) {
            return super.onGenericMotionEvent(event)
        }

        val state = viewModel.uiState.value
        val isSearchOpenActive = state.currentScreen == LauncherScreen.HOME &&
            state.showSearchWidget &&
            (state.homeWidgetsEnabled || state.appDrawerButtonConfig.enabled) &&
            state.contextMenuTile == null &&
            state.editingTile == null &&
            !hasExtraOverlayOpen &&
            !searchOverlayController.isTyping()
        val isFolderOpenActive = state.currentScreen == LauncherScreen.HOME &&
            state.openFolderId != null &&
            state.contextMenuTile == null &&
            state.editingTile == null &&
            !state.showManageAppsSheet &&
            !state.showSearchWidget &&
            !hasExtraOverlayOpen
        val isHomeGridActive = state.currentScreen == LauncherScreen.HOME &&
            state.contextMenuTile == null &&
            state.editingTile == null &&
            !state.showManageAppsSheet &&
            !state.showSearchWidget &&
            state.openFolderId == null &&
            !hasExtraOverlayOpen
        if (!isHomeGridActive && !isFolderOpenActive && !isSearchOpenActive) return super.onGenericMotionEvent(event)

        val axisX = event.getAxisValue(MotionEvent.AXIS_X)
        val axisY = event.getAxisValue(MotionEvent.AXIS_Y)
        val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
        val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
        val rightX = event.getAxisValue(MotionEvent.AXIS_Z)
        val rightY = event.getAxisValue(MotionEvent.AXIS_RZ)

        val x = listOf(hatX, axisX, rightX).maxByOrNull { abs(it) } ?: 0f
        val y = listOf(hatY, axisY, rightY).maxByOrNull { abs(it) } ?: 0f

        // Reset repeat timer when centered so rapid joystick flicks register immediately
        if (abs(x) < 0.25f && abs(y) < 0.25f) {
            lastStickMoveTimeMs = 0L
            return super.onGenericMotionEvent(event)
        }

        val now = SystemClock.uptimeMillis()
        if (now - lastStickMoveTimeMs < STICK_REPEAT_MS) return true

        if (isSearchOpenActive) {
            return when {
                y < -STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    searchOverlayController.move(-1, 0)
                    true
                }
                y > STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    searchOverlayController.move(1, 0)
                    true
                }
                x < -STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    searchOverlayController.move(0, -1)
                    true
                }
                x > STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    searchOverlayController.move(0, 1)
                    true
                }
                else -> super.onGenericMotionEvent(event)
            }
        }

        if (isFolderOpenActive) {
            return when {
                y < -STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    viewModel.moveFolderFocus(-1, 0)
                    true
                }
                y > STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    viewModel.moveFolderFocus(1, 0)
                    true
                }
                x < -STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    viewModel.moveFolderFocus(0, -1)
                    true
                }
                x > STICK_DEADZONE -> {
                    lastStickMoveTimeMs = now
                    viewModel.moveFolderFocus(0, 1)
                    true
                }
                else -> super.onGenericMotionEvent(event)
            }
        }

        val slot = defaultSlotPositions.getOrElse(state.focusedTileIndex) { 0.5f to 0.4f }
        return when {
            y < -STICK_DEADZONE -> {
                lastStickMoveTimeMs = now
                when {
                    state.rearrangeMode -> viewModel.nudgeFocusedTile(0f, -0.04f, slot.first, slot.second)
                    state.dockFocused -> viewModel.exitDockFocus()
                    !state.widgetsFocused -> viewModel.moveFocus(-1, 0)
                }
                true
            }
            y > STICK_DEADZONE -> {
                lastStickMoveTimeMs = now
                when {
                    state.rearrangeMode -> viewModel.nudgeFocusedTile(0f, 0.04f, slot.first, slot.second)
                    state.widgetsFocused -> viewModel.exitWidgetsFocus()
                    !state.dockFocused -> viewModel.moveFocus(1, 0)
                }
                true
            }
            x < -STICK_DEADZONE -> {
                lastStickMoveTimeMs = now
                when {
                    state.rearrangeMode -> viewModel.nudgeFocusedTile(-0.035f, 0f, slot.first, slot.second)
                    state.widgetsFocused -> viewModel.moveWidgetsFocus(-1)
                    state.dockFocused -> viewModel.moveDockFocus(-1)
                    else -> viewModel.moveFocus(0, -1)
                }
                true
            }
            x > STICK_DEADZONE -> {
                lastStickMoveTimeMs = now
                when {
                    state.rearrangeMode -> viewModel.nudgeFocusedTile(0.035f, 0f, slot.first, slot.second)
                    state.widgetsFocused -> viewModel.moveWidgetsFocus(1)
                    state.dockFocused -> viewModel.moveDockFocus(1)
                    else -> viewModel.moveFocus(0, 1)
                }
                true
            }
            else -> super.onGenericMotionEvent(event)
        }
    }

    companion object {
        private const val STICK_DEADZONE = 0.50f
        private const val STICK_REPEAT_MS = 180L
    }
}
