package com.hsos.designsystem

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private const val APPEARANCE_PREFS = "hsos_appearance"
private const val KEY_THEME_MODE = "theme_mode"
private const val KEY_COLOR_PALETTE = "color_palette"

private data class AppearanceChoice(
    val mode: String = "system",
    val palette: String = "dynamic",
)

private fun appearancePreferences(context: Context): SharedPreferences =
    context.getSharedPreferences(APPEARANCE_PREFS, Context.MODE_PRIVATE)

private fun readAppearance(context: Context): AppearanceChoice {
    val preferences = appearancePreferences(context)
    return AppearanceChoice(
        mode = preferences.getString(KEY_THEME_MODE, "system") ?: "system",
        palette = preferences.getString(KEY_COLOR_PALETTE, "dynamic") ?: "dynamic",
    )
}

private fun saveAppearance(context: Context, mode: String? = null, palette: String? = null) {
    appearancePreferences(context).edit().apply {
        mode?.let { putString(KEY_THEME_MODE, it) }
        palette?.let { putString(KEY_COLOR_PALETTE, it) }
    }.apply()
}

/** Shared Material 3 theme. Dynamic Monet colours are preferred on Android 12+. */
@Composable
fun HSOSTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var choice by remember(context) { mutableStateOf(readAppearance(context)) }
    val preferences = remember(context) { appearancePreferences(context) }

    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            choice = readAppearance(context)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val darkTheme = when (choice.mode) {
        "light" -> false
        "dark" -> true
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }

    val colors = when (choice.palette) {
        "dynamic" -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            paletteColorScheme("blue", darkTheme)
        }
        else -> paletteColorScheme(choice.palette, darkTheme)
    }

    MaterialTheme(colorScheme = colors, content = content)
}

private fun paletteColorScheme(palette: String, dark: Boolean) = if (dark) {
    when (palette) {
        "green" -> darkColorScheme(primary = Color(0xFF9CD67A), secondary = Color(0xFFB7CC9F), tertiary = Color(0xFFA0D0C2))
        "purple" -> darkColorScheme(primary = Color(0xFFD0BCFF), secondary = Color(0xFFCCC2DC), tertiary = Color(0xFFEFB8C8))
        "orange" -> darkColorScheme(primary = Color(0xFFFFB68A), secondary = Color(0xFFE7C0A8), tertiary = Color(0xFFE7C089))
        "monochrome" -> darkColorScheme(primary = Color(0xFFE2E2E6), secondary = Color(0xFFC6C6CA), tertiary = Color(0xFFBFC6D2))
        else -> darkColorScheme(primary = Color(0xFFA8C7FA), secondary = Color(0xFFC2C7CF), tertiary = Color(0xFFD3BFE6))
    }
} else {
    when (palette) {
        "green" -> lightColorScheme(primary = Color(0xFF386A20), secondary = Color(0xFF52634A), tertiary = Color(0xFF38665B))
        "purple" -> lightColorScheme(primary = Color(0xFF6750A4), secondary = Color(0xFF625B71), tertiary = Color(0xFF7D5260))
        "orange" -> lightColorScheme(primary = Color(0xFF8A4F24), secondary = Color(0xFF765846), tertiary = Color(0xFF765B20))
        "monochrome" -> lightColorScheme(primary = Color(0xFF55565A), secondary = Color(0xFF5D5E62), tertiary = Color(0xFF565E6B))
        else -> lightColorScheme(primary = Color(0xFF245A9B), secondary = Color(0xFF535F70), tertiary = Color(0xFF675A7E))
    }
}

/** Reusable appearance controls shared by every HSOS application. */
@Composable
fun HSOSAppearanceSettings() {
    val context = LocalContext.current
    var choice by remember(context) { mutableStateOf(readAppearance(context)) }
    val preferences = remember(context) { appearancePreferences(context) }

    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            choice = readAppearance(context)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium)
            Text("Theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (value, label) ->
                    FilterChip(
                        selected = choice.mode == value,
                        onClick = { saveAppearance(context, mode = value) },
                        label = { Text(label) },
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
            Text("Colour palette", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                listOf(
                    "dynamic" to "Wallpaper",
                    "blue" to "Blue",
                    "green" to "Green",
                    "purple" to "Purple",
                    "orange" to "Orange",
                    "monochrome" to "Mono",
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = choice.palette == value,
                        onClick = { saveAppearance(context, palette = value) },
                        label = { Text(label) },
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
            Text(
                "Wallpaper colours use Android Monet when available. Choices are saved on this device for this app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
