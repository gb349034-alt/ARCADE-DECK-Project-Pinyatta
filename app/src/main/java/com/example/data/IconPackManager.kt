package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

data class IconPackInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
)

data class IconPackIconEntry(
    val drawableName: String,
    val displayLabel: String,
)

class IconPackManager(private val context: Context) {
    private val pm: PackageManager = context.packageManager

    // packPkg -> (componentOrPkg -> drawableName)
    private val appFilterCache = ConcurrentHashMap<String, Map<String, String>>()
    // packPkg -> launchable activity component ("pkg/cls")
    private val packageComponentCache = ConcurrentHashMap<String, String>()
    // packPkg -> list of browsable drawable entries
    private val browsableCache = ConcurrentHashMap<String, List<IconPackIconEntry>>()
    // "packPkg|drawableName" -> Drawable? (wrapped via Optional-like box)
    private val resolvedCache = ConcurrentHashMap<String, CachedDrawable>()

    private data class CachedDrawable(val drawable: Drawable?)

    suspend fun loadInstalledIconPacks(): List<IconPackInfo> = withContext(Dispatchers.IO) {
        val found = linkedMapOf<String, IconPackInfo>()
        val myPkg = context.packageName
        for (action in ICON_PACK_ACTIONS) {
            val intent = Intent(action)
            val infos = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, 0)
                }
            }.getOrDefault(emptyList())

            for (info in infos) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == myPkg || found.containsKey(pkg)) continue
                val label = runCatching { info.loadLabel(pm).toString() }
                    .getOrDefault(pkg)
                    .ifBlank { pkg }
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                found[pkg] = IconPackInfo(packageName = pkg, label = label, icon = icon)
            }
        }
        found.values.sortedBy { it.label.lowercase() }
    }

    fun resolveIconForPackage(packPackage: String?, targetPackage: String): Drawable? {
        if (packPackage.isNullOrBlank()) return null
        val filter = getAppFilterMap(packPackage)
        if (filter.isEmpty()) return null

        val componentKey = packageComponentCache.getOrPut(targetPackage) {
            val launchIntent = runCatching { pm.getLaunchIntentForPackage(targetPackage) }.getOrNull()
            val comp = launchIntent?.component
            if (comp != null) "${comp.packageName}/${comp.className}" else ""
        }

        val drawableName = (if (componentKey.isNotEmpty()) filter[componentKey] else null)
            ?: filter[targetPackage]
            ?: return null

        return loadDrawableByName(packPackage, drawableName)
    }

    fun loadDrawableByName(packPackage: String, drawableName: String): Drawable? {
        if (packPackage.isBlank() || drawableName.isBlank()) return null
        val key = "$packPackage|$drawableName"
        val cached = resolvedCache[key]
        if (cached != null) return cached.drawable

        val drawable = runCatching {
            val res = pm.getResourcesForApplication(packPackage)
            val id = res.getIdentifier(drawableName, "drawable", packPackage)
                .takeIf { it != 0 }
                ?: res.getIdentifier(drawableName, "mipmap", packPackage)
            if (id != 0) {
                res.getDrawable(id, null)
            } else {
                null
            }
        }.getOrNull()

        resolvedCache[key] = CachedDrawable(drawable)
        return drawable
    }

    suspend fun loadBrowsableIcons(packPackage: String): List<IconPackIconEntry> = withContext(Dispatchers.IO) {
        browsableCache[packPackage]?.let { return@withContext it }

        val res = runCatching { pm.getResourcesForApplication(packPackage) }.getOrNull()
            ?: return@withContext emptyList()

        val names = linkedSetOf<String>()
        parseDrawableXml(res, packPackage, names)

        if (names.isEmpty()) {
            val filter = getAppFilterMap(packPackage)
            filter.values.forEach { names += it }
        }

        val entries = names
            .asSequence()
            .filter { it.isNotBlank() }
            .map { raw ->
                IconPackIconEntry(
                    drawableName = raw,
                    displayLabel = raw.replace('_', ' ')
                        .replace('-', ' ')
                        .trim()
                        .ifBlank { raw },
                )
            }
            .sortedBy { it.displayLabel.lowercase() }
            .take(MAX_BROWSABLE_ICONS)
            .toList()

        browsableCache[packPackage] = entries
        entries
    }

    suspend fun preloadAppFilter(packPackage: String?) = withContext(Dispatchers.IO) {
        if (!packPackage.isNullOrBlank()) {
            getAppFilterMap(packPackage)
        }
    }

    fun clearCache() {
        resolvedCache.clear()
        browsableCache.clear()
        appFilterCache.clear()
        packageComponentCache.clear()
    }

    private fun getAppFilterMap(packPackage: String): Map<String, String> {
        appFilterCache[packPackage]?.let { return it }
        val result = linkedMapOf<String, String>()
        runCatching {
            val res = pm.getResourcesForApplication(packPackage)
            val xmlResId = res.getIdentifier("appfilter", "xml", packPackage)
            if (xmlResId != 0) {
                val parser = res.getXml(xmlResId)
                parseAppFilterParser(parser, result)
            } else {
                res.assets.open("appfilter.xml").use { input ->
                    parseAppFilterStream(input, result)
                }
            }
        }
        appFilterCache[packPackage] = result
        return result
    }

    private fun parseAppFilterStream(input: InputStream, out: MutableMap<String, String>) {
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(input, "UTF-8")
        parseAppFilterParser(parser, out)
    }

    private fun parseAppFilterParser(parser: XmlPullParser, out: MutableMap<String, String>) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component").orEmpty()
                val drawable = parser.getAttributeValue(null, "drawable").orEmpty()
                if (component.startsWith("ComponentInfo{") && component.endsWith("}") && drawable.isNotBlank()) {
                    val inner = component.removePrefix("ComponentInfo{").removeSuffix("}")
                    out.putIfAbsent(inner, drawable)
                    val pkg = inner.substringBefore('/')
                    if (pkg.isNotBlank()) {
                        out.putIfAbsent(pkg, drawable)
                    }
                }
            }
            event = parser.next()
        }
    }

    private fun parseDrawableXml(res: Resources, packPackage: String, out: MutableSet<String>) {
        runCatching {
            val xmlResId = res.getIdentifier("drawable", "xml", packPackage)
            if (xmlResId != 0) {
                val parser = res.getXml(xmlResId)
                parseDrawableParser(parser, out)
            } else {
                res.assets.open("drawable.xml").use { input ->
                    val factory = XmlPullParserFactory.newInstance()
                    val parser = factory.newPullParser()
                    parser.setInput(input, "UTF-8")
                    parseDrawableParser(parser, out)
                }
            }
        }
    }

    private fun parseDrawableParser(parser: XmlPullParser, out: MutableSet<String>) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && out.size < MAX_BROWSABLE_ICONS * 2) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val drawable = parser.getAttributeValue(null, "drawable").orEmpty()
                if (drawable.isNotBlank()) {
                    out += drawable
                }
            }
            event = parser.next()
        }
    }

    companion object {
        private const val MAX_BROWSABLE_ICONS = 800
        private val ICON_PACK_ACTIONS = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.anddoes.launcher.THEME",
            "com.fede.launcher.THEME_ICONPACK",
            "com.gau.go.launcherex.theme",
        )
    }
}
