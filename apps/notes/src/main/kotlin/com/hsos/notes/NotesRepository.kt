package com.hsos.notes

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local-only note storage. Notes remain in this app's private preferences and are not uploaded.
 */
class NotesRepository(context: Context) {
    private val preferences = context.getSharedPreferences("hsos_notes_v1", Context.MODE_PRIVATE)

    fun load(): List<Note> {
        val stored = preferences.getString(KEY_NOTES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(stored)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id")
                    if (id.isBlank()) continue
                    add(
                        Note(
                            id = id,
                            title = item.optString("title"),
                            body = item.optString("body"),
                            modifiedAt = item.optLong("modifiedAt"),
                        ),
                    )
                }
            }.sortedByDescending { it.modifiedAt }
        }.getOrDefault(emptyList())
    }

    fun save(notes: List<Note>) {
        val array = JSONArray()
        notes.forEach { note ->
            array.put(
                JSONObject()
                    .put("id", note.id)
                    .put("title", note.title)
                    .put("body", note.body)
                    .put("modifiedAt", note.modifiedAt),
            )
        }
        preferences.edit().putString(KEY_NOTES, array.toString()).apply()
    }

    private companion object {
        const val KEY_NOTES = "notes"
    }
}
