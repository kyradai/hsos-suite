package com.hsos.apphost

import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

private data class ToolFact(val label: String, val value: String)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DeviceToolsScreen(appId: String) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(SensorManager::class.java) }
    var heading by remember { mutableIntStateOf(0) }

    DisposableEffect(appId, sensorManager) {
        if (appId == "compass") {
            val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val matrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    SensorManager.getRotationMatrixFromVector(matrix, event.values)
                    SensorManager.getOrientation(matrix, orientation)
                    heading = ((Math.toDegrees(orientation[0].toDouble()).toInt() + 360) % 360)
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (rotationSensor != null) sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        } else {
            onDispose { }
        }
    }

    val batteryIntent = remember { context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }
    val batteryLevel = batteryIntent?.let {
        val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        if (level >= 0 && scale > 0) (level * 100f / scale).roundToInt() else null
    }
    val batteryStatus = when (batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
        BatteryManager.BATTERY_STATUS_FULL -> "Full"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not charging"
        else -> "Unknown"
    }
    val batteryPlug = when (batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC power"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        else -> "Not plugged in"
    }
    val stat = remember { StatFs(Environment.getDataDirectory().path) }
    val totalStorage = stat.totalBytes
    val availableStorage = stat.availableBytes
    val usedStorage = (totalStorage - availableStorage).coerceAtLeast(0L)
    val displayMetrics = context.resources.displayMetrics

    val facts = remember(appId, batteryLevel, batteryStatus, batteryPlug, totalStorage, availableStorage) {
        when (appId) {
            "device" -> listOf(
                ToolFact("Manufacturer", Build.MANUFACTURER.replaceFirstChar { it.uppercase(Locale.getDefault()) }),
                ToolFact("Model", Build.MODEL),
                ToolFact("Device", Build.DEVICE),
                ToolFact("Android version", Build.VERSION.RELEASE),
                ToolFact("API level", Build.VERSION.SDK_INT.toString()),
                ToolFact("Security patch", Build.VERSION.SECURITY_PATCH),
                ToolFact("Build", Build.DISPLAY),
                ToolFact("Supported ABI", Build.SUPPORTED_ABIS.joinToString()),
            )
            "storage" -> listOf(
                ToolFact("Internal storage used", formatBytes(usedStorage)),
                ToolFact("Available", formatBytes(availableStorage)),
                ToolFact("Total", formatBytes(totalStorage)),
                ToolFact("Usage", if (totalStorage > 0) (usedStorage * 100 / totalStorage).toString() + "%" else "Unknown"),
                ToolFact("Storage location", Environment.getDataDirectory().absolutePath),
            )
            "battery" -> listOf(
                ToolFact("Charge", batteryLevel?.let { it.toString() + "%" } ?: "Unavailable"),
                ToolFact("Status", batteryStatus),
                ToolFact("Power source", batteryPlug),
            )
            "display" -> listOf(
                ToolFact("Resolution", displayMetrics.widthPixels.toString() + " × " + displayMetrics.heightPixels + " px"),
                ToolFact("Density", displayMetrics.densityDpi.toString() + " dpi"),
                ToolFact("Scale", String.format(Locale.getDefault(), "%.2fx", displayMetrics.density)),
                ToolFact("Font scale", String.format(Locale.getDefault(), "%.2fx", displayMetrics.scaledDensity / displayMetrics.density)),
                ToolFact("Refresh rate", runCatching { context.display?.refreshRate?.let { String.format(Locale.getDefault(), "%.0f Hz", it) } ?: "Unavailable" }.getOrDefault("Unavailable")),
            )
            "sensors" -> sensorManager.getSensorList(Sensor.TYPE_ALL).map { sensor ->
                ToolFact(sensor.name, listOf(sensor.vendor, "Version " + sensor.version, if (sensor.isWakeUpSensor) "Wake-up" else "Non-wake-up").joinToString(" · "))
            }
            else -> emptyList()
        }
    }

    val title = when (appId) {
        "device" -> "Device information"
        "storage" -> "Storage"
        "battery" -> "Battery"
        "sensors" -> "Available sensors"
        "compass" -> "Compass"
        "display" -> "Display"
        else -> "Device tools"
    }

    Scaffold(topBar = { TopAppBar(title = { Text(title) }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (appId == "compass") {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(heading.toString() + "°", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                            Text(compassDirection(heading), style = MaterialTheme.typography.headlineSmall)
                            Text(
                                if (sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null)
                                    "Live heading from this device's rotation sensor."
                                else "This device does not expose a rotation-vector sensor.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                if (appId == "sensors") {
                    item { Text(facts.size.toString() + " sensors available", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if (facts.isEmpty()) {
                    item { Text("No information is available from this device.", style = MaterialTheme.typography.bodyMedium) }
                }
                items(facts) { fact ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(fact.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(fact.value, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return bytes.toString() + " B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unit = -1
    do { value /= 1024.0; unit++ } while (value >= 1024.0 && unit < units.lastIndex)
    return String.format(Locale.getDefault(), "%.1f %s", value, units[unit])
}

private fun compassDirection(degrees: Int): String = when ((degrees + 22) / 45 % 8) {
    0 -> "North"
    1 -> "North-east"
    2 -> "East"
    3 -> "South-east"
    4 -> "South"
    5 -> "South-west"
    6 -> "West"
    else -> "North-west"
}
