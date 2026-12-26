package com.hsos.tasks

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class TaskItemTest {
    @Test fun createTaskTrimsFieldsAndUsesProvidedTimestamp() {
        val task = createTask("  Buy groceries  ", "  Bread and milk  ", now = 123L)
        assertEquals("Buy groceries", task.title)
        assertEquals("Bread and milk", task.details)
        assertEquals(123L, task.createdAt)
        assertEquals(123L, task.updatedAt)
        assertFalse(task.isCompleted)
        assertTrue(task.id.isNotBlank())
    }

    @Test fun rejectsBlankTaskTitles() {
        assertThrows(IllegalArgumentException::class.java) {
            createTask("  ")
        }
    }

    @Test fun filtersActiveAndCompletedTasks() {
        val tasks = listOf(
            TaskItem("active", "Call home", "", false, 1L, 3L),
            TaskItem("done", "Pay bill", "", true, 2L, 4L),
        )
        assertEquals(listOf("active"), filterTasks(tasks, "", TaskFilter.ACTIVE).map { it.id })
        assertEquals(listOf("done"), filterTasks(tasks, "", TaskFilter.COMPLETED).map { it.id })
    }

    @Test fun searchMatchesTitleAndDetailsCaseInsensitively() {
        val tasks = listOf(
            TaskItem("one", "Shopping", "Buy bread", false, 1L, 1L),
            TaskItem("two", "Ideas", "Read a book", false, 2L, 2L),
        )
        assertEquals(listOf("one"), filterTasks(tasks, "BREAD", TaskFilter.ALL).map { it.id })
        assertEquals(listOf("two"), filterTasks(tasks, "ideas", TaskFilter.ALL).map { it.id })
    }

    @Test fun activeTasksSortBeforeCompletedTasks() {
        val tasks = listOf(
            TaskItem("done", "Done", "", true, 1L, 10L),
            TaskItem("active-old", "Old active", "", false, 2L, 2L),
            TaskItem("active-new", "New active", "", false, 3L, 3L),
        )
        assertEquals(
            listOf("active-new", "active-old", "done"),
            filterTasks(tasks, "", TaskFilter.ALL).map { it.id },
        )
    }
}
