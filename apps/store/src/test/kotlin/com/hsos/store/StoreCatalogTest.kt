package com.hsos.store

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreCatalogTest {
    @Test fun catalogIdsAreUnique() {
        val ids = initialCatalog.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun searchMatchesNameAndDescriptionCaseInsensitively() {
        assertEquals(listOf("writer"), filterCatalog(initialCatalog, "WRITER", null).map { it.id })
        assertEquals(listOf("share"), filterCatalog(initialCatalog, "AirDrop", null).map { it.id })
        assertEquals(listOf("tasks"), filterCatalog(initialCatalog, "filters", null).map { it.id })
    }

    @Test fun categoryFilterOnlyReturnsSelectedCategory() {
        val result = filterCatalog(initialCatalog, "", "Office")
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.category == "Office" })
    }

    @Test fun emptySearchReturnsWholeCatalog() {
        assertEquals(initialCatalog.size, filterCatalog(initialCatalog, "  ", null).size)
    }

    @Test fun productivityEssentialsAreListedCorrectly() {
        val ids = listOf("notes", "calculator", "tasks")
        ids.forEach { id ->
            val app = initialCatalog.single { it.id == id }
            assertTrue(app.isEssential)
            assertEquals(AppAvailability.IN_DEVELOPMENT, app.availability)
        }
    }
}
