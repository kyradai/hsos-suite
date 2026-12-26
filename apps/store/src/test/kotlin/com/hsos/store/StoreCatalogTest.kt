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
    }

    @Test fun categoryFilterOnlyReturnsSelectedCategory() {
        val result = filterCatalog(initialCatalog, "", "Office")
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.category == "Office" })
    }

    @Test fun emptySearchReturnsWholeCatalog() {
        assertEquals(initialCatalog.size, filterCatalog(initialCatalog, "  ", null).size)
    }

    @Test fun firstProductivityAppsAreListedAsEssential() {
        val notes = initialCatalog.single { it.id == "notes" }
        val calculator = initialCatalog.single { it.id == "calculator" }
        assertTrue(notes.isEssential)
        assertTrue(calculator.isEssential)
        assertEquals(AppAvailability.IN_DEVELOPMENT, notes.availability)
        assertEquals(AppAvailability.IN_DEVELOPMENT, calculator.availability)
    }
}
