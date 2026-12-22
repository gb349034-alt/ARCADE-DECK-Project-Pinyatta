package com.example.data

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val isEmulator: Boolean = false,
    val cachedIconPath: String? = null,
)

data class ShortcutCreatorInfo(
    val componentName: ComponentName,
    val packageName: String,
    val appLabel: String,
    val shortcutLabel: String,
    val icon: Drawable?,
    val isEmulator: Boolean,
    val cachedIconPath: String? = null,
)

data class AppShortcutInfo(
    val shortcutId: String,
    val packageName: String,
    val label: String,
    val appLabel: String,
    val icon: Drawable?,
    val isEmulator: Boolean,
    val cachedIconPath: String? = null,
)

class InstalledAppRepository(
    private val context: Context,
    private val mediaStorage: MediaStorage = MediaStorage(context.applicationContext),
) {
    private val packageManager: PackageManager = context.packageManager

    fun loadCachedAppIconPaths(): Map<String, String> = mediaStorage.loadAllCachedAppIconPaths()

    suspend fun loadLaunchableApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        resolveInfos
            .asSequence()
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == myPkg) return@mapNotNull null
                val label = runCatching { info.loadLabel(packageManager).toString() }
                    .getOrDefault(pkg)
                    .ifBlank { pkg }
                val lastUpdateTime = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)).lastUpdateTime
                    } else {
                        @Suppress("DEPRECATION")
                        packageManager.getPackageInfo(pkg, 0).lastUpdateTime
                    }
                }.getOrDefault(0L)

                // Reuse saved disk icon for unchanged apps; only extract & save newly installed/updated apps
                val existingCachedPath = mediaStorage.getUpToDateCachedAppIconPath(pkg, lastUpdateTime)
                val loadedDrawable: Drawable?
                val cachedPath: String?
                if (existingCachedPath != null) {
                    loadedDrawable = null
                    cachedPath = existingCachedPath
                } else {
                    loadedDrawable = runCatching { info.loadIcon(packageManager) }.getOrNull()
                    cachedPath = mediaStorage.saveAppIconToCacheSync(pkg, loadedDrawable, lastUpdateTime)
                }

                InstalledApp(
                    packageName = pkg,
                    label = label,
                    icon = loadedDrawable,
                    isEmulator = isLikelyEmulator(pkg, label),
                    cachedIconPath = cachedPath,
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    suspend fun loadLegacyShortcutCreators(): List<ShortcutCreatorInfo> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_CREATE_SHORTCUT)
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        val cachedPaths = mediaStorage.loadAllCachedAppIconPaths()
        resolveInfos
            .asSequence()
            .mapNotNull { info ->
                val act = info.activityInfo ?: return@mapNotNull null
                if (act.packageName == myPkg) return@mapNotNull null
                val appLabel = runCatching {
                    val ai = packageManager.getApplicationInfo(act.packageName, 0)
                    packageManager.getApplicationLabel(ai).toString()
                }.getOrDefault(act.packageName)
                val shortcutLabel = runCatching { info.loadLabel(packageManager).toString() }
                    .getOrDefault(appLabel)
                    .ifBlank { appLabel }
                val icon = runCatching { info.loadIcon(packageManager) }.getOrNull()
                ShortcutCreatorInfo(
                    componentName = ComponentName(act.packageName, act.name),
                    packageName = act.packageName,
                    appLabel = appLabel,
                    shortcutLabel = shortcutLabel,
                    icon = icon,
                    isEmulator = isLikelyEmulator(act.packageName, appLabel),
                    cachedIconPath = cachedPaths[act.packageName],
                )
            }
            .sortedWith(
                compareByDescending<ShortcutCreatorInfo> { it.isEmulator }
                    .thenBy { it.appLabel.lowercase() }
                    .thenBy { it.shortcutLabel.lowercase() },
            )
            .toList()
    }

    suspend fun loadPinnedAppShortcuts(installedApps: List<InstalledApp>): List<AppShortcutInfo> =
        withContext(Dispatchers.IO) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return@withContext emptyList()
            val launcherApps = context.getSystemService(LauncherApps::class.java) ?: return@withContext emptyList()
            if (!launcherApps.hasShortcutHostPermission()) return@withContext emptyList()

            val results = mutableListOf<AppShortcutInfo>()
            val query = LauncherApps.ShortcutQuery().apply {
                setQueryFlags(
                    LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                        LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
                )
            }
            val user = Process.myUserHandle()
            val appLabels = installedApps.associateBy { it.packageName }

            installedApps.forEach { app ->
                runCatching {
                    query.setPackage(app.packageName)
                    val shortcuts = launcherApps.getShortcuts(query, user) ?: return@runCatching
                    shortcuts.forEach { sc ->
                        val label = sc.shortLabel?.toString()?.ifBlank { null }
                            ?: sc.longLabel?.toString()?.ifBlank { null }
                            ?: return@forEach
                        val icon = runCatching {
                            launcherApps.getShortcutIconDrawable(sc, context.resources.displayMetrics.densityDpi)
                        }.getOrNull() ?: app.icon
                        results += AppShortcutInfo(
                            shortcutId = sc.id,
                            packageName = sc.`package`,
                            label = label,
                            appLabel = appLabels[sc.`package`]?.label ?: app.label,
                            icon = icon,
                            isEmulator = isLikelyEmulator(sc.`package`, app.label),
                            cachedIconPath = appLabels[sc.`package`]?.cachedIconPath ?: app.cachedIconPath,
                        )
                    }
                }
            }

            results.sortedWith(
                compareByDescending<AppShortcutInfo> { it.isEmulator }
                    .thenBy { it.appLabel.lowercase() }
                    .thenBy { it.label.lowercase() },
            )
        }

    fun launchApp(packageName: String): Boolean {
        return runCatching {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                ?: return false
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun openWebsite(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val normalized = if (trimmed.contains("://")) trimmed else "https://$trimmed"
        val uri = runCatching { Uri.parse(normalized) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme != "http" && scheme != "https") return false
        return runCatching {
            val viewIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(viewIntent)
            true
        }.getOrDefault(false)
    }

    fun openPlayStore(): Boolean {
        if (launchApp("com.android.vending")) return true
        val marketOk = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.android.vending")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (marketOk) return true
        return openWebsite("https://play.google.com/store")
    }

    val ownPackageName: String
        get() = context.packageName

    fun createUninstallIntent(packageName: String): Intent {
        return Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            putExtra(Intent.EXTRA_RETURN_RESULT, false)
        }
    }

    fun openAppInfo(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun uninstallApp(packageName: String): Boolean {
        if (packageName.isBlank() || packageName == context.packageName) return false
        val pkgUri = Uri.fromParts("package", packageName, null)
        val deleteOk = runCatching {
            val intent = Intent(Intent.ACTION_DELETE, pkgUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (deleteOk) return true
        val legacyOk = runCatching {
            @Suppress("DEPRECATION")
            val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE, pkgUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (legacyOk) return true
        return openAppInfo(packageName)
    }

    fun openAndroidSettings(): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openWebSearch(query: String): Boolean {
        val clean = query.trim()
        val url = if (clean.isEmpty()) {
            "https://www.google.com"
        } else {
            "https://www.google.com/search?q=${Uri.encode(clean)}"
        }
        return openWebsite(url)
    }

    fun launchShortcutOrRom(
        packageName: String,
        shortcutId: String?,
        launchIntentUri: String?,
        romUri: String?,
        emulatorPackage: String?,
    ): Boolean {
        // 1. Android 7.1+ dynamic/manifest/pinned shortcut via LauncherApps
        if (!shortcutId.isNullOrBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            val started = runCatching {
                val launcherApps = context.getSystemService(LauncherApps::class.java)
                    ?: return@runCatching false
                launcherApps.startShortcut(packageName, shortcutId, null, null, Process.myUserHandle())
                true
            }.getOrDefault(false)
            if (started) return true
        }

        // 2. Website URL or legacy CREATE_SHORTCUT serialized Intent URI
        if (!launchIntentUri.isNullOrBlank()) {
            val trimmedUri = launchIntentUri.trim()
            if (trimmedUri.startsWith("http://", ignoreCase = true) ||
                trimmedUri.startsWith("https://", ignoreCase = true)
            ) {
                if (openWebsite(trimmedUri)) return true
            }
            val started = runCatching {
                val parsed = Intent.parseUri(trimmedUri, Intent.URI_INTENT_SCHEME)
                parsed.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(parsed)
                true
            }.getOrDefault(false)
            if (started) return true
        }

        // 3. Emulator ROM / ISO file via persistable SAF URI
        if (!romUri.isNullOrBlank()) {
            val targetPkg = emulatorPackage?.takeIf { it.isNotBlank() } ?: packageName
            val uri = runCatching { Uri.parse(romUri) }.getOrNull()
            if (uri != null) {
                val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
                    ?: guessRomMimeType(uri.toString())
                val directStarted = runCatching {
                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, mime)
                        setPackage(targetPkg)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(viewIntent)
                    true
                }.getOrDefault(false)
                if (directStarted) return true

                // Fallback: open emulator app directly if it doesn't accept ACTION_VIEW for that extension
                if (launchApp(targetPkg)) return true
            }
        }

        // 4. Standard package launch fallback
        return launchApp(packageName)
    }

    private fun guessRomMimeType(raw: String): String {
        val ext = raw.substringAfterLast('.', "").lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
    }

    fun isDefaultLauncher(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        } else {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
            resolved?.activityInfo?.packageName == context.packageName
        }
    }

    fun createRequestDefaultLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    companion object {
        private val KNOWN_EMULATOR_PREFIXES = listOf(
            "com.retroarch",
            "org.dolphinemu",
            "org.ppsspp",
            "com.github.stenzek.duckstation",
            "xyz.aethersx2",
            "org.citra",
            "io.github.lime3ds",
            "org.azahar",
            "com.dsemu.drastic",
            "me.magnum.melonds",
            "com.fastemulator",
            "com.swordfish.lemuroid",
            "it.dbtecno.pizzaboy",
            "org.mupen64plusae",
            "com.flycast",
            "org.scummvm",
            "io.recompiled.redream",
            "org.devmiyax.yabasanshioro",
            "com.magneticchen.daijishou",
            "org.es_de",
            "com.radikal.beacon",
            "com.epsxe",
            "com.explusalpha",
            "org.vita3k",
            "com.winlator",
            "org.yuzu",
            "org.sudachi",
            "com.xiaoji.egggame",
            "com.dig",
        )

        private val EMULATOR_KEYWORDS = listOf(
            "retroarch", "dolphin", "ppsspp", "duckstation", "aethersx2", "nethersx2",
            "citra", "lime3ds", "drastic", "melonds", "lemuroid", "mupen64",
            "flycast", "scummvm", "redream", "yaba", "daijisho", "es-de", "epsxe",
            "snes9x", "vita3k", "emulator", "emu", "my boy", "pizza boy",
        )

        fun isLikelyEmulator(packageName: String, label: String): Boolean {
            val pkg = packageName.lowercase()
            val lbl = label.lowercase()
            return KNOWN_EMULATOR_PREFIXES.any { pkg.startsWith(it) } ||
                EMULATOR_KEYWORDS.any { lbl.contains(it) || pkg.contains(it) }
        }
    }
}
