package com.hsos.apphost

data class AppAction(
    val title: String,
    val description: String,
    val kind: ActionKind,
    val mimeType: String? = null,
    val suggestedFileName: String? = null,
    val targetUrl: String? = null,
)

enum class ActionKind {
    DIAL, SMS, CONTACTS, HOME_SETTINGS, SETTINGS, KEYBOARD_SETTINGS,
    CAMERA, ALARMS, CREATE_DOCUMENT, OPEN_DOCUMENT, PICK_IMAGE,
    PICK_AUDIO, PICK_VIDEO, OPEN_TREE, SHARE, RECORD_AUDIO, CALENDAR,
    MAPS, WIFI_SETTINGS, BLUETOOTH_SETTINGS, VPN_SETTINGS, DISPLAY_SETTINGS,
    BATTERY_SETTINGS, STORAGE_SETTINGS, APP_SETTINGS, ACCESSIBILITY_SETTINGS,
    NOTIFICATION_SETTINGS, SECURITY_SETTINGS, DEVICE_SETTINGS, MAIL, INFO,
    OPEN_URL, HOME_ASSISTANT,
}

data class AppProfile(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val actions: List<AppAction>,
    val implementationNote: String,
)

object AppCatalog {
    val profiles: List<AppProfile> = listOf(
        AppProfile(
            id = "phone",
            name = "HSOS Phone",
            category = "Core",
            description = "Dial pad, call UI, incoming-call interface, call history, favorites, supported call screening, and carrier voicemail integration where available.",
            actions = actionsFor("phone"),
            implementationNote = implementationNote("phone"),
        ),
        AppProfile(
            id = "messages",
            name = "HSOS Messages",
            category = "Core",
            description = "SMS and MMS conversations, attachments, group messaging where supported, search, notifications, and spam controls.",
            actions = actionsFor("messages"),
            implementationNote = implementationNote("messages"),
        ),
        AppProfile(
            id = "contacts",
            name = "HSOS Contacts",
            category = "Core",
            description = "Contact creation and editing, groups, favorites, photos, search, import/export, and Android Contacts Provider integration.",
            actions = actionsFor("contacts"),
            implementationNote = implementationNote("contacts"),
        ),
        AppProfile(
            id = "launcher",
            name = "HSOS Launcher",
            category = "Core",
            description = "Home screen, app drawer, folders, widgets, shortcuts, gestures, search, icon support, and wallpaper integration.",
            actions = actionsFor("launcher"),
            implementationNote = implementationNote("launcher"),
        ),
        AppProfile(
            id = "settings",
            name = "HSOS Settings",
            category = "Core",
            description = "HSOS application preferences and, in a future ROM, an integrated settings experience. Android-enforced settings remain under platform control.",
            actions = actionsFor("settings"),
            implementationNote = implementationNote("settings"),
        ),
        AppProfile(
            id = "keyboard",
            name = "HSOS Keyboard",
            category = "Core",
            description = "On-screen keyboard (IME), multilingual input, suggestions, layouts, privacy-conscious local dictionaries, and accessibility options.",
            actions = actionsFor("keyboard"),
            implementationNote = implementationNote("keyboard"),
        ),
        AppProfile(
            id = "camera",
            name = "HSOS Camera",
            category = "Core",
            description = "Camera capture, photo/video modes, camera controls exposed by the device, and MediaStore integration.",
            actions = actionsFor("camera"),
            implementationNote = implementationNote("camera"),
        ),
        AppProfile(
            id = "setup",
            name = "HSOS Setup",
            category = "Core",
            description = "First-run setup for HSOS applications; a future ROM may provide a separate system setup wizard.",
            actions = actionsFor("setup"),
            implementationNote = implementationNote("setup"),
        ),
        AppProfile(
            id = "clock",
            name = "HSOS Clock",
            category = "Core",
            description = "Alarms, timers, stopwatch, world clock, and supported alarm scheduling.",
            actions = actionsFor("clock"),
            implementationNote = implementationNote("clock"),
        ),
        AppProfile(
            id = "calculator",
            name = "HSOS Calculator",
            category = "Core",
            description = "Basic, scientific, programmer, and unit-conversion calculations.",
            actions = actionsFor("calculator"),
            implementationNote = implementationNote("calculator"),
        ),
        AppProfile(
            id = "writer",
            name = "HSOS Writer",
            category = "Office & Productivity",
            description = "Word-processor for rich text, pages, styles, tables, images, headers/footers, references, templates, and document export.",
            actions = actionsFor("writer"),
            implementationNote = implementationNote("writer"),
        ),
        AppProfile(
            id = "sheets",
            name = "HSOS Sheets",
            category = "Office & Productivity",
            description = "Spreadsheet editor with worksheets, formulas, formatting, charts, sorting, filtering, and CSV support.",
            actions = actionsFor("sheets"),
            implementationNote = implementationNote("sheets"),
        ),
        AppProfile(
            id = "slides",
            name = "HSOS Slides",
            category = "Office & Productivity",
            description = "Presentation editor with slides, layouts, text, images, shapes, charts, presenter mode, and export.",
            actions = actionsFor("slides"),
            implementationNote = implementationNote("slides"),
        ),
        AppProfile(
            id = "pdf",
            name = "HSOS PDF",
            category = "Office & Productivity",
            description = "PDF viewer and editor: navigation, search, annotations, forms, page operations, signing, creation, and export.",
            actions = actionsFor("pdf"),
            implementationNote = implementationNote("pdf"),
        ),
        AppProfile(
            id = "draw",
            name = "HSOS Draw",
            category = "Office & Productivity",
            description = "Vector drawing, diagrams, shapes, and illustration.",
            actions = actionsFor("draw"),
            implementationNote = implementationNote("draw"),
        ),
        AppProfile(
            id = "paint",
            name = "HSOS Paint",
            category = "Office & Productivity",
            description = "Raster drawing and basic image creation.",
            actions = actionsFor("paint"),
            implementationNote = implementationNote("paint"),
        ),
        AppProfile(
            id = "forms",
            name = "HSOS Forms",
            category = "Office & Productivity",
            description = "Create and complete forms, subject to supported document formats.",
            actions = actionsFor("forms"),
            implementationNote = implementationNote("forms"),
        ),
        AppProfile(
            id = "diagram",
            name = "HSOS Diagram",
            category = "Office & Productivity",
            description = "Flowcharts, mind maps, and structured diagrams.",
            actions = actionsFor("diagram"),
            implementationNote = implementationNote("diagram"),
        ),
        AppProfile(
            id = "notes",
            name = "HSOS Notes",
            category = "Office & Productivity",
            description = "Local notes, folders, search, formatting, and attachments.",
            actions = actionsFor("notes"),
            implementationNote = implementationNote("notes"),
        ),
        AppProfile(
            id = "tasks",
            name = "HSOS Tasks",
            category = "Office & Productivity",
            description = "To-do lists, priorities, deadlines, recurring tasks, and reminders.",
            actions = actionsFor("tasks"),
            implementationNote = implementationNote("tasks"),
        ),
        AppProfile(
            id = "calendar",
            name = "HSOS Calendar",
            category = "Office & Productivity",
            description = "Events, calendar views, reminders, and Android Calendar Provider integration.",
            actions = actionsFor("calendar"),
            implementationNote = implementationNote("calendar"),
        ),
        AppProfile(
            id = "journal",
            name = "HSOS Journal",
            category = "Office & Productivity",
            description = "Private, local-first personal journal.",
            actions = actionsFor("journal"),
            implementationNote = implementationNote("journal"),
        ),
        AppProfile(
            id = "scan",
            name = "HSOS Scan",
            category = "Office & Productivity",
            description = "Document capture, page correction, PDF creation, and optional OCR.",
            actions = actionsFor("scan"),
            implementationNote = implementationNote("scan"),
        ),
        AppProfile(
            id = "reader",
            name = "HSOS Reader",
            category = "Office & Productivity",
            description = "E-book reading, including EPUB and other evaluated formats.",
            actions = actionsFor("reader"),
            implementationNote = implementationNote("reader"),
        ),
        AppProfile(
            id = "templates",
            name = "HSOS Templates",
            category = "Office & Productivity",
            description = "Reusable document, spreadsheet, presentation, and form templates.",
            actions = actionsFor("templates"),
            implementationNote = implementationNote("templates"),
        ),
        AppProfile(
            id = "fonts",
            name = "HSOS Fonts",
            category = "Office & Productivity",
            description = "Font discovery and document typography support, within Android's installation restrictions.",
            actions = actionsFor("fonts"),
            implementationNote = implementationNote("fonts"),
        ),
        AppProfile(
            id = "print",
            name = "HSOS Print",
            category = "Office & Productivity",
            description = "Printing integration and print-job handling through Android's supported print framework.",
            actions = actionsFor("print"),
            implementationNote = implementationNote("print"),
        ),
        AppProfile(
            id = "files",
            name = "HSOS Files",
            category = "Files & Sharing",
            description = "File browsing, folders, search, file operations, SAF integration, and storage locations.",
            actions = actionsFor("files"),
            implementationNote = implementationNote("files"),
        ),
        AppProfile(
            id = "downloads",
            name = "HSOS Downloads",
            category = "Files & Sharing",
            description = "Download history and downloaded-file organization; may initially be a Files feature rather than a separate APK.",
            actions = actionsFor("downloads"),
            implementationNote = implementationNote("downloads"),
        ),
        AppProfile(
            id = "archive",
            name = "HSOS Archive",
            category = "Files & Sharing",
            description = "Create and extract supported archive formats.",
            actions = actionsFor("archive"),
            implementationNote = implementationNote("archive"),
        ),
        AppProfile(
            id = "share",
            name = "HSOS Share",
            category = "Files & Sharing",
            description = "Nearby, local-network, QR-assisted, and Android Sharesheet-based file sharing.",
            actions = actionsFor("share"),
            implementationNote = implementationNote("share"),
        ),
        AppProfile(
            id = "backup",
            name = "HSOS Backup",
            category = "Files & Sharing",
            description = "User-controlled local and optional encrypted backups.",
            actions = actionsFor("backup"),
            implementationNote = implementationNote("backup"),
        ),
        AppProfile(
            id = "sync",
            name = "HSOS Sync",
            category = "Files & Sharing",
            description = "Local-network-only device synchronization; no HSOS cloud account or relay is required.",
            actions = actionsFor("sync"),
            implementationNote = implementationNote("sync"),
        ),
        AppProfile(
            id = "cloud",
            name = "HSOS Cloud",
            category = "Files & Sharing",
            description = "Google Drive web app launcher; Google account and cloud storage are provided by Google.",
            actions = actionsFor("cloud"),
            implementationNote = implementationNote("cloud"),
        ),
        AppProfile(
            id = "gallery",
            name = "HSOS Gallery",
            category = "Media",
            description = "Photo and video library, albums, favorites, metadata, and MediaStore integration.",
            actions = actionsFor("gallery"),
            implementationNote = implementationNote("gallery"),
        ),
        AppProfile(
            id = "music",
            name = "HSOS Music",
            category = "Media",
            description = "Local audio library, playlists, queue, metadata, playback, and audio focus.",
            actions = actionsFor("music"),
            implementationNote = implementationNote("music"),
        ),
        AppProfile(
            id = "video",
            name = "HSOS Video",
            category = "Media",
            description = "Local video playback, subtitles, playback controls, and supported formats.",
            actions = actionsFor("video"),
            implementationNote = implementationNote("video"),
        ),
        AppProfile(
            id = "podcasts",
            name = "HSOS Podcasts",
            category = "Media",
            description = "YouTube Music podcast experience opened in the browser; RSS subscriptions remain in HSOS RSS.",
            actions = actionsFor("podcasts"),
            implementationNote = implementationNote("podcasts"),
        ),
        AppProfile(
            id = "recorder",
            name = "HSOS Recorder",
            category = "Media",
            description = "Voice and audio recording, subject to microphone permission and background restrictions.",
            actions = actionsFor("recorder"),
            implementationNote = implementationNote("recorder"),
        ),
        AppProfile(
            id = "photo",
            name = "HSOS Photo",
            category = "Media",
            description = "Basic photo editing, cropping, adjustments, and export.",
            actions = actionsFor("photo"),
            implementationNote = implementationNote("photo"),
        ),
        AppProfile(
            id = "audio",
            name = "HSOS Audio",
            category = "Media",
            description = "Audio library utilities and evaluated audio processing/conversion features.",
            actions = actionsFor("audio"),
            implementationNote = implementationNote("audio"),
        ),
        AppProfile(
            id = "comics",
            name = "HSOS Comics",
            category = "Media",
            description = "Local comic and image-based book reading.",
            actions = actionsFor("comics"),
            implementationNote = implementationNote("comics"),
        ),
        AppProfile(
            id = "browser",
            name = "HSOS Browser",
            category = "Internet",
            description = "Web browsing, tabs, bookmarks, downloads, privacy controls, and optional private browsing.",
            actions = actionsFor("browser"),
            implementationNote = implementationNote("browser"),
        ),
        AppProfile(
            id = "mail",
            name = "HSOS Mail",
            category = "Internet",
            description = "Provider launcher for Proton Mail and Gmail, with a future native IMAP/POP3/SMTP client planned.",
            actions = actionsFor("mail"),
            implementationNote = implementationNote("mail"),
        ),
        AppProfile(
            id = "rss",
            name = "HSOS RSS",
            category = "Internet",
            description = "RSS/Atom subscriptions, offline article reading, and feed organization.",
            actions = actionsFor("rss"),
            implementationNote = implementationNote("rss"),
        ),
        AppProfile(
            id = "translate",
            name = "HSOS Translate",
            category = "Internet",
            description = "Offline-first translation using downloadable on-device models, with Google Translate as an optional online fallback.",
            actions = actionsFor("translate"),
            implementationNote = implementationNote("translate"),
        ),
        AppProfile(
            id = "chat",
            name = "HSOS Chat",
            category = "Internet",
            description = "Optional internet messaging using documented, interoperable protocols.",
            actions = actionsFor("chat"),
            implementationNote = implementationNote("chat"),
        ),
        AppProfile(
            id = "meet",
            name = "HSOS Meet",
            category = "Internet",
            description = "Retired compatibility entry. Use HSOS Calls to open the official Google Meet web app.",
            actions = actionsFor("meet"),
            implementationNote = implementationNote("meet"),
        ),
        AppProfile(
            id = "calls",
            name = "HSOS Calls",
            category = "Internet",
            description = "Google Meet launcher for internet voice/video meetings; cellular calls remain in HSOS Phone.",
            actions = actionsFor("calls"),
            implementationNote = implementationNote("calls"),
        ),
        AppProfile(
            id = "nearby",
            name = "HSOS Nearby",
            category = "Internet",
            description = "Nearby-device discovery and local connection utilities, using supported Android APIs.",
            actions = actionsFor("nearby"),
            implementationNote = implementationNote("nearby"),
        ),
        AppProfile(
            id = "network",
            name = "HSOS Network",
            category = "Internet",
            description = "Network diagnostics, connection information, and troubleshooting tools.",
            actions = actionsFor("network"),
            implementationNote = implementationNote("network"),
        ),
        AppProfile(
            id = "wifi",
            name = "HSOS Wi-Fi",
            category = "Internet",
            description = "Wi-Fi information and user-mediated configuration through supported Android APIs.",
            actions = actionsFor("wifi"),
            implementationNote = implementationNote("wifi"),
        ),
        AppProfile(
            id = "bluetooth",
            name = "HSOS Bluetooth",
            category = "Internet",
            description = "Bluetooth device discovery and diagnostics within Android permission and pairing rules.",
            actions = actionsFor("bluetooth"),
            implementationNote = implementationNote("bluetooth"),
        ),
        AppProfile(
            id = "vpn",
            name = "HSOS VPN",
            category = "Internet",
            description = "VPN client integration through Android VpnService; connection requires user approval.",
            actions = actionsFor("vpn"),
            implementationNote = implementationNote("vpn"),
        ),
        AppProfile(
            id = "vault",
            name = "HSOS Vault",
            category = "Privacy & Security",
            description = "Password manager with protected local storage and secure import/export.",
            actions = actionsFor("vault"),
            implementationNote = implementationNote("vault"),
        ),
        AppProfile(
            id = "authenticator",
            name = "HSOS Authenticator",
            category = "Privacy & Security",
            description = "Time-based one-time passwords (TOTP) and protected secret storage.",
            actions = actionsFor("authenticator"),
            implementationNote = implementationNote("authenticator"),
        ),
        AppProfile(
            id = "secure-notes",
            name = "HSOS Secure Notes",
            category = "Privacy & Security",
            description = "Encrypted local notes.",
            actions = actionsFor("secure-notes"),
            implementationNote = implementationNote("secure-notes"),
        ),
        AppProfile(
            id = "encrypt",
            name = "HSOS Encrypt",
            category = "Privacy & Security",
            description = "File encryption and decryption using reviewed cryptographic libraries and formats.",
            actions = actionsFor("encrypt"),
            implementationNote = implementationNote("encrypt"),
        ),
        AppProfile(
            id = "privacy",
            name = "HSOS Privacy",
            category = "Privacy & Security",
            description = "Permission information, privacy education, and links to Android privacy controls.",
            actions = actionsFor("privacy"),
            implementationNote = implementationNote("privacy"),
        ),
        AppProfile(
            id = "app-privacy",
            name = "HSOS App Privacy",
            category = "Privacy & Security",
            description = "Installed-app overview and privacy-relevant information exposed by Android.",
            actions = actionsFor("app-privacy"),
            implementationNote = implementationNote("app-privacy"),
        ),
        AppProfile(
            id = "private-browser",
            name = "HSOS Private Browser",
            category = "Privacy & Security",
            description = "May be a mode within Browser rather than a separate application.",
            actions = actionsFor("private-browser"),
            implementationNote = implementationNote("private-browser"),
        ),
        AppProfile(
            id = "security",
            name = "HSOS Security",
            category = "Privacy & Security",
            description = "Local security checks and actionable guidance; must not claim to replace Android's security enforcement.",
            actions = actionsFor("security"),
            implementationNote = implementationNote("security"),
        ),
        AppProfile(
            id = "device",
            name = "HSOS Device",
            category = "Device",
            description = "Device model, Android version, hardware and software information exposed by the platform.",
            actions = actionsFor("device"),
            implementationNote = implementationNote("device"),
        ),
        AppProfile(
            id = "storage",
            name = "HSOS Storage",
            category = "Device",
            description = "Storage usage overview and user-accessible cleanup guidance.",
            actions = actionsFor("storage"),
            implementationNote = implementationNote("storage"),
        ),
        AppProfile(
            id = "battery",
            name = "HSOS Battery",
            category = "Device",
            description = "Battery status, supported usage information, and battery-setting shortcuts.",
            actions = actionsFor("battery"),
            implementationNote = implementationNote("battery"),
        ),
        AppProfile(
            id = "sensors",
            name = "HSOS Sensors",
            category = "Device",
            description = "Information from sensors available to the application.",
            actions = actionsFor("sensors"),
            implementationNote = implementationNote("sensors"),
        ),
        AppProfile(
            id = "display",
            name = "HSOS Display",
            category = "Device",
            description = "Display information and shortcuts to system display settings.",
            actions = actionsFor("display"),
            implementationNote = implementationNote("display"),
        ),
        AppProfile(
            id = "apps",
            name = "HSOS Apps",
            category = "Device",
            description = "Installed-application overview using package visibility rules and permitted APIs.",
            actions = actionsFor("apps"),
            implementationNote = implementationNote("apps"),
        ),
        AppProfile(
            id = "diagnostics",
            name = "HSOS Diagnostics",
            category = "Device",
            description = "Device troubleshooting and diagnostic reports based on available interfaces.",
            actions = actionsFor("diagnostics"),
            implementationNote = implementationNote("diagnostics"),
        ),
        AppProfile(
            id = "accessibility",
            name = "HSOS Accessibility",
            category = "Device",
            description = "Accessibility helpers and shortcuts; accessibility services only where justified and explicitly enabled.",
            actions = actionsFor("accessibility"),
            implementationNote = implementationNote("accessibility"),
        ),
        AppProfile(
            id = "notifications",
            name = "HSOS Notifications",
            category = "Device",
            description = "Notification preferences and helpers; notification-listener access only when a feature genuinely requires it.",
            actions = actionsFor("notifications"),
            implementationNote = implementationNote("notifications"),
        ),
        AppProfile(
            id = "emergency-info",
            name = "HSOS Emergency Info",
            category = "Device",
            description = "Emergency information shortcuts and supported Android integration; never replaces Android's emergency-call system.",
            actions = actionsFor("emergency-info"),
            implementationNote = implementationNote("emergency-info"),
        ),
        AppProfile(
            id = "maps",
            name = "HSOS Maps",
            category = "Personal Tools",
            description = "Maps and navigation, with offline map support where licensing and data sources permit.",
            actions = actionsFor("maps"),
            implementationNote = implementationNote("maps"),
        ),
        AppProfile(
            id = "weather",
            name = "HSOS Weather",
            category = "Personal Tools",
            description = "Weather information through configurable providers.",
            actions = actionsFor("weather"),
            implementationNote = implementationNote("weather"),
        ),
        AppProfile(
            id = "compass",
            name = "HSOS Compass",
            category = "Personal Tools",
            description = "Compass and orientation using available sensors.",
            actions = actionsFor("compass"),
            implementationNote = implementationNote("compass"),
        ),
        AppProfile(
            id = "finance",
            name = "HSOS Finance",
            category = "Personal Tools",
            description = "Local-first budgeting, expenses, and personal finance records.",
            actions = actionsFor("finance"),
            implementationNote = implementationNote("finance"),
        ),
        AppProfile(
            id = "habits",
            name = "HSOS Habits",
            category = "Personal Tools",
            description = "Habit tracking and reminders.",
            actions = actionsFor("habits"),
            implementationNote = implementationNote("habits"),
        ),
        AppProfile(
            id = "fitness",
            name = "HSOS Fitness",
            category = "Personal Tools",
            description = "Personal activity and fitness journal.",
            actions = actionsFor("fitness"),
            implementationNote = implementationNote("fitness"),
        ),
        AppProfile(
            id = "health",
            name = "HSOS Health",
            category = "Personal Tools",
            description = "Personal health journal and user-controlled data import.",
            actions = actionsFor("health"),
            implementationNote = implementationNote("health"),
        ),
        AppProfile(
            id = "wallet",
            name = "HSOS Wallet",
            category = "Personal Tools",
            description = "Local-first personal card/document organizer alongside optional Google Wallet handoff for payments and passes.",
            actions = actionsFor("wallet"),
            implementationNote = implementationNote("wallet"),
        ),
        AppProfile(
            id = "home",
            name = "HSOS Home",
            category = "Personal Tools",
            description = "Connects to a user-owned Home Assistant server through its web interface.",
            actions = actionsFor("home"),
            implementationNote = implementationNote("home"),
        ),
        AppProfile(
            id = "remote",
            name = "HSOS Remote",
            category = "Personal Tools",
            description = "RustDesk launcher; remote sessions use the official RustDesk client and its supported infrastructure.",
            actions = actionsFor("remote"),
            implementationNote = implementationNote("remote"),
        ),
        AppProfile(
            id = "clipboard",
            name = "HSOS Clipboard",
            category = "Personal Tools",
            description = "Clipboard helpers; background clipboard history is limited by Android privacy restrictions.",
            actions = actionsFor("clipboard"),
            implementationNote = implementationNote("clipboard"),
        ),
    )

