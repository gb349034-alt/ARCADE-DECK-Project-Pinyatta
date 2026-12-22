package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GlowConfig(
    val enabled: Boolean = true,
    val colorArgb: Long = DEFAULT_GLOW_COLOR,
    val strength: Float = 1.0f, // 0.2f .. 2.0f
    val spread: Float = 1.0f,   // 0.5f .. 1.8f
) {
    companion object {
        const val DEFAULT_GLOW_COLOR = 0xFF7FD9FFL
        val PRESET_COLORS: List<Pair<String, Long>> = listOf(
            "Cyan" to 0xFF7FD9FFL,
            "Blue" to 0xFF4F8CFFL,
            "Violet" to 0xFFB388FFL,
            "Mint" to 0xFF5CE1A6L,
            "Amber" to 0xFFFFC164L,
            "Rose" to 0xFFFF7A98L,
            "White" to 0xFFFFFFFFL,
        )
    }
}

data class MusicConfig(
    val enabled: Boolean = false,
    val path: String? = null,
    val label: String? = null,
    val volume: Float = 0.7f,
)

data class WatermarkConfig(
    val enabled: Boolean = false,
    val mediaType: TileMediaType = TileMediaType.IMAGE,
    val path: String? = null,
    val posX: Float = 0.96f,   // 0.0 (left) .. 1.0 (right)
    val posY: Float = 0.94f,   // 0.0 (top) .. 1.0 (bottom)
    val sizeDp: Float = 68f,   // 32 .. 180
    val alpha: Float = 0.85f,  // 0.15 .. 1.0
    val videoWaitEnabled: Boolean = false, // OFF by default
    val videoWaitSeconds: Int = 3,         // 1 .. 30
)

data class DockStyleConfig(
    val bgColorArgb: Long = DEFAULT_BG_COLOR,
    val bgAlpha: Float = 0.86f,            // 0.25 .. 1.0
    val borderColorArgb: Long = DEFAULT_BORDER_COLOR,
) {
    companion object {
        const val DEFAULT_BG_COLOR = 0xFF1A1D24L
        const val DEFAULT_BORDER_COLOR = 0xFF3E4554L
        val BG_PRESET_COLORS: List<Pair<String, Long>> = listOf(
            "Charcoal" to 0xFF1A1D24L,
            "Black" to 0xFF090A0DL,
            "Navy" to 0xFF122038L,
            "Violet" to 0xFF231838L,
            "Emerald" to 0xFF102A24L,
            "Crimson" to 0xFF32161DL,
            "Slate" to 0xFF333B48L,
            "Frost" to 0xFFE6ECF5L,
        )
        val BORDER_PRESET_COLORS: List<Pair<String, Long>> = listOf(
            "Subtle" to 0xFF3E4554L,
            "Cyan" to 0xFF7FD9FFL,
            "Blue" to 0xFF4F8CFFL,
            "Violet" to 0xFFB388FFL,
            "Mint" to 0xFF5CE1A6L,
            "Amber" to 0xFFFFC164L,
            "Rose" to 0xFFFF7A98L,
            "White" to 0xFFFFFFFFL,
        )
    }
}

enum class BackgroundMode(val storageValue: String) {
    DEFAULT("DEFAULT"),
    COLOR("COLOR"),
    IMAGE("IMAGE"),
    VIDEO("VIDEO");

    companion object {
        fun fromStorage(value: String?): BackgroundMode =
            entries.firstOrNull { it.storageValue == value } ?: DEFAULT
    }
}

enum class OrientationMode(val storageValue: String) {
    LANDSCAPE("LANDSCAPE"),
    PORTRAIT("PORTRAIT"),
    AUTO("AUTO");

    companion object {
        fun fromStorage(value: String?): OrientationMode =
            entries.firstOrNull { it.storageValue == value } ?: LANDSCAPE
    }
}

data class BackgroundConfig(
    val mode: BackgroundMode = BackgroundMode.DEFAULT,
    val colorArgb: Long = DEFAULT_BG_COLOR,
    val mediaPath: String? = null,
    val videoAudioEnabled: Boolean = false,
    val videoVolume: Float = 0.8f,
) {
    val effectiveVideoVolume: Float
        get() = if (mode == BackgroundMode.VIDEO && videoAudioEnabled) videoVolume.coerceIn(0f, 1f) else 0f

    companion object {
        const val DEFAULT_BG_COLOR = 0xFF121419L
        val PRESET_COLORS: List<Pair<String, Long>> = listOf(
            "Obsidian" to 0xFF0A0B0EL,
            "Charcoal" to 0xFF1F2229L,
            "Midnight" to 0xFF0F1B33L,
            "Ocean" to 0xFF0D2B38L,
            "Emerald" to 0xFF0E2920L,
            "Plum" to 0xFF281333L,
            "Crimson" to 0xFF2E1219L,
            "Slate" to 0xFF2E3540L,
        )
    }
}

