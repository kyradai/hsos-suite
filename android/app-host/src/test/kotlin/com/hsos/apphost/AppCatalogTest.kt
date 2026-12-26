package com.hsos.apphost

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppCatalogTest {
    @Test fun allCatalogueEntriesHaveUniqueIds() {
        val ids = AppCatalog.profiles.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test fun everyCatalogueEntryHasDescriptionAndActions() {
        AppCatalog.profiles.forEach { profile ->
            assertTrue(profile.name.isNotBlank())
            assertTrue(profile.description.isNotBlank())
            assertTrue(profile.actions.isNotEmpty())
        }
    }

    @Test fun expectedFullCatalogueIsPresent() {
        assertEquals(83, AppCatalog.profiles.size)
        assertTrue(AppCatalog.find("phone") != null)
        assertTrue(AppCatalog.find("clipboard") != null)
        assertTrue(AppCatalog.find("private-browser") != null)
    }

    @Test fun selectedProvidersAreWiredToOfficialWebDestinations() {
        val mail = AppCatalog.find("mail")!!
        assertTrue(mail.actions.any { it.targetUrl == "https://mail.proton.me/" })
        assertTrue(mail.actions.any { it.targetUrl == "https://mail.google.com/" })
        assertTrue(AppCatalog.find("calls")!!.actions.any { it.targetUrl == "https://meet.google.com/" })
        assertTrue(AppCatalog.find("cloud")!!.actions.any { it.targetUrl == "https://drive.google.com/" })
        assertTrue(AppCatalog.find("podcasts")!!.actions.any { it.targetUrl == "https://music.youtube.com/" })
        assertTrue(AppCatalog.find("home")!!.actions.any { it.kind == ActionKind.HOME_ASSISTANT })
    }

    @Test fun sensitiveApplicationsShowSecurityNotice() {
        listOf("vault", "authenticator", "secure-notes", "encrypt").forEach { id ->
            val notice = AppCatalog.find(id)?.implementationNote.orEmpty()
            assertTrue(notice.contains("not enabled"))
        }
    }
}
