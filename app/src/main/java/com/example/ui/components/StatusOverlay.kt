package com.example.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StatusOverlayConfig
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class NetworkKind {
    WIFI,
    MOBILE,
    ETHERNET,
    NONE,
}

data class DeviceStatusSnapshot(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val networkKind: NetworkKind = NetworkKind.NONE,
)

private val BatteryChargingGreen = Color(0xFF4ADE80)
private val BatteryMediumAmber = Color(0xFFFACC15)
private val BatteryLowRed = Color(0xFFF87171)

fun batteryAccentColor(percent: Int, isCharging: Boolean): Color {
    return when {
        isCharging -> BatteryChargingGreen
        percent <= 20 -> BatteryLowRed
        percent <= 50 -> BatteryMediumAmber
        else -> Color.White
    }
}

private fun readBatterySnapshot(intent: Intent?): Pair<Int, Boolean>? {
    if (intent == null) return null
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    val percent = ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        (status == BatteryManager.BATTERY_STATUS_FULL && plugged != 0)
    return percent to isCharging
}

private fun readCurrentNetworkKind(cm: ConnectivityManager?): NetworkKind {
    if (cm == null) return NetworkKind.NONE
    return runCatching {
        val network = cm.activeNetwork ?: return@runCatching NetworkKind.NONE
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching NetworkKind.NONE
        networkKindFromCapabilities(caps)
    }.getOrDefault(NetworkKind.NONE)
}

private fun networkKindFromCapabilities(caps: NetworkCapabilities): NetworkKind {
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkKind.WIFI
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkKind.MOBILE
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkKind.ETHERNET
        else -> NetworkKind.NONE
    }
}

@Composable
fun rememberDeviceStatusSnapshot(): DeviceStatusSnapshot {
    val context = LocalContext.current
    val cm = remember(context) {
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }

    var batteryPercent by remember { mutableStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }
    var networkKind by remember { mutableStateOf(readCurrentNetworkKind(cm)) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                readBatterySnapshot(intent)?.let { (pct, charging) ->
                    batteryPercent = pct
                    isCharging = charging
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = runCatching { context.applicationContext.registerReceiver(receiver, filter) }.getOrNull()
        readBatterySnapshot(sticky)?.let { (pct, charging) ->
            batteryPercent = pct
            isCharging = charging
        }
        onDispose {
            runCatching { context.applicationContext.unregisterReceiver(receiver) }
        }
    }

    DisposableEffect(cm) {
        if (cm == null) return@DisposableEffect onDispose {}
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                networkKind = readCurrentNetworkKind(cm)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                networkKind = networkKindFromCapabilities(networkCapabilities)
            }

            override fun onLost(network: Network) {
                networkKind = readCurrentNetworkKind(cm)
            }

            override fun onUnavailable() {
                networkKind = NetworkKind.NONE
            }
        }
        val registered = runCatching {
            cm.registerDefaultNetworkCallback(callback)
            true
        }.getOrDefault(false)
        onDispose {
            if (registered) {
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }

    return DeviceStatusSnapshot(
        batteryPercent = batteryPercent,
        isCharging = isCharging,
        networkKind = networkKind,
    )
}

@Composable
fun StatusOverlay(
    config: StatusOverlayConfig,
    modifier: Modifier = Modifier,
    forceShowForPreview: Boolean = false,
) {
    if (!config.enabled && !forceShowForPreview) return

    val status = rememberDeviceStatusSnapshot()
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(config.use24Hour) {
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            val msToNextMinute = (60_000L - (current % 60_000L) + 80L).coerceIn(1_000L, 60_100L)
            delay(msToNextMinute)
        }
    }

    val timeFormatter = remember(config.use24Hour) {
        val pattern = if (config.use24Hour) "HH:mm" else "h:mm a"
        SimpleDateFormat(pattern, Locale.getDefault())
    }
    val timeText = remember(nowMillis, timeFormatter) { timeFormatter.format(Date(nowMillis)) }

    val batteryColor = batteryAccentColor(status.batteryPercent, status.isCharging)
    val networkIcon = when (status.networkKind) {
        NetworkKind.WIFI -> Icons.Rounded.Wifi
        NetworkKind.MOBILE -> Icons.Rounded.SignalCellularAlt
        NetworkKind.ETHERNET -> Icons.Rounded.SettingsEthernet
        NetworkKind.NONE -> Icons.Rounded.WifiOff
    }
    val networkLabel = when (status.networkKind) {
        NetworkKind.WIFI -> "Wi-Fi connected"
        NetworkKind.MOBILE -> "Mobile data connected"
        NetworkKind.ETHERNET -> "Ethernet connected"
        NetworkKind.NONE -> "Offline"
    }
    val networkTint = if (status.networkKind == NetworkKind.NONE) {
        Color.White.copy(alpha = 0.48f)
    } else {
        Color.White
    }
    val chargeLabel = if (status.isCharging) "charging" else "discharging"
    val fullDescription = "$timeText, $networkLabel, battery ${status.batteryPercent} percent, $chargeLabel"

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(0x990A0D14),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
            .testTag("status_overlay")
            .semantics(mergeDescendants = true) {
                contentDescription = fullDescription
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                    letterSpacing = 0.3.sp,
                ),
                color = Color.White,
                maxLines = 1,
            )

            Icon(
                imageVector = networkIcon,
                contentDescription = networkLabel,
                tint = networkTint,
                modifier = Modifier.size(16.dp),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ConsoleBatteryGlyph(
                    percent = status.batteryPercent,
                    isCharging = status.isCharging,
                    fillColor = batteryColor,
                )
                if (config.showBatteryPercent) {
                    Text(
                        text = "${status.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = batteryColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConsoleBatteryGlyph(
    percent: Int,
    isCharging: Boolean,
    fillColor: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        if (isCharging) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = "Charging",
                tint = BatteryChargingGreen,
                modifier = Modifier.size(14.dp),
            )
        }
        Canvas(
            modifier = Modifier
                .width(24.dp)
                .height(12.dp),
        ) {
            val strokePx = 1.4.dp.toPx()
            val nubWidth = 2.2.dp.toPx()
            val gap = 1.2.dp.toPx()
            val bodyWidth = (size.width - nubWidth - gap).coerceAtLeast(4f)
            val bodyHeight = size.height
            val corner = 2.5.dp.toPx()

            // Outer battery frame
            drawRoundRect(
                color = Color.White.copy(alpha = 0.88f),
                topLeft = Offset(strokePx / 2f, strokePx / 2f),
                size = Size(bodyWidth - strokePx, bodyHeight - strokePx),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = strokePx),
            )

            // Positive right terminal nub
            val nubHeight = bodyHeight * 0.44f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.88f),
                topLeft = Offset(bodyWidth + gap, (bodyHeight - nubHeight) / 2f),
                size = Size(nubWidth, nubHeight),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            )

            // Proportional dynamic-color charge fill
            val inset = strokePx + 1.1.dp.toPx()
            val maxFillWidth = (bodyWidth - inset * 2f).coerceAtLeast(0f)
            val fillRatio = (percent.coerceIn(0, 100) / 100f)
            val fillWidth = (maxFillWidth * fillRatio).let {
                if (percent > 0) it.coerceAtLeast(2.dp.toPx().coerceAtMost(maxFillWidth)) else 0f
            }
            if (fillWidth > 0f) {
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(inset, inset),
                    size = Size(fillWidth, (bodyHeight - inset * 2f).coerceAtLeast(0f)),
                    cornerRadius = CornerRadius(1.3.dp.toPx(), 1.3.dp.toPx()),
                )
            }
        }
    }
}
