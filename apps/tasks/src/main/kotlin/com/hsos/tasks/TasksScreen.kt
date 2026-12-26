package com.hsos.tasks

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(repository: TasksRepository) {
    var tasks by remember { mutableStateOf(repository.load()) }
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(TaskFilter.ALL) }
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }

    val visibleTasks = filterTasks(tasks, search, filter)
    val activeCount = tasks.count { !it.isCompleted }
    val completedCount = tasks.size - activeCount

    fun persist(updated: List<TaskItem>) {
        tasks = updated
        repository.save(updated)
    }

    fun toggle(task: TaskItem, completed: Boolean) {
        val updatedTask = task.copy(
            isCompleted = completed,
            updatedAt = System.currentTimeMillis(),
        )
        persist(tasks.map { if (it.id == task.id) updatedTask else it })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("HSOS Tasks", fontWeight = FontWeight.SemiBold)
                        Text(
                            activeCount.toString() + " active · " + completedCount.toString() + " done",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                label = { Text("Search tasks") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = filter == TaskFilter.ALL,
                    onClick = { filter = TaskFilter.ALL },
                    label = { Text("All (" + tasks.size.toString() + ")") },
                )
                FilterChip(
                    selected = filter == TaskFilter.ACTIVE,
                    onClick = { filter = TaskFilter.ACTIVE },
                    label = { Text("Active (" + activeCount.toString() + ")") },
                )
                FilterChip(
                    selected = filter == TaskFilter.COMPLETED,
                    onClick = { filter = TaskFilter.COMPLETED },
                    label = { Text("Done (" + completedCount.toString() + ")") },
                )
            }

            TextButton(
                onClick = {
                    editingTask = null
                    showEditor = true
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Text("+ New task")
            }

            if (visibleTasks.isEmpty()) {
                Column(Modifier.fillMaxWidth().padding(28.dp)) {
                    Text(
                        when {
                            search.isNotBlank() -> "No matching tasks"
                            filter == TaskFilter.ACTIVE -> "All caught up"
                            filter == TaskFilter.COMPLETED -> "Nothing completed yet"
                            else -> "Your task list is empty"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        "Add a task to keep track of what matters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleTasks, key = { it.id }) { task ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { toggle(task, it) },
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            editingTask = task
                                            showEditor = true
                                        }
                                        .padding(vertical = 6.dp),
                                ) {
                                    Text(
                                        task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = if (task.isCompleted) {
                                            TextDecoration.LineThrough
                                        } else {
                                            TextDecoration.None
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (task.details.isNotBlank()) {
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            task.details,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        editingTask = task
                                        showEditor = true
                                    },
                                ) {
                                    Text("Edit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        TaskEditorDialog(
            task = editingTask,
            onDismiss = { showEditor = false },
            onSave = { title, details ->
                val created = createTask(title, details)
                val saved = editingTask?.let {
                    created.copy(
                        id = it.id,
                        createdAt = it.createdAt,
                        isCompleted = it.isCompleted,
                    )
                } ?: created
                val updated = if (editingTask == null) {
                    tasks + saved
                } else {
                    tasks.map { if (it.id == editingTask?.id) saved else it }
                }
                persist(updated)
                showEditor = false
            },
            onDelete = {
                editingTask?.let { task -> persist(tasks.filterNot { it.id == task.id }) }
                showEditor = false
            },
        )
    }
}

@Composable
private fun TaskEditorDialog(
    task: TaskItem?,
    onDismiss: () -> Unit,
    onSave: (title: String, details: String) -> Unit,
    onDelete: () -> Unit,
) {
    var title by rememberSaveable(task?.id) { mutableStateOf(task?.title.orEmpty()) }
    var details by rememberSaveable(task?.id) { mutableStateOf(task?.details.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "New task" else "Edit task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Task") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Details (optional)") },
                    minLines = 3,
                    maxLines = 6,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title.trim(), details.trim()) },
                enabled = title.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                if (task != null) {
                    TextButton(onClick = onDelete) { Text("Delete") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}
