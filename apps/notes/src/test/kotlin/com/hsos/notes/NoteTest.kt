package com.hsos.notes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteTest {
    @Test fun createNoteTrimsInputAndUsesProvidedTimestamp() {
        val note = createNote("  Shopping  ", "  Bread and milk  ", now = 123L)
        assertEquals("Shopping", note.title)
        assertEquals("Bread and milk", note.body)
        assertEquals(123L, note.modifiedAt)
        assertTrue(note.id.isNotBlank())
    }

    @Test fun searchMatchesTitleAndBodyWithoutCaseSensitivity() {
        val notes = listOf(
            Note("1", "Shopping", "Buy bread", 10L),
            Note("2", "Ideas", "Build an app", 20L),
        )
        assertEquals(listOf("1"), filterNotes(notes, "BREAD").map { it.id })
        assertEquals(listOf("2"), filterNotes(notes, "ideas").map { it.id })
    }

    @Test fun notesAreSortedNewestFirst() {
        val notes = listOf(
            Note("older", "Old", "", 1L),
            Note("newer", "New", "", 2L),
        )
        assertEquals(listOf("newer", "older"), filterNotes(notes, "").map { it.id })
    }
}
