package com.hsos.apphost

import android.Manifest
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class ContactEntry(val id: Long, val name: String, val number: String)

private fun readContacts(context: android.content.Context): List<ContactEntry> {
    val result = mutableListOf<ContactEntry>()
    val projection = arrayOf(
        ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
        ContactsContract.CommonDataKinds.Phone.NUMBER,
    )
    context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        projection,
        null,
        null,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " COLLATE NOCASE ASC",
    )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
        val nameColumn = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val numberColumn = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
        while (cursor.moveToNext()) {
            result += ContactEntry(
                id = cursor.getLong(idColumn),
                name = cursor.getString(nameColumn).orEmpty().ifBlank { "Unnamed contact" },
                number = cursor.getString(numberColumn).orEmpty(),
            )
        }
    }
    return result
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen() {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(context.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED)
    }
    var contacts by remember { mutableStateOf(emptyList<ContactEntry>()) }
    var search by rememberSaveable { mutableStateOf("") }
    var permissionDenied by rememberSaveable { mutableStateOf(false) }
    var refreshKey by remember { mutableStateOf(0) }

    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        permissionDenied = !granted
        if (granted) refreshKey++
    }

    LaunchedEffect(hasPermission, refreshKey) {
        if (hasPermission) contacts = runCatching { readContacts(context) }.getOrDefault(emptyList())
    }

    val filtered = remember(contacts, search) {
        val query = search.trim()
        if (query.isBlank()) contacts else contacts.filter {
            it.name.contains(query, ignoreCase = true) || it.number.contains(query)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Contacts", fontWeight = FontWeight.SemiBold)
                        Text(
                            if (hasPermission) "${contacts.size} phone entries" else "Your address book",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_INSERT).setType(ContactsContract.RawContacts.CONTENT_TYPE),
                    )
                },
            ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!hasPermission) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Your contacts stay on this device", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Allow access to browse and search contacts saved in Android. HSOS does not upload your address book.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = { permissionRequest.launch(Manifest.permission.READ_CONTACTS) }) {
                        Text(if (permissionDenied) "Try permission again" else "Allow contacts access")
                    }
                    if (permissionDenied) {
                        Text("Permission was not granted. You can still add a contact using Android's contact editor.")
                    }
                }
            } else {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    label = { Text("Search name or number") },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                )
                if (filtered.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (search.isBlank()) "No contacts with phone numbers yet" else "No matching contacts", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (search.isBlank()) "Tap + to add your first contact." else "Try another name or number.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { "${it.id}:${it.number}" }) { contact ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    val uri = ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, contact.id)
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    androidx.compose.foundation.layout.Box(
                                        modifier = Modifier.size(44.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        androidx.compose.foundation.layout.Box(
                                            modifier = Modifier.size(42.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(contact.name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(contact.name, fontWeight = FontWeight.SemiBold)
                                        Text(contact.number, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    TextButton(onClick = {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.fromParts("tel", contact.number, null)))
                                    }) { Text("Call") }
                                    TextButton(onClick = {
                                        context.startActivity(Intent(Intent.ACTION_SENDTO, android.net.Uri.fromParts("smsto", contact.number, null)))
                                    }) { Text("Message") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
