package com.hsos.tasks

import java.util.UUID

data class TaskItem(
    val id: String,
    val title: String,
    val details: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)

enum class TaskFilter { ALL, ACTIVE, COMPLETED }

fun createTask(
    title: String,
    details: String = "",
    now: Long = System.currentTimeMillis(),
): TaskItem {
    require(title.isNotBlank()) { "A task needs a title." }
    return TaskItem(
        id = UUID.randomUUID().toString(),
        title = title.trim(),
        details = details.trim(),
        isCompleted = false,
        createdAt = now,
        updatedAt = now,
    )
}

fun filterTasks(
    tasks: List<TaskItem>,
    query: String,
    filter: TaskFilter,
): List<TaskItem> {
    val normalizedQuery = query.trim()
    return tasks
        .filter { task ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                task.title.contains(normalizedQuery, ignoreCase = true) ||
                task.details.contains(normalizedQuery, ignoreCase = true)
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.ACTIVE -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
            }
            matchesQuery && matchesFilter
        }
        .sortedWith(compareBy<TaskItem> { it.isCompleted }.thenByDescending { it.updatedAt })
}
