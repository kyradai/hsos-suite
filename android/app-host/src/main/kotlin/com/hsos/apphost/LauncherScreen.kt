package com.hsos.apphost

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val LAUNCHER_ICON_PREFS = "hsos_launcher_icon_preferences"
private const val KEY_MONOCHROME = "monochrome_icons"

private data class LauncherAppEntry(
    val packageName: String,
    val className: String,
    val label: String,
    val originalIcon: Bitmap,
    val monochromeIcon: Bitmap,
    val customIcon: Boolean,
)

private fun drawableBitmap(drawable: Drawable, size: Int = 144): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val copy = drawable.constantState?.newDrawable()?.mutate() ?: drawable.mutate()
    val oldBounds = Rect(copy.bounds)
    copy.setBounds(0, 0, size, size)
    copy.draw(canvas)
    copy.setBounds(oldBounds)
    return bitmap
}

/** Creates a white alpha mask suitable for Monet tinting. */
private fun monochromeMask(source: Bitmap, preserveAlphaOnly: Boolean): Bitmap {
    val width = source.width
    val height = source.height
    val pixels = IntArray(width * height)
    source.getPixels(pixels, 0, width, 0, 0, width, height)
    var backgroundLuminance = 0.0
    var samples = 0
    if (!preserveAlphaOnly) {
        val corners = intArrayOf(0, width - 1, (height - 1) * width, height * width - 1)
        for (index in corners) {
            val p = pixels[index]
            if (((p ushr 24) and 0xff) > 8) {
                val r = (p ushr 16) and 0xff
                val g = (p ushr 8) and 0xff
                val b = p and 0xff
                backgroundLuminance += (r * 299 + g * 587 + b * 114) / 1000.0
                samples++
            }
        }
    }
    val background = if (samples == 0) 0.0 else backgroundLuminance / samples
    for (i in pixels.indices) {
        val p = pixels[i]
        val originalAlpha = (p ushr 24) and 0xff
        val r = (p ushr 16) and 0xff
        val g = (p ushr 8) and 0xff
        val b = p and 0xff
        val luminance = (r * 299 + g * 587 + b * 114) / 1000.0
        val strength = if (preserveAlphaOnly || samples == 0) 255.0
            else (kotlin.math.abs(luminance - background) * 1.65).coerceIn(0.0, 255.0)
        val alpha = (originalAlpha * strength / 255.0).toInt().coerceIn(0, 255)
        pixels[i] = (alpha shl 24) or 0x00ffffff
    }
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
    }
}

private fun appIconMask(drawable: Drawable): Bitmap {
    if (Build.VERSION.SDK_INT >= 33 && drawable is AdaptiveIconDrawable) {
        val monochrome = drawable.monochrome
        if (monochrome != null) return drawableBitmap(monochrome)
    }
    if (drawable is AdaptiveIconDrawable) {
        val foreground = drawable.foreground
        if (foreground != null) return monochromeMask(drawableBitmap(foreground), preserveAlphaOnly = true)
    }
    return monochromeMask(drawableBitmap(drawable), preserveAlphaOnly = false)
}

private fun loadCustomBitmap(context: Context, uri: Uri): Bitmap? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
}.getOrNull()

