package com.hsos.notes

import java.util.UUID

data class Note(
    val id: String,
    val title: String,
    val body: String,
    val modifiedAt: Long,
)

fun createNote(title: String, body: String, now: Long = System.currentTimeMillis()): Note =
    Note(
        id = UUID.randomUUID().toString(),
        title = title.trim(),
        body = body.trim(),
        modifiedAt = now,
    )

fun filterNotes(notes: List<Note>, query: String): List<Note> {
    val normalized = query.trim()
    return notes
        .filter {
            normalized.isEmpty() ||
                it.title.contains(normalized, ignoreCase = true) ||
                it.body.contains(normalized, ignoreCase = true)
        }
        .sortedByDescending { it.modifiedAt }
}
