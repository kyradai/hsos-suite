package com.hsos.apphost

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

private data class LocalCalendarEvent(val id: String, val title: String, val start: String, val notes: String)

private class LocalCalendarStore(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hsos_calendar_local", Context.MODE_PRIVATE)
    fun load(): List<LocalCalendarEvent> = runCatching {
        val array = JSONArray(prefs.getString("events", "[]"))
        (0 until array.length()).map { i ->
            val item = array.getJSONObject(i)
            LocalCalendarEvent(item.getString("id"), item.getString("title"), item.getString("start"), item.optString("notes"))
        }.sortedBy { it.start }
    }.getOrDefault(emptyList())

    fun save(events: List<LocalCalendarEvent>) {
        val array = JSONArray()
        events.forEach { event ->
            array.put(JSONObject().put("id", event.id).put("title", event.title).put("start", event.start).put("notes", event.notes))
        }
        prefs.edit().putString("events", array.toString()).apply()
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun OfflineCalendarScreen() {
    val context = LocalContext.current
    val store = remember { LocalCalendarStore(context.applicationContext) }
    val events = remember { mutableStateListOf<LocalCalendarEvent>().apply { addAll(store.load()) } }
    var showEditor by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf(LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))) }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("HSOS Calendar") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Your calendar stays on this device", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Events are stored locally and remain available offline. Nothing is sent to HSOS or a cloud service.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { title = ""; notes = ""; error = null; showEditor = true }) { Text("New event") }
                    }
                }
            }
            if (events.isEmpty()) {
                item { Text("No events yet. Create one to start your offline calendar.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 24.dp)) }
            }
            items(events, key = { it.id }) { event ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(event.title, style = MaterialTheme.typography.titleMedium)
                        Text(event.start, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        if (event.notes.isNotBlank()) Text(event.notes, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { events.remove(event); store.save(events.toList()) }) { Text("Delete") }
                        }
                    }
                }
            }
            item {
                Text("Google Calendar connection is optional and is not enabled automatically. You can use Android account sync separately; HSOS does not access your Google account without your permission.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text("New event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it; error = null }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = dateTime, onValueChange = { dateTime = it; error = null }, label = { Text("Date and time") }, supportingText = { Text("YYYY-MM-DD HH:MM") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, minLines = 2)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = runCatching { LocalDateTime.parse(dateTime.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) }.getOrNull()
                    if (title.isBlank()) error = "Enter an event title."
                    else if (parsed == null) error = "Use the date format YYYY-MM-DD HH:MM."
                    else {
                        events.add(LocalCalendarEvent(UUID.randomUUID().toString(), title.trim(), parsed.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), notes.trim()))
                        events.sortBy { it.start }
                        store.save(events.toList())
                        showEditor = false
                    }
                }) { Text("Save offline") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("Cancel") } },
        )
    }
}
