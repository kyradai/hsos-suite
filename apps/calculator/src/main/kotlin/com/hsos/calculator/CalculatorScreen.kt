package com.hsos.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.math.BigDecimal

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen() {
    var expression by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("Ready") }
    var error by rememberSaveable { mutableStateOf(false) }

    val rows = listOf(
        listOf("C", "(", ")", "⌫"),
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "−"),
        listOf("0", ".", "=", "+"),
    )

    fun press(key: String) {
        when (key) {
            "C" -> {
                expression = ""
                result = "Ready"
                error = false
            }
            "⌫" -> {
                expression = expression.dropLast(1)
                error = false
            }
            "=" -> {
                try {
                    val value = evaluateExpression(
                        expression.replace("×", "*").replace("÷", "/").replace("−", "-"),
                    )
                    result = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
                    error = false
                } catch (exception: IllegalArgumentException) {
                    result = exception.message ?: "Invalid expression."
                    error = true
                }
            }
            else -> {
                expression += key
                error = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("HSOS Calculator", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Offline calculations",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = expression,
                onValueChange = {
                    expression = it
                    error = false
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Expression") },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = result,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                style = MaterialTheme.typography.titleLarge,
                color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { key ->
                        Button(
                            onClick = { press(key) },
                            modifier = Modifier.weight(1f).height(62.dp),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(4.dp),
                        ) {
                            Text(key, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
}