    private val byId = profiles.associateBy(AppProfile::id)

    fun find(id: String): AppProfile? = byId[id]

    fun actionCoverage(): Set<String> = profiles.filter { it.actions.isNotEmpty() }.map { it.id }.toSet()
}

private fun action(
    title: String,
    description: String,
    kind: ActionKind,
    mimeType: String? = null,
    fileName: String? = null,
    url: String? = null,
) = AppAction(title, description, kind, mimeType, fileName, url)

private fun actionsFor(id: String): List<AppAction> = when (id) {
    "phone" -> listOf(
        action("Open dial pad", "Open Android's dialler. HSOS Phone is not registered as the default calling app yet.", ActionKind.DIAL),
        action("Open contacts", "View contacts through Android's Contacts Provider.", ActionKind.CONTACTS),
    )
    "messages" -> listOf(
        action("Compose SMS", "Open the installed SMS app using Android's messaging intent.", ActionKind.SMS),
        action("Set default SMS app", "Review Android's default-app settings. SMS/MMS role integration is still in development.", ActionKind.SETTINGS),
    )
    "contacts" -> listOf(
        action("View contacts", "Open contacts provided by Android and other installed contact apps.", ActionKind.CONTACTS),
        action("Import a contact file", "Choose a vCard or compatible contact file in Android's document picker.", ActionKind.OPEN_DOCUMENT, "text/vcard"),
    )
    "launcher" -> listOf(
        action("Choose default home app", "Open Android's Home app settings to choose a launcher.", ActionKind.HOME_SETTINGS),
        action("Home screen settings", "Open Android settings. A custom HSOS home screen is not part of this first integration build.", ActionKind.SETTINGS),
    )
    "settings" -> listOf(action("Open Android Settings", "Android retains control of protected system settings.", ActionKind.SETTINGS))
    "keyboard" -> listOf(action("Manage on-screen keyboards", "Open Android's keyboard and input-method settings. The HSOS IME service is still in development.", ActionKind.KEYBOARD_SETTINGS))
    "camera" -> listOf(
        action("Take a photo", "Hand capture to an installed Android camera app.", ActionKind.CAMERA),
        action("Choose a photo", "Open Android's photo/document picker.", ActionKind.PICK_IMAGE),
    )
    "setup" -> listOf(
        action("HSOS app information", "Open Android's app details for this installation.", ActionKind.APP_SETTINGS),
        action("Open system settings", "Android's first-run device setup remains platform controlled.", ActionKind.SETTINGS),
    )
    "clock" -> listOf(action("Open alarms", "Show alarms in the installed clock application.", ActionKind.ALARMS))
    "writer" -> listOf(
        action("Open a document", "Choose a DOCX or compatible document. Editing depends on an installed document handler.", ActionKind.OPEN_DOCUMENT, "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
        action("Create a text file", "Create a plain-text draft using Android's document provider.", ActionKind.CREATE_DOCUMENT, "text/plain", "New document.txt"),
    )
    "sheets" -> listOf(
        action("Open a spreadsheet", "Choose an XLSX spreadsheet in Android's document picker.", ActionKind.OPEN_DOCUMENT, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
        action("Create a CSV file", "Create a CSV file using an Android document provider.", ActionKind.CREATE_DOCUMENT, "text/csv", "New spreadsheet.csv"),
    )
    "slides" -> listOf(action("Open a presentation", "Choose a PPTX presentation using Android's document picker.", ActionKind.OPEN_DOCUMENT, "application/vnd.openxmlformats-officedocument.presentationml.presentation"))
    "pdf" -> listOf(action("Open a PDF", "Choose a PDF using Android's document picker. The full HSOS PDF editor is still in development.", ActionKind.OPEN_DOCUMENT, "application/pdf"))
    "draw", "diagram" -> listOf(action("Create an SVG file", "Create an SVG document. A full vector editor is not included in this integration shell.", ActionKind.CREATE_DOCUMENT, "image/svg+xml", "New drawing.svg"))
    "paint", "photo" -> listOf(action("Choose an image", "Choose an image from Android's document provider. Editing tools are still in development.", ActionKind.PICK_IMAGE))
    "forms" -> listOf(action("Open a PDF form", "Choose a PDF or form document. Form editing depends on an installed compatible handler.", ActionKind.OPEN_DOCUMENT, "application/pdf"))
    "calendar" -> listOf(
        action("Create an offline event", "Create an event in an available on-device Android calendar. Google sync is optional and is configured in Android account settings.", ActionKind.CALENDAR),
        action("Open Google Calendar", "Open the official Google Calendar web app in your browser. Sign-in is handled by Google.", ActionKind.OPEN_URL, url = "https://calendar.google.com/"),
    )
    "journal" -> listOf(action("Create a journal text file", "Create a local text entry through Android's document provider. Private in-app journal storage is still in development.", ActionKind.CREATE_DOCUMENT, "text/plain", "Journal entry.txt"))
    "scan" -> listOf(action("Capture a document", "Open an installed camera app. Page correction and OCR are still in development.", ActionKind.CAMERA))
    "reader" -> listOf(action("Open an EPUB book", "Choose an EPUB file. Full reading and library features are still in development.", ActionKind.OPEN_DOCUMENT, "application/epub+zip"))
    "templates" -> listOf(action("Create a template file", "Create a plain-text starter file through Android's document provider.", ActionKind.CREATE_DOCUMENT, "text/plain", "New template.txt"))
    "fonts" -> listOf(action("Open display settings", "Android controls system font installation and display configuration.", ActionKind.DISPLAY_SETTINGS))
    "print" -> listOf(action("Choose a PDF to print", "Open a PDF with an installed viewer or print provider.", ActionKind.OPEN_DOCUMENT, "application/pdf"))
    "files" -> listOf(
        action("Browse files", "Choose files using Android's Storage Access Framework.", ActionKind.OPEN_DOCUMENT, "*/*"),
        action("Choose a folder", "Grant access to a folder through Android's document provider.", ActionKind.OPEN_TREE),
    )
    "downloads" -> listOf(action("Browse downloaded files", "Choose a downloaded file through Android's document provider.", ActionKind.OPEN_DOCUMENT, "*/*"))
    "archive" -> listOf(action("Open an archive", "Choose a ZIP archive. Archive extraction and creation are still in development.", ActionKind.OPEN_DOCUMENT, "application/zip"))
    "share" -> listOf(
        action("Open Android Sharesheet", "Share text with installed Android share targets. Direct device-to-device interoperability is still in development.", ActionKind.SHARE),
        action("Choose a file", "Pick a file before sharing it with an installed share target.", ActionKind.OPEN_DOCUMENT, "*/*"),
    )
    "backup" -> listOf(action("Create a backup file", "Choose a destination for a placeholder backup file. Verified backup and encryption are not enabled yet.", ActionKind.CREATE_DOCUMENT, "application/octet-stream", "HSOS-backup.bin"))
    "sync" -> listOf(action("Local network sync", "HSOS Sync is intended for direct local-network transfers without a cloud account. The sync engine is not implemented in this build.", ActionKind.INFO))
    "cloud" -> listOf(action("Open Google Drive", "Open the official Google Drive web app in your browser.", ActionKind.OPEN_URL, url = "https://drive.google.com/"))
    "gallery" -> listOf(
        action("Choose photos", "Use Android's photo picker/document provider.", ActionKind.PICK_IMAGE),
        action("Choose videos", "Use Android's video picker/document provider.", ActionKind.PICK_VIDEO),
    )
    "music", "audio" -> listOf(action("Choose audio", "Choose local audio through Android's document provider. Playback library features are still in development.", ActionKind.PICK_AUDIO))
    "video" -> listOf(action("Choose a video", "Choose local video through Android's document provider. The full player is still in development.", ActionKind.PICK_VIDEO))
    "recorder" -> listOf(action("Open audio recorder", "Hand recording to an installed Android recording app. A background HSOS recorder is not included yet.", ActionKind.RECORD_AUDIO))
    "comics" -> listOf(action("Choose comic images", "Choose local comic/image files. A dedicated reader is still in development.", ActionKind.OPEN_DOCUMENT, "image/*"))
    "translate" -> listOf(
        action("Offline translation", "Offline model downloads and on-device translation are planned; no model is bundled in this build.", ActionKind.INFO),
        action("Open Google Translate", "Use Google Translate in your browser as an online fallback.", ActionKind.OPEN_URL, url = "https://translate.google.com/"),
    )
    "mail" -> listOf(
        action("Proton Mail", "Open Proton Mail on the web. For the full mobile experience, use the official Proton Mail app.", ActionKind.OPEN_URL, url = "https://mail.proton.me/"),
        action("Gmail", "Open Gmail on the web. Gmail account sign-in and security stay with Google.", ActionKind.OPEN_URL, url = "https://mail.google.com/"),
        action("Compose with an installed mail app", "Hand off a new message to an installed email app. Generic IMAP/POP3/SMTP account syncing is a separate HSOS Mail feature and is not implemented yet.", ActionKind.MAIL),
    )
    "nearby" -> listOf(action("Open sharing targets", "Open Android's Sharesheet. HSOS Nearby discovery is still in development.", ActionKind.SHARE))
    "wifi" -> listOf(action("Open Wi-Fi settings", "Wi-Fi changes remain under Android's user-mediated system controls.", ActionKind.WIFI_SETTINGS))
    "bluetooth" -> listOf(action("Open Bluetooth settings", "Pairing and device access remain under Android's system controls.", ActionKind.BLUETOOTH_SETTINGS))
    "vpn" -> listOf(
        action("Proton VPN", "Open the official Proton VPN Android download page. Install and sign in using the official Proton app; HSOS does not handle VPN credentials.", ActionKind.OPEN_URL, url = "https://protonvpn.com/download-android"),
        action("Other VPN provider", "Open Android VPN settings for a provider you configure yourself.", ActionKind.VPN_SETTINGS),
    )
    "privacy", "app-privacy" -> listOf(action("Open app permissions", "Review this app's permissions through Android settings.", ActionKind.APP_SETTINGS))
    "security" -> listOf(action("Open security settings", "Android retains responsibility for device security enforcement.", ActionKind.SECURITY_SETTINGS))
    "device" -> listOf(action("About this device", "Open Android's device information page.", ActionKind.DEVICE_SETTINGS))
    "storage" -> listOf(action("Open storage settings", "View storage information and cleanup controls provided by Android.", ActionKind.STORAGE_SETTINGS))
    "battery" -> listOf(action("Open battery settings", "View battery and power management controls provided by Android.", ActionKind.BATTERY_SETTINGS))
    "display" -> listOf(action("Open display settings", "Change display settings through Android.", ActionKind.DISPLAY_SETTINGS))
    "apps" -> listOf(action("Open installed apps", "Open Android's application settings.", ActionKind.APP_SETTINGS))
    "accessibility" -> listOf(action("Open accessibility settings", "Accessibility services require explicit user activation in Android.", ActionKind.ACCESSIBILITY_SETTINGS))
    "notifications" -> listOf(action("Open notification settings", "Manage notification permission and channels through Android.", ActionKind.NOTIFICATION_SETTINGS))
    "emergency-info" -> listOf(action("Open security and emergency settings", "Emergency calls and emergency services remain Android controlled.", ActionKind.SECURITY_SETTINGS))
    "maps" -> listOf(
        action("Open OpenStreetMap", "Open the OpenStreetMap website. Offline OSM map downloads and navigation remain native HSOS work in progress.", ActionKind.OPEN_URL, url = "https://www.openstreetmap.org/"),
        action("Open Google Maps", "Open Google Maps in your browser as an online alternative.", ActionKind.OPEN_URL, url = "https://www.google.com/maps/"),
    )
    "calls", "meet" -> listOf(
        action("Open Google Meet", "Launch the official Google Meet web experience in your browser. The separate HSOS Meet app is retired.", ActionKind.OPEN_URL, url = "https://meet.google.com/"),
    )
    "podcasts" -> listOf(
        action("Open YouTube Music", "Open YouTube Music in your browser. Podcast availability depends on your region and Google account.", ActionKind.OPEN_URL, url = "https://music.youtube.com/"),
    )
    "wallet" -> listOf(
        action("Open Google Wallet", "Open the official Google Wallet website. For NFC payments and passes, use the official Google Wallet Android app where supported.", ActionKind.OPEN_URL, url = "https://wallet.google.com/"),
        action("HSOS local wallet", "Local card/document storage is planned. Do not store payment credentials in this preview.", ActionKind.INFO),
    )
    "sync" -> listOf(
        action("Local network sync", "HSOS Sync is intended for direct local-network transfers without a cloud account. The sync engine is not implemented in this build.", ActionKind.INFO),
    )
    "cloud" -> listOf(
        action("Open Google Drive", "Open the official Google Drive web app in your browser.", ActionKind.OPEN_URL, url = "https://drive.google.com/"),
    )
    "remote" -> listOf(
        action("Get RustDesk", "Open the official RustDesk download page. Install the official Android app for remote-control sessions.", ActionKind.OPEN_URL, url = "https://rustdesk.com/download/"),
    )
    "home" -> listOf(
        action("Connect Home Assistant", "Enter the address of your own Home Assistant server. The address stays on this device.", ActionKind.HOME_ASSISTANT),
        action("Home Assistant website", "Open the official Home Assistant project website.", ActionKind.OPEN_URL, url = "https://www.home-assistant.io/"),
    )
    else -> listOf(action("Feature status", implementationNote(id), ActionKind.INFO))
}

private fun implementationNote(id: String): String = when (id) {
    "vault", "authenticator", "secure-notes", "encrypt" ->
        "Security-sensitive storage and cryptography are intentionally not enabled in this first build. Do not enter real passwords, authentication secrets, or private documents here."
    "browser", "private-browser" ->
        "A dedicated browser engine, cookie isolation, and private-session controls are not included yet. This build does not claim to provide private browsing."
    "meet" ->
        "Retired compatibility package. Use HSOS Calls to open Google Meet in the browser."
    "calls", "podcasts", "cloud", "vpn", "remote" ->
        "This app opens an official third-party web service or download page. Account sign-in and service operation remain with that provider."
    "home" ->
        "Connects to a Home Assistant server that you own or administer. No remote endpoint or account is supplied by HSOS."
    "sync" ->
        "Local-network synchronization is planned; no cloud account or remote relay is used."
    "chat" ->
        "HSOS Chat is planned as Bluetooth LE peer discovery with encrypted store-and-forward mesh relaying. This first build does not transmit messages."
    "mail" ->
        "Proton Mail and Gmail are opened through their official web experiences. Native IMAP/POP3/SMTP synchronization is not implemented yet."
    "calendar", "maps", "translate", "wallet", "rss", "weather", "compass", "sensors", "diagnostics", "finance", "habits", "fitness", "health", "clipboard" ->
        "The selected offline-first feature is still being implemented. Online provider links are optional fallbacks."
    else ->
        "This is the first installable integration build. The dedicated HSOS feature is still in development; the action above only hands off to a supported Android system feature."
}
