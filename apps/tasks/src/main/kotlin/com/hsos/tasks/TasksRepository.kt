package com.hsos.tasks

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Stores tasks in private local preferences. No account or network is used. */
class TasksRepository(context: Context) {
    private val preferences = context.getSharedPreferences("hsos_tasks_v1", Context.MODE_PRIVATE)

    fun load(): List<TaskItem> {
        val stored = preferences.getString(KEY_TASKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(stored)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id")
                    val title = item.optString("title")
                    if (id.isBlank() || title.isBlank()) continue
                    add(
                        TaskItem(
                            id = id,
                            title = title,
                            details = item.optString("details"),
                            isCompleted = item.optBoolean("isCompleted"),
                            createdAt = item.optLong("createdAt"),
                            updatedAt = item.optLong("updatedAt"),
                        ),
                    )
                }
            }.sortedWith(compareBy<TaskItem> { it.isCompleted }.thenByDescending { it.updatedAt })
        }.getOrDefault(emptyList())
    }

    fun save(tasks: List<TaskItem>) {
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("details", task.details)
                    .put("isCompleted", task.isCompleted)
                    .put("createdAt", task.createdAt)
                    .put("updatedAt", task.updatedAt),
            )
        }
        preferences.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    private companion object {
        const val KEY_TASKS = "tasks"
    }
}
