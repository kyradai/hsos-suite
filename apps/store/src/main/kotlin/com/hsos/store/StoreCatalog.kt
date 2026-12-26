package com.hsos.store

enum class AppAvailability { AVAILABLE, IN_DEVELOPMENT, PLANNED }

data class StoreApp(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val availability: AppAvailability,
    val isEssential: Boolean = false,
)

val initialCatalog = listOf(
    StoreApp("phone", "Phone", "Calls, dialler and call history.", "Communication", AppAvailability.PLANNED, true),
    StoreApp("messages", "Messages", "SMS and MMS conversations.", "Communication", AppAvailability.PLANNED, true),
    StoreApp("contacts", "Contacts", "Your contacts, groups and favourites.", "Communication", AppAvailability.PLANNED, true),
    StoreApp("share", "Share", "Send files using Quick Share, compatible AirDrop routes and HSOS Share.", "Sharing", AppAvailability.IN_DEVELOPMENT, true),
    StoreApp("files", "Files", "Browse and organise files on your device.", "Files", AppAvailability.PLANNED, true),
    StoreApp("writer", "Writer", "Create and edit documents offline.", "Office", AppAvailability.PLANNED, true),
    StoreApp("sheets", "Sheets", "Work with spreadsheets and formulas.", "Office", AppAvailability.PLANNED, true),
    StoreApp("slides", "Slides", "Create and present slide decks.", "Office", AppAvailability.PLANNED, true),
    StoreApp("pdf", "PDF", "Read and annotate PDF documents.", "Office", AppAvailability.PLANNED, true),
    StoreApp("notes", "Notes", "Quick notes stored privately on your device.", "Productivity", AppAvailability.IN_DEVELOPMENT, true),
    StoreApp("calculator", "Calculator", "Fast, offline arithmetic with expression support.", "Productivity", AppAvailability.IN_DEVELOPMENT, true),
    StoreApp("tasks", "Tasks", "Offline task list with completion, search and filters.", "Productivity", AppAvailability.IN_DEVELOPMENT, true),
    StoreApp("calendar", "Calendar", "Plan events and manage your schedule.", "Productivity", AppAvailability.PLANNED, true),
    StoreApp("draw", "Draw", "Create diagrams and vector artwork.", "Office", AppAvailability.PLANNED),
    StoreApp("paint", "Paint", "A lightweight raster painting tool.", "Office", AppAvailability.PLANNED),
    StoreApp("scan", "Scan", "Scan pages and extract text with OCR.", "Productivity", AppAvailability.PLANNED),
    StoreApp("music", "Music", "Play local music files.", "Media", AppAvailability.PLANNED),
    StoreApp("gallery", "Gallery", "Browse and organise photos.", "Media", AppAvailability.PLANNED),
    StoreApp("browser", "Browser", "A privacy-conscious web browser.", "Internet", AppAvailability.PLANNED),
)

fun filterCatalog(apps: List<StoreApp>, query: String, category: String?): List<StoreApp> {
    val normalizedQuery = query.trim().lowercase()
    return apps.filter { app ->
        val matchesQuery = normalizedQuery.isEmpty() ||
            app.name.lowercase().contains(normalizedQuery) ||
            app.description.lowercase().contains(normalizedQuery)
        val matchesCategory = category == null || app.category == category
        matchesQuery && matchesCategory
    }
}
