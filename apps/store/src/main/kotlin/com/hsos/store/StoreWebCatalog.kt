package com.hsos.store

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class StoreWebEntryType { WEB_APP, EXTERNAL_STORE }

data class StoreWebEntry(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val url: String,
    val type: StoreWebEntryType = StoreWebEntryType.WEB_APP,
    val packageName: String? = null,
)

val initialWebCatalog = listOf(
    StoreWebEntry("aurora-store", "Aurora Store", "Independent Android app store. Opens the installed app or its official website to get it.", "External stores", "https://auroraoss.com/", StoreWebEntryType.EXTERNAL_STORE, "com.aurora.store"),
    StoreWebEntry("proton-mail-web", "Proton Mail", "Official Proton Mail web app. Sign in with your Proton account in the browser.", "Communication", "https://mail.proton.me/"),
    StoreWebEntry("gmail-web", "Gmail", "Google Gmail web app.", "Communication", "https://mail.google.com/"),
    StoreWebEntry("calendar-web", "Google Calendar", "Google Calendar web app; HSOS Calendar remains available offline.", "Productivity", "https://calendar.google.com/"),
    StoreWebEntry("drive-web", "Google Drive", "Google Drive web app for cloud files.", "Files", "https://drive.google.com/"),
    StoreWebEntry("meet-web", "Google Meet", "Google Meet web app for calls and meetings.", "Communication", "https://meet.google.com/"),
    StoreWebEntry("youtube-music-web", "YouTube Music", "YouTube Music web app for music and podcasts.", "Media", "https://music.youtube.com/"),
    StoreWebEntry("maps-web", "Google Maps", "Google Maps web app; HSOS Maps is intended for offline OpenStreetMap use.", "Personal", "https://maps.google.com/"),
    StoreWebEntry("osm-web", "OpenStreetMap", "OpenStreetMap website for browsing the map in a browser.", "Personal", "https://www.openstreetmap.org/"),
    StoreWebEntry("translate-web", "Google Translate", "Online translation fallback; HSOS Translate is intended to use offline models.", "Internet", "https://translate.google.com/"),
)

fun filterWebCatalog(entries: List<StoreWebEntry>, query: String, category: String?): List<StoreWebEntry> {
    val normalized = query.trim().lowercase()
    return entries.filter { entry ->
        val matchesQuery = normalized.isEmpty() || entry.name.lowercase().contains(normalized) ||
            entry.description.lowercase().contains(normalized)
        val matchesCategory = when (category) {
            null -> true
            "Web apps" -> entry.type == StoreWebEntryType.WEB_APP
            "External stores" -> entry.type == StoreWebEntryType.EXTERNAL_STORE
            else -> entry.category == category
        }
        matchesQuery && matchesCategory
    }
}

@Composable
fun StoreWebEntryCard(entry: StoreWebEntry) {
    val context = LocalContext.current
    var showInstallHelp by remember(entry.id) { mutableStateOf(false) }
    val installed = entry.packageName?.let { packageName ->
        runCatching { context.packageManager.getLaunchIntentForPackage(packageName) != null }.getOrDefault(false)
    } ?: false

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(entry.name.take(1), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(entry.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    if (entry.type == StoreWebEntryType.EXTERNAL_STORE) "External app store" else "Web app · browser installation when supported",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = {
                    val launchIntent = entry.packageName?.let { context.packageManager.getLaunchIntentForPackage(it) }
                    if (launchIntent != null) context.startActivity(launchIntent)
                    else context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.url)))
                }) {
                    Text(if (installed) "Open" else if (entry.type == StoreWebEntryType.EXTERNAL_STORE) "Get" else "Open")
                }
                if (entry.type == StoreWebEntryType.WEB_APP) {
                    TextButton(onClick = { showInstallHelp = true }) { Text("Install") }
                }
            }
        }
    }

    if (showInstallHelp) {
        AlertDialog(
            onDismissRequest = { showInstallHelp = false },
            title = { Text("Install ${entry.name}") },
            text = { Text("This web service opens in your browser. If the website supports PWA installation, open the browser menu and choose “Install app” or “Add to Home screen”. The option and wording depend on the browser and website.") },
            confirmButton = { TextButton(onClick = { showInstallHelp = false; context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.url))) }) { Text("Open website") } },
            dismissButton = { TextButton(onClick = { showInstallHelp = false }) { Text("Close") } },
        )
    }
}