private fun loadLauncherApps(context: Context): List<LauncherAppEntry> {
    val packageManager = context.packageManager
    val prefs = context.getSharedPreferences(LAUNCHER_ICON_PREFS, Context.MODE_PRIVATE)
    val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    @Suppress("DEPRECATION")
    val resolved = packageManager.queryIntentActivities(launchIntent, PackageManager.MATCH_ALL)
    return resolved.mapNotNull { item ->
        val activity = item.activityInfo ?: return@mapNotNull null
        val packageName = activity.packageName
        val drawable = runCatching { item.loadIcon(packageManager) }.getOrNull() ?: return@mapNotNull null
        val original = drawableBitmap(drawable)
        val nativeMask = appIconMask(drawable)
        val customUri = prefs.getString("icon:$packageName", null)?.let(Uri::parse)
        val custom = customUri?.let { loadCustomBitmap(context, it) }
        LauncherAppEntry(
            packageName = packageName,
            className = activity.name,
            label = item.loadLabel(packageManager)?.toString() ?: packageName.substringAfterLast('.'),
            originalIcon = custom ?: original,
            monochromeIcon = custom?.let { monochromeMask(it, preserveAlphaOnly = it.hasAlpha()) } ?: nativeMask,
            customIcon = custom != null,
        )
    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LauncherScreen() {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences(LAUNCHER_ICON_PREFS, Context.MODE_PRIVATE) }
    var monochrome by rememberSaveable { mutableStateOf(preferences.getBoolean(KEY_MONOCHROME, true)) }
    var search by rememberSaveable { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<LauncherAppEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var reloadKey by remember { mutableStateOf(0) }
    var pendingCustomPackage by remember { mutableStateOf<String?>(null) }
    var selectedIconApp by remember { mutableStateOf<LauncherAppEntry?>(null) }
    var showSettings by remember { mutableStateOf(false) }

    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val packageName = pendingCustomPackage
        if (uri != null && packageName != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                preferences.edit().putString("icon:$packageName", uri.toString()).apply()
                reloadKey++
            }
        }
        pendingCustomPackage = null
    }

    LaunchedEffect(reloadKey) {
        loading = true
        apps = withContext(Dispatchers.IO) { loadLauncherApps(context) }
        loading = false
    }

    val visibleApps = remember(apps, search) {
        val query = search.trim().lowercase()
        if (query.isEmpty()) apps else apps.filter {
            it.label.lowercase().contains(query) || it.packageName.lowercase().contains(query)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("HSOS", fontWeight = FontWeight.SemiBold)
                        Text("Your apps, your colours", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = { TextButton(onClick = { showSettings = true }) { Text("Icon settings") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Good to see you", style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.SemiBold)
                    Text("\${visibleApps.size} apps available", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                label = { Text("Search apps") },
                shape = RoundedCornerShape(24.dp),
            )
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("All apps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(if (monochrome) "Monet monochrome" else "Original colours",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else if (visibleApps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No apps found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 84.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleApps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .combinedClickable(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                                            .setClassName(app.packageName, app.className)
                                        runCatching { context.startActivity(intent) }
                                    },
                                    onLongClick = { selectedIconApp = app },
                                ).padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(66.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.foundation.Image(
                                    bitmap = (if (monochrome) app.monochromeIcon else app.originalIcon).asImageBitmap(),
                                    contentDescription = app.label,
                                    modifier = Modifier.size(48.dp),
                                    colorFilter = if (monochrome) ColorFilter.tint(MaterialTheme.colorScheme.primary) else null,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(app.label, style = MaterialTheme.typography.labelMedium,
                                textAlign = TextAlign.Center, maxLines = 2, minLines = 2)
                            if (app.customIcon) Text("Custom", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    selectedIconApp?.let { app ->
        AlertDialog(
            onDismissRequest = { selectedIconApp = null },
            title = { Text(app.label) },
            text = { Text("Choose a custom monochrome icon, or restore the app's automatic icon.") },
            confirmButton = {
                TextButton(onClick = {
                    pendingCustomPackage = app.packageName
                    selectedIconApp = null
                    iconPicker.launch(arrayOf("image/png", "image/jpeg", "image/webp"))
                }) { Text("Import icon") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        preferences.edit().remove("icon:\${app.packageName}").apply()
                        selectedIconApp = null
                        reloadKey++
                    }) { Text("Reset") }
                    TextButton(onClick = { selectedIconApp = null }) { Text("Cancel") }
                }
            },
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Icon appearance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("HSOS uses an app's native monochrome adaptive icon when available. Otherwise it generates a monochrome mask from the app icon. The current Android Monet colour scheme tints the result.")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Monochrome icons", style = MaterialTheme.typography.titleSmall)
                            Text("Use the wallpaper-derived colour", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = monochrome, onCheckedChange = {
                            monochrome = it
                            preferences.edit().putBoolean(KEY_MONOCHROME, it).apply()
                        })
                    }
                    Text("Long-press any app to import or reset its custom icon. Transparent PNG images give the cleanest result.",
                        style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } },
        )
    }
}
