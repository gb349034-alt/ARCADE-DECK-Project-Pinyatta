package com.example.data

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.Drawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AvailableWidgetInfo(
    val componentName: ComponentName,
    val providerPackage: String,
    val providerClass: String,
    val appLabel: String,
    val widgetLabel: String,
    val icon: Drawable?,
    val minWidthDp: Int,
    val minHeightDp: Int,
    val hasConfigureActivity: Boolean,
    val info: AppWidgetProviderInfo,
)

object AppWidgetHelper {
    const val APP_WIDGET_HOST_ID = 1042

    fun createHost(context: Context): AppWidgetHost {
        return AppWidgetHost(context.applicationContext, APP_WIDGET_HOST_ID)
    }

    suspend fun loadAvailableWidgets(context: Context): List<AvailableWidgetInfo> =
        withContext(Dispatchers.IO) {
            val manager = AppWidgetManager.getInstance(context) ?: return@withContext emptyList()
            val pm = context.packageManager
            val providers = runCatching { manager.installedProviders }.getOrDefault(emptyList())
            providers
                .mapNotNull { info ->
                    val provider = info.provider ?: return@mapNotNull null
                    val appLabel = runCatching {
                        val ai = pm.getApplicationInfo(provider.packageName, 0)
                        pm.getApplicationLabel(ai).toString()
                    }.getOrDefault(provider.packageName)
                    val widgetLabel = runCatching { info.loadLabel(pm) }
                        .getOrNull()
                        ?.takeIf { it.isNotBlank() }
                        ?: appLabel
                    val icon = runCatching { info.loadPreviewImage(context, 0) }.getOrNull()
                        ?: runCatching { info.loadIcon(context, 0) }.getOrNull()
                        ?: runCatching { pm.getApplicationIcon(provider.packageName) }.getOrNull()
                    AvailableWidgetInfo(
                        componentName = provider,
                        providerPackage = provider.packageName,
                        providerClass = provider.className,
                        appLabel = appLabel,
                        widgetLabel = widgetLabel,
                        icon = icon,
                        minWidthDp = info.minWidth.coerceIn(140, 420),
                        minHeightDp = info.minHeight.coerceIn(72, 320),
                        hasConfigureActivity = info.configure != null,
                        info = info,
                    )
                }
                .sortedWith(compareBy({ it.appLabel.lowercase() }, { it.widgetLabel.lowercase() }))
        }
}