data class PressToPlayConfig(
    val enabled: Boolean = true,
    val text: String = DEFAULT_TEXT,
    val colorArgb: Long = DEFAULT_COLOR,
) {
    companion object {
        const val DEFAULT_TEXT = "Press to play."
        const val DEFAULT_COLOR = 0xFFFFFFFFL
        val PRESET_COLORS: List<Pair<String, Long>> = listOf(
            "White" to 0xFFFFFFFFL,
            "Cyan" to 0xFF7FD9FFL,
            "Blue" to 0xFF4F8CFFL,
            "Violet" to 0xFFB388FFL,
            "Mint" to 0xFF5CE1A6L,
            "Amber" to 0xFFFFC164L,
            "Rose" to 0xFFFF7A98L,
            "Coral" to 0xFFFF6E54L,
        )
    }
}

data class AppDrawerButtonConfig(
    val enabled: Boolean = true,
    val posX: Float = DEFAULT_POS_X,
    val posY: Float = DEFAULT_POS_Y,
) {
    companion object {
        const val DEFAULT_POS_X = 0.90f
        const val DEFAULT_POS_Y = 0.78f
    }
}

data class StatusOverlayConfig(
    val enabled: Boolean = false,
    val use24Hour: Boolean = true,
    val showBatteryPercent: Boolean = false,
)

class LauncherPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _setupCompleted = MutableStateFlow(prefs.getBoolean(KEY_SETUP_COMPLETED, false))
    val setupCompleted: StateFlow<Boolean> = _setupCompleted.asStateFlow()

    private val _arcadeModeEnabled = MutableStateFlow(prefs.getBoolean(KEY_ARCADE_MODE, true))
    val arcadeModeEnabled: StateFlow<Boolean> = _arcadeModeEnabled.asStateFlow()

    private val _arcadeAppLimit = MutableStateFlow(
        prefs.getInt(KEY_ARCADE_APP_LIMIT, ARCADE_MAX_TILES).coerceIn(ARCADE_MIN_TILES, ARCADE_MAX_TILES),
    )
    val arcadeAppLimit: StateFlow<Int> = _arcadeAppLimit.asStateFlow()

    private val _gridColumns = MutableStateFlow(
        prefs.getInt(KEY_GRID_COLUMNS, DEFAULT_GRID_COLUMNS).coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS),
    )
    val gridColumns: StateFlow<Int> = _gridColumns.asStateFlow()

    private val _iconScale = MutableStateFlow(
        prefs.getFloat(KEY_ICON_SCALE, DEFAULT_ICON_SCALE).coerceIn(MIN_ICON_SCALE, MAX_ICON_SCALE),
    )
    val iconScale: StateFlow<Float> = _iconScale.asStateFlow()

    private val _glowConfig = MutableStateFlow(
        GlowConfig(
            enabled = prefs.getBoolean(KEY_GLOW_ENABLED, true),
            colorArgb = prefs.getLong(KEY_GLOW_COLOR, GlowConfig.DEFAULT_GLOW_COLOR),
            strength = prefs.getFloat(KEY_GLOW_STRENGTH, 1.0f).coerceIn(0.2f, 2.0f),
            spread = prefs.getFloat(KEY_GLOW_SPREAD, 1.0f).coerceIn(0.5f, 1.8f),
        ),
    )
    val glowConfig: StateFlow<GlowConfig> = _glowConfig.asStateFlow()

    // Brand new optional modes — ALL OFF by default
    private val _showLabels = MutableStateFlow(prefs.getBoolean(KEY_SHOW_LABELS, false))
    val showLabels: StateFlow<Boolean> = _showLabels.asStateFlow()

    private val _dockEnabled = MutableStateFlow(prefs.getBoolean(KEY_DOCK_ENABLED, false))
    val dockEnabled: StateFlow<Boolean> = _dockEnabled.asStateFlow()

    private val _dockLimit = MutableStateFlow(
        prefs.getInt(KEY_DOCK_LIMIT, DEFAULT_DOCK_LIMIT).coerceIn(MIN_DOCK_LIMIT, MAX_DOCK_LIMIT),
    )
    val dockLimit: StateFlow<Int> = _dockLimit.asStateFlow()

    private val _dockStyleConfig = MutableStateFlow(
        DockStyleConfig(
            bgColorArgb = prefs.getLong(KEY_DOCK_BG_COLOR, DockStyleConfig.DEFAULT_BG_COLOR),
            bgAlpha = prefs.getFloat(KEY_DOCK_BG_ALPHA, 0.86f).coerceIn(0.25f, 1.0f),
            borderColorArgb = prefs.getLong(KEY_DOCK_BORDER_COLOR, DockStyleConfig.DEFAULT_BORDER_COLOR),
        ),
    )
    val dockStyleConfig: StateFlow<DockStyleConfig> = _dockStyleConfig.asStateFlow()

    private val _globalIconPack = MutableStateFlow(prefs.getString(KEY_GLOBAL_ICON_PACK, null))
    val globalIconPack: StateFlow<String?> = _globalIconPack.asStateFlow()

    private val _customFontPath = MutableStateFlow(prefs.getString(KEY_CUSTOM_FONT_PATH, null))
    val customFontPath: StateFlow<String?> = _customFontPath.asStateFlow()

    private val _customFontLabel = MutableStateFlow(prefs.getString(KEY_CUSTOM_FONT_LABEL, null))
    val customFontLabel: StateFlow<String?> = _customFontLabel.asStateFlow()

    private val _homeWidgetsEnabled = MutableStateFlow(prefs.getBoolean(KEY_HOME_WIDGETS_ENABLED, false))
    val homeWidgetsEnabled: StateFlow<Boolean> = _homeWidgetsEnabled.asStateFlow()

    private val _playStoreWidgetEnabled = MutableStateFlow(prefs.getBoolean(KEY_PLAY_STORE_WIDGET_ENABLED, false))
    val playStoreWidgetEnabled: StateFlow<Boolean> = _playStoreWidgetEnabled.asStateFlow()

    private val _playStoreWidgetTargetPackage = MutableStateFlow(prefs.getString(KEY_PLAY_STORE_WIDGET_TARGET_PKG, null))
    val playStoreWidgetTargetPackage: StateFlow<String?> = _playStoreWidgetTargetPackage.asStateFlow()

    private val _playStoreWidgetTargetLabel = MutableStateFlow(prefs.getString(KEY_PLAY_STORE_WIDGET_TARGET_LABEL, null))
    val playStoreWidgetTargetLabel: StateFlow<String?> = _playStoreWidgetTargetLabel.asStateFlow()

    private val _appSettingsWidgetEnabled = MutableStateFlow(prefs.getBoolean(KEY_APP_SETTINGS_WIDGET_ENABLED, false))
    val appSettingsWidgetEnabled: StateFlow<Boolean> = _appSettingsWidgetEnabled.asStateFlow()

    private val _androidSettingsWidgetEnabled = MutableStateFlow(prefs.getBoolean(KEY_ANDROID_SETTINGS_WIDGET_ENABLED, false))
    val androidSettingsWidgetEnabled: StateFlow<Boolean> = _androidSettingsWidgetEnabled.asStateFlow()

    private val _switchModeEnabled = MutableStateFlow(prefs.getBoolean(KEY_SWITCH_MODE_ENABLED, false))
    val switchModeEnabled: StateFlow<Boolean> = _switchModeEnabled.asStateFlow()

    private val _newSearchStyleEnabled = MutableStateFlow(prefs.getBoolean(KEY_NEW_SEARCH_STYLE_ENABLED, false))
    val newSearchStyleEnabled: StateFlow<Boolean> = _newSearchStyleEnabled.asStateFlow()

    private val _webSearchEnabled = MutableStateFlow(prefs.getBoolean(KEY_WEB_SEARCH_ENABLED, false))
    val webSearchEnabled: StateFlow<Boolean> = _webSearchEnabled.asStateFlow()

    private val _orientationMode = MutableStateFlow(
        OrientationMode.fromStorage(prefs.getString(KEY_ORIENTATION_MODE, OrientationMode.LANDSCAPE.storageValue)),
    )
    val orientationMode: StateFlow<OrientationMode> = _orientationMode.asStateFlow()

    private val _hiddenPackages = MutableStateFlow(
        prefs.getStringSet(KEY_HIDDEN_PACKAGES, emptySet())?.toSet() ?: emptySet(),
    )
    val hiddenPackages: StateFlow<Set<String>> = _hiddenPackages.asStateFlow()

    private val _backgroundConfig = MutableStateFlow(
        BackgroundConfig(
            mode = BackgroundMode.fromStorage(prefs.getString(KEY_BG_MODE, BackgroundMode.DEFAULT.storageValue)),
            colorArgb = prefs.getLong(KEY_BG_COLOR, BackgroundConfig.DEFAULT_BG_COLOR),
            mediaPath = prefs.getString(KEY_BG_MEDIA_PATH, null),
            videoAudioEnabled = prefs.getBoolean(KEY_BG_VIDEO_AUDIO_ENABLED, false),
            videoVolume = prefs.getFloat(KEY_BG_VIDEO_VOLUME, 0.8f).coerceIn(0f, 1f),
        ),
    )
    val backgroundConfig: StateFlow<BackgroundConfig> = _backgroundConfig.asStateFlow()

    private val _musicConfig = MutableStateFlow(
        MusicConfig(
            enabled = prefs.getBoolean(KEY_MUSIC_ENABLED, false),
            path = prefs.getString(KEY_MUSIC_PATH, null),
            label = prefs.getString(KEY_MUSIC_LABEL, null),
            volume = prefs.getFloat(KEY_MUSIC_VOLUME, 0.7f).coerceIn(0f, 1f),
        ),
    )
    val musicConfig: StateFlow<MusicConfig> = _musicConfig.asStateFlow()

    private val _watermarkConfig = MutableStateFlow(
        WatermarkConfig(
            enabled = prefs.getBoolean(KEY_WM_ENABLED, false),
            mediaType = TileMediaType.fromStorage(prefs.getString(KEY_WM_TYPE, TileMediaType.IMAGE.storageValue)),
            path = prefs.getString(KEY_WM_PATH, null),
            posX = prefs.getFloat(KEY_WM_X, 0.96f).coerceIn(0f, 1f),
            posY = prefs.getFloat(KEY_WM_Y, 0.94f).coerceIn(0f, 1f),
            sizeDp = prefs.getFloat(KEY_WM_SIZE, 68f).coerceIn(32f, 180f),
            alpha = prefs.getFloat(KEY_WM_ALPHA, 0.85f).coerceIn(0.15f, 1f),
            videoWaitEnabled = prefs.getBoolean(KEY_WM_WAIT_ENABLED, false),
            videoWaitSeconds = prefs.getInt(KEY_WM_WAIT_SECONDS, DEFAULT_VIDEO_WAIT_SECONDS)
                .coerceIn(MIN_VIDEO_WAIT_SECONDS, MAX_VIDEO_WAIT_SECONDS),
        ),
    )
    val watermarkConfig: StateFlow<WatermarkConfig> = _watermarkConfig.asStateFlow()

    private val _pressToPlayConfig = MutableStateFlow(
        PressToPlayConfig(
            enabled = prefs.getBoolean(KEY_PTP_ENABLED, true),
            text = prefs.getString(KEY_PTP_TEXT, PressToPlayConfig.DEFAULT_TEXT)
                ?.takeIf { it.isNotBlank() } ?: PressToPlayConfig.DEFAULT_TEXT,
            colorArgb = prefs.getLong(KEY_PTP_COLOR, PressToPlayConfig.DEFAULT_COLOR),
        ),
    )
    val pressToPlayConfig: StateFlow<PressToPlayConfig> = _pressToPlayConfig.asStateFlow()

    private val _appDrawerButtonConfig = MutableStateFlow(
        AppDrawerButtonConfig(
            enabled = prefs.getBoolean(KEY_APP_DRAWER_BTN_ENABLED, true),
            posX = prefs.getFloat(KEY_APP_DRAWER_BTN_X, AppDrawerButtonConfig.DEFAULT_POS_X).coerceIn(0f, 1f),
            posY = prefs.getFloat(KEY_APP_DRAWER_BTN_Y, AppDrawerButtonConfig.DEFAULT_POS_Y).coerceIn(0f, 1f),
        ),
    )
    val appDrawerButtonConfig: StateFlow<AppDrawerButtonConfig> = _appDrawerButtonConfig.asStateFlow()

    private val _statusOverlayConfig = MutableStateFlow(
        StatusOverlayConfig(
            enabled = prefs.getBoolean(KEY_STATUS_OVERLAY_ENABLED, false),
            use24Hour = prefs.getBoolean(KEY_STATUS_OVERLAY_24H, true),
            showBatteryPercent = prefs.getBoolean(KEY_STATUS_OVERLAY_SHOW_PERCENT, false),
        ),
    )
    val statusOverlayConfig: StateFlow<StatusOverlayConfig> = _statusOverlayConfig.asStateFlow()

    private val _tapToFocusEnabled = MutableStateFlow(prefs.getBoolean(KEY_TAP_TO_FOCUS_ENABLED, false))
    val tapToFocusEnabled: StateFlow<Boolean> = _tapToFocusEnabled.asStateFlow()

    private val _whatsNewEnabled = MutableStateFlow(prefs.getBoolean(KEY_WHATS_NEW_ENABLED, true))
    val whatsNewEnabled: StateFlow<Boolean> = _whatsNewEnabled.asStateFlow()

    private val _lastSeenWhatsNewVersion = MutableStateFlow(prefs.getInt(KEY_LAST_SEEN_WHATS_NEW_VERSION, 0))
    val lastSeenWhatsNewVersion: StateFlow<Int> = _lastSeenWhatsNewVersion.asStateFlow()

    fun setSetupCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_SETUP_COMPLETED, completed).apply()
        _setupCompleted.value = completed
    }

    fun setArcadeModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ARCADE_MODE, enabled).apply()
        _arcadeModeEnabled.value = enabled
    }

    fun setArcadeAppLimit(limit: Int) {
        val clamped = limit.coerceIn(ARCADE_MIN_TILES, ARCADE_MAX_TILES)
        prefs.edit().putInt(KEY_ARCADE_APP_LIMIT, clamped).apply()
        _arcadeAppLimit.value = clamped
    }

    fun setGridColumns(columns: Int) {
        val clamped = columns.coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS)
        prefs.edit().putInt(KEY_GRID_COLUMNS, clamped).apply()
        _gridColumns.value = clamped
    }

    fun setIconScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_ICON_SCALE, MAX_ICON_SCALE)
        prefs.edit().putFloat(KEY_ICON_SCALE, clamped).apply()
        _iconScale.value = clamped
    }

    fun updateGlowConfig(config: GlowConfig) {
        val normalized = config.copy(
            strength = config.strength.coerceIn(0.2f, 2.0f),
            spread = config.spread.coerceIn(0.5f, 1.8f),
        )
        prefs.edit()
            .putBoolean(KEY_GLOW_ENABLED, normalized.enabled)
            .putLong(KEY_GLOW_COLOR, normalized.colorArgb)
            .putFloat(KEY_GLOW_STRENGTH, normalized.strength)
            .putFloat(KEY_GLOW_SPREAD, normalized.spread)
            .apply()
        _glowConfig.value = normalized
    }

    fun setShowLabels(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_LABELS, enabled).apply()
        _showLabels.value = enabled
    }

    fun setDockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DOCK_ENABLED, enabled).apply()
        _dockEnabled.value = enabled
    }

    fun setDockLimit(limit: Int) {
        val clamped = limit.coerceIn(MIN_DOCK_LIMIT, MAX_DOCK_LIMIT)
        prefs.edit().putInt(KEY_DOCK_LIMIT, clamped).apply()
        _dockLimit.value = clamped
    }

    fun setGlobalIconPack(packageName: String?) {
        val clean = packageName?.takeIf { it.isNotBlank() }
        prefs.edit().putString(KEY_GLOBAL_ICON_PACK, clean).apply()
        _globalIconPack.value = clean
    }

    fun setCustomFont(path: String?, label: String?) {
        val cleanPath = path?.takeIf { it.isNotBlank() }
        val cleanLabel = label?.takeIf { it.isNotBlank() }
        prefs.edit()
            .putString(KEY_CUSTOM_FONT_PATH, cleanPath)
            .putString(KEY_CUSTOM_FONT_LABEL, cleanLabel)
            .apply()
        _customFontPath.value = cleanPath
        _customFontLabel.value = cleanLabel
    }

    fun setHomeWidgetsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HOME_WIDGETS_ENABLED, enabled).apply()
        _homeWidgetsEnabled.value = enabled
    }

    fun setPlayStoreWidgetEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PLAY_STORE_WIDGET_ENABLED, enabled).apply()
        _playStoreWidgetEnabled.value = enabled
    }

    fun setPlayStoreWidgetTarget(packageName: String?, label: String?) {
        val cleanPkg = packageName?.takeIf { it.isNotBlank() }
        val cleanLabel = label?.takeIf { it.isNotBlank() }
        prefs.edit()
            .putString(KEY_PLAY_STORE_WIDGET_TARGET_PKG, cleanPkg)
            .putString(KEY_PLAY_STORE_WIDGET_TARGET_LABEL, cleanLabel)
            .apply()
        _playStoreWidgetTargetPackage.value = cleanPkg
        _playStoreWidgetTargetLabel.value = cleanLabel
    }

    fun setAppSettingsWidgetEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_APP_SETTINGS_WIDGET_ENABLED, enabled).apply()
        _appSettingsWidgetEnabled.value = enabled
    }

    fun setAndroidSettingsWidgetEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANDROID_SETTINGS_WIDGET_ENABLED, enabled).apply()
        _androidSettingsWidgetEnabled.value = enabled
    }

    fun setSwitchModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SWITCH_MODE_ENABLED, enabled).apply()
        _switchModeEnabled.value = enabled
    }

    fun setNewSearchStyleEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NEW_SEARCH_STYLE_ENABLED, enabled).apply()
        _newSearchStyleEnabled.value = enabled
    }

    fun setWebSearchEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WEB_SEARCH_ENABLED, enabled).apply()
        _webSearchEnabled.value = enabled
    }

    fun setOrientationMode(mode: OrientationMode) {
        prefs.edit().putString(KEY_ORIENTATION_MODE, mode.storageValue).apply()
        _orientationMode.value = mode
    }

    fun updateDockStyleConfig(config: DockStyleConfig) {
        val normalized = config.copy(bgAlpha = config.bgAlpha.coerceIn(0.25f, 1.0f))
        prefs.edit()
            .putLong(KEY_DOCK_BG_COLOR, normalized.bgColorArgb)
            .putFloat(KEY_DOCK_BG_ALPHA, normalized.bgAlpha)
            .putLong(KEY_DOCK_BORDER_COLOR, normalized.borderColorArgb)
            .apply()
        _dockStyleConfig.value = normalized
    }

    fun updateBackgroundConfig(config: BackgroundConfig) {
        val normalized = config.copy(videoVolume = config.videoVolume.coerceIn(0f, 1f))
        prefs.edit()
            .putString(KEY_BG_MODE, normalized.mode.storageValue)
            .putLong(KEY_BG_COLOR, normalized.colorArgb)
            .putString(KEY_BG_MEDIA_PATH, normalized.mediaPath)
            .putBoolean(KEY_BG_VIDEO_AUDIO_ENABLED, normalized.videoAudioEnabled)
            .putFloat(KEY_BG_VIDEO_VOLUME, normalized.videoVolume)
            .apply()
        _backgroundConfig.value = normalized
    }

    fun updateMusicConfig(config: MusicConfig) {
        val normalized = config.copy(volume = config.volume.coerceIn(0f, 1f))
        prefs.edit()
            .putBoolean(KEY_MUSIC_ENABLED, normalized.enabled)
            .putString(KEY_MUSIC_PATH, normalized.path)
            .putString(KEY_MUSIC_LABEL, normalized.label)
            .putFloat(KEY_MUSIC_VOLUME, normalized.volume)
            .apply()
        _musicConfig.value = normalized
    }

    fun updateWatermarkConfig(config: WatermarkConfig) {
        val normalized = config.copy(
            posX = config.posX.coerceIn(0f, 1f),
            posY = config.posY.coerceIn(0f, 1f),
            sizeDp = config.sizeDp.coerceIn(32f, 180f),
            alpha = config.alpha.coerceIn(0.15f, 1f),
            videoWaitSeconds = config.videoWaitSeconds.coerceIn(MIN_VIDEO_WAIT_SECONDS, MAX_VIDEO_WAIT_SECONDS),
        )
        prefs.edit()
            .putBoolean(KEY_WM_ENABLED, normalized.enabled)
            .putString(KEY_WM_TYPE, normalized.mediaType.storageValue)
            .putString(KEY_WM_PATH, normalized.path)
            .putFloat(KEY_WM_X, normalized.posX)
            .putFloat(KEY_WM_Y, normalized.posY)
            .putFloat(KEY_WM_SIZE, normalized.sizeDp)
            .putFloat(KEY_WM_ALPHA, normalized.alpha)
            .putBoolean(KEY_WM_WAIT_ENABLED, normalized.videoWaitEnabled)
            .putInt(KEY_WM_WAIT_SECONDS, normalized.videoWaitSeconds)
            .apply()
        _watermarkConfig.value = normalized
    }

    fun hidePackage(packageName: String) {
        if (packageName.isBlank()) return
        val next = _hiddenPackages.value + packageName
        prefs.edit().putStringSet(KEY_HIDDEN_PACKAGES, HashSet(next)).apply()
        _hiddenPackages.value = next
    }

    fun unhidePackage(packageName: String) {
        if (packageName.isBlank() || packageName !in _hiddenPackages.value) return
        val next = _hiddenPackages.value - packageName
        prefs.edit().putStringSet(KEY_HIDDEN_PACKAGES, HashSet(next)).apply()
        _hiddenPackages.value = next
    }

    fun updatePressToPlayConfig(config: PressToPlayConfig) {
        val normalized = config.copy(
            text = config.text.ifBlank { PressToPlayConfig.DEFAULT_TEXT },
        )
        prefs.edit()
            .putBoolean(KEY_PTP_ENABLED, normalized.enabled)
            .putString(KEY_PTP_TEXT, normalized.text)
            .putLong(KEY_PTP_COLOR, normalized.colorArgb)
            .apply()
        _pressToPlayConfig.value = normalized
    }

    fun resetPressToPlayConfig() {
        updatePressToPlayConfig(PressToPlayConfig())
    }

    fun updateAppDrawerButtonConfig(config: AppDrawerButtonConfig) {
        val normalized = config.copy(
            posX = config.posX.coerceIn(0f, 1f),
            posY = config.posY.coerceIn(0f, 1f),
        )
        prefs.edit()
            .putBoolean(KEY_APP_DRAWER_BTN_ENABLED, normalized.enabled)
            .putFloat(KEY_APP_DRAWER_BTN_X, normalized.posX)
            .putFloat(KEY_APP_DRAWER_BTN_Y, normalized.posY)
            .apply()
        _appDrawerButtonConfig.value = normalized
    }

    fun resetAppDrawerButtonPosition() {
        updateAppDrawerButtonConfig(
            _appDrawerButtonConfig.value.copy(
                posX = AppDrawerButtonConfig.DEFAULT_POS_X,
                posY = AppDrawerButtonConfig.DEFAULT_POS_Y,
            ),
        )
    }

    fun updateStatusOverlayConfig(config: StatusOverlayConfig) {
        prefs.edit()
            .putBoolean(KEY_STATUS_OVERLAY_ENABLED, config.enabled)
            .putBoolean(KEY_STATUS_OVERLAY_24H, config.use24Hour)
            .putBoolean(KEY_STATUS_OVERLAY_SHOW_PERCENT, config.showBatteryPercent)
            .apply()
        _statusOverlayConfig.value = config
    }

    fun setTapToFocusEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TAP_TO_FOCUS_ENABLED, enabled).apply()
        _tapToFocusEnabled.value = enabled
    }

    fun setWhatsNewEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WHATS_NEW_ENABLED, enabled).apply()
        _whatsNewEnabled.value = enabled
    }

    fun markWhatsNewSeen(version: Int = CURRENT_WHATS_NEW_VERSION) {
        prefs.edit().putInt(KEY_LAST_SEEN_WHATS_NEW_VERSION, version).apply()
        _lastSeenWhatsNewVersion.value = version
    }

    companion object {
        private const val PREFS_NAME = "arcade_desk_prefs"
        private const val KEY_SETUP_COMPLETED = "setup_completed"
        private const val KEY_HIDDEN_PACKAGES = "hidden_packages"
        private const val KEY_ARCADE_MODE = "arcade_mode_enabled"
        private const val KEY_ARCADE_APP_LIMIT = "arcade_app_limit"
        private const val KEY_GRID_COLUMNS = "grid_columns"
        private const val KEY_ICON_SCALE = "icon_scale"
        private const val KEY_GLOW_ENABLED = "glow_enabled"
        private const val KEY_GLOW_COLOR = "glow_color"
        private const val KEY_GLOW_STRENGTH = "glow_strength"
        private const val KEY_GLOW_SPREAD = "glow_spread"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_DOCK_ENABLED = "dock_enabled"
        private const val KEY_DOCK_LIMIT = "dock_limit"
        private const val KEY_DOCK_BG_COLOR = "dock_bg_color"
        private const val KEY_DOCK_BG_ALPHA = "dock_bg_alpha"
        private const val KEY_DOCK_BORDER_COLOR = "dock_border_color"
        private const val KEY_GLOBAL_ICON_PACK = "global_icon_pack"
        private const val KEY_CUSTOM_FONT_PATH = "custom_font_path"
        private const val KEY_CUSTOM_FONT_LABEL = "custom_font_label"
        private const val KEY_HOME_WIDGETS_ENABLED = "home_widgets_enabled"
        private const val KEY_PLAY_STORE_WIDGET_ENABLED = "play_store_widget_enabled"
        private const val KEY_PLAY_STORE_WIDGET_TARGET_PKG = "play_store_widget_target_pkg"
        private const val KEY_PLAY_STORE_WIDGET_TARGET_LABEL = "play_store_widget_target_label"
        private const val KEY_APP_SETTINGS_WIDGET_ENABLED = "app_settings_widget_enabled"
        private const val KEY_ANDROID_SETTINGS_WIDGET_ENABLED = "android_settings_widget_enabled"
        private const val KEY_SWITCH_MODE_ENABLED = "switch_mode_enabled"
        private const val KEY_NEW_SEARCH_STYLE_ENABLED = "new_search_style_enabled"
        private const val KEY_WEB_SEARCH_ENABLED = "web_search_enabled"
        private const val KEY_ORIENTATION_MODE = "orientation_mode"
        private const val KEY_BG_MODE = "background_mode"
        private const val KEY_BG_COLOR = "background_color"
        private const val KEY_BG_MEDIA_PATH = "background_media_path"
        private const val KEY_BG_VIDEO_AUDIO_ENABLED = "background_video_audio_enabled"
        private const val KEY_BG_VIDEO_VOLUME = "background_video_volume"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_MUSIC_PATH = "music_path"
        private const val KEY_MUSIC_LABEL = "music_label"
        private const val KEY_MUSIC_VOLUME = "music_volume"
        private const val KEY_WM_ENABLED = "watermark_enabled"
        private const val KEY_WM_TYPE = "watermark_type"
        private const val KEY_WM_PATH = "watermark_path"
        private const val KEY_WM_X = "watermark_pos_x"
        private const val KEY_WM_Y = "watermark_pos_y"
        private const val KEY_WM_SIZE = "watermark_size_dp"
        private const val KEY_WM_ALPHA = "watermark_alpha"
        private const val KEY_WM_WAIT_ENABLED = "watermark_video_wait_enabled"
        private const val KEY_WM_WAIT_SECONDS = "watermark_video_wait_seconds"
        private const val KEY_PTP_ENABLED = "press_to_play_enabled"
        private const val KEY_PTP_TEXT = "press_to_play_text"
        private const val KEY_PTP_COLOR = "press_to_play_color"
        private const val KEY_APP_DRAWER_BTN_ENABLED = "app_drawer_btn_enabled"
        private const val KEY_APP_DRAWER_BTN_X = "app_drawer_btn_x"
        private const val KEY_APP_DRAWER_BTN_Y = "app_drawer_btn_y"
        private const val KEY_STATUS_OVERLAY_ENABLED = "status_overlay_enabled"
        private const val KEY_STATUS_OVERLAY_24H = "status_overlay_24h"
        private const val KEY_STATUS_OVERLAY_SHOW_PERCENT = "status_overlay_show_percent"
        private const val KEY_TAP_TO_FOCUS_ENABLED = "tap_to_focus_enabled"
        private const val KEY_WHATS_NEW_ENABLED = "whats_new_enabled"
        private const val KEY_LAST_SEEN_WHATS_NEW_VERSION = "last_seen_whats_new_version"
        const val CURRENT_WHATS_NEW_VERSION = 1
        const val ARCADE_MIN_TILES = 1
        const val ARCADE_MAX_TILES = 8
        const val MIN_GRID_COLUMNS = 1
        const val MAX_GRID_COLUMNS = 6
        const val DEFAULT_GRID_COLUMNS = 4
        const val MIN_ICON_SCALE = 0.6f
        const val MAX_ICON_SCALE = 1.45f
        const val DEFAULT_ICON_SCALE = 1.0f
        const val MIN_DOCK_LIMIT = 1
        const val MAX_DOCK_LIMIT = 10
        const val DEFAULT_DOCK_LIMIT = 4
        const val MIN_VIDEO_WAIT_SECONDS = 1
        const val MAX_VIDEO_WAIT_SECONDS = 30
        const val DEFAULT_VIDEO_WAIT_SECONDS = 3
    }
}
