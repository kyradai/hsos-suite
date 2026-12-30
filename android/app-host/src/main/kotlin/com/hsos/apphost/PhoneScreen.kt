package com.hsos.apphost

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PhoneScreen() {
    val context = LocalContext.current
    var number by rememberSaveable { mutableStateOf("") }
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("*", "0", "#"))

    Scaffold(topBar = {
        TopAppBar(title = {
            Column {
                Text("Phone", fontWeight = FontWeight.SemiBold)
                Text("Dial a number", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        })
    }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = number,
                onValueChange = { value -> number = value.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }.take(30) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Phone number") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                trailingIcon = {
                    if (number.isNotEmpty()) {
                        androidx.compose.material3.IconButton(onClick = { number = number.dropLast(1) }) {
                            Text("⌫")
                        }
                    }
                },
            )
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { digit ->
                        FilledTonalButton(
                            onClick = { number += digit },
                            modifier = Modifier.size(72.dp),
                            shape = CircleShape,
                        ) {
                            Text(digit, style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { number = "" },
                    modifier = Modifier.weight(1f),
                    enabled = number.isNotEmpty(),
                ) { Text("Clear") }
                Button(
                    onClick = {
                        val uri = Uri.fromParts("tel", number, null)
                        context.startActivity(Intent(Intent.ACTION_DIAL, uri))
                    },
                    modifier = Modifier.weight(2f),
                    enabled = number.isNotBlank(),
                ) { Text("Open dialler") }
            }
            Text(
                "Calls are placed through Android's system dialler. HSOS Phone does not place calls or access call history directly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
