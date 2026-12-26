package com.hsos.apphost

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hsos.designsystem.HSOSAppearanceSettings

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppHostScreen(
    profile: AppProfile,
    onAction: (AppAction) -> Unit,
    initialHomeAssistantUrl: String? = null,
) {
    var selectedHomeAssistantAction by remember { mutableStateOf<AppAction?>(null) }
    var homeAssistantUrl by remember { mutableStateOf(initialHomeAssistantUrl ?: "http://homeassistant.local:8123") }
    var homeAssistantError by remember { mutableStateOf<String?>(null) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(profile.name, fontWeight = FontWeight.SemiBold)
                        Text(
                            profile.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "HSOS Suite · first build",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(profile.description, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            profile.implementationNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item { HSOSAppearanceSettings() }
            item {
                Text(
                    "Quick actions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            items(profile.actions) { action ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (action.kind == ActionKind.HOME_ASSISTANT) {
                            selectedHomeAssistantAction = action
                            homeAssistantError = null
                        } else onAction(action)
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(action.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                action.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            "Open",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            item {
                Text(
                    "Android controls protected permissions, default-app roles, emergency functions, and system settings. HSOS only requests access when a dedicated feature requires it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
    selectedHomeAssistantAction?.let { action ->
        AlertDialog(
            onDismissRequest = { selectedHomeAssistantAction = null },
            title = { Text("Home Assistant server") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the address of your own Home Assistant instance.")
                    OutlinedTextField(
                        value = homeAssistantUrl,
                        onValueChange = { homeAssistantUrl = it; homeAssistantError = null },
                        singleLine = true,
                        label = { Text("Server URL") },
                        placeholder = { Text("http://homeassistant.local:8123") },
                        isError = homeAssistantError != null,
                    )
                    homeAssistantError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val raw = homeAssistantUrl.trim().trimEnd('/')
                    val uri = runCatching { android.net.Uri.parse(raw) }.getOrNull()
                    if (uri == null || uri.host.isNullOrBlank() || uri.scheme !in setOf("http", "https")) {
                        homeAssistantError = "Enter a valid http:// or https:// server address."
                    } else {
                        onAction(action.copy(targetUrl = raw))
                        selectedHomeAssistantAction = null
                    }
                }) { Text("Save and open") }
            },
            dismissButton = {
                TextButton(onClick = { selectedHomeAssistantAction = null }) { Text("Cancel") }
            },
        )
    }

}
