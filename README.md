# HSOS Suite

**A lightweight, privacy-respecting, open-source application ecosystem for Android.**

HSOS Suite is a family of independent Android applications intended to replace as much of the everyday Android application ecosystem as practical. The long-term goal is to make HSOS applications the default, integrated application family in a future custom Android ROM.

> **Project boundary:** HSOS Suite is an Android application ecosystem. It is not HomeServer OS, a Linux distribution, an Android ROM, or a server-management platform. A future HSOS Android ROM is a separate platform project that may preinstall and integrate HSOS Suite applications.

**Status:** The repository defines 84 independently installable Android APK targets. A subset now has dedicated native screens and local functionality; most targets still use a shared Android integration shell with system-intent handoffs rather than complete app-specific implementations. The verified implementation snapshot below distinguishes working features from planned work. The `hsosSuite` CI task checks the Rust workspace and tests, lints, assembles, signs, validates, and publishes all 84 APKs. A successful APK build is not evidence that an app is feature-complete.


## Verified implementation snapshot

This section describes source code that exists on `main`; it is not a roadmap or a claim of feature completeness. It must be updated whenever implementation changes.

### Dedicated app functionality present in source

| App or group | Verified implementation | Important limits |
|---|---|---|
| **Calculator** | Native Compose calculator screen, expression parser/evaluator, and evaluator unit tests. | The current implementation is a basic expression calculator, not the full planned scientific/programmer/unit-conversion suite. |
| **Notes** | Native note list and editor with create, edit, delete, search, and local private-preferences persistence; unit tests exist. | No sync, attachments, rich-text editor, or multi-device storage yet. |
| **Tasks** | Native task list with create, edit, delete, completion toggles, search, All/Active/Done filters, and local persistence; unit tests exist. | Recurrence, due-date scheduling, and reminder delivery are not implemented yet. |
| **Contacts** | Native contact browser, runtime `READ_CONTACTS` request with an explanation and denial/retry state, search by name/number, add through Android's contact editor, open contact details, and call/message handoffs. | The current screen is a phone-number contact browser; in-app editing, groups, favorites, import/export, and full contact management are not complete. |
| **Phone** | Native numeric dial pad and number entry; opens Android's system dialler with `ACTION_DIAL`. | Not a default dialler; it does not place calls itself or provide incoming-call UI, call history, favorites, or call screening. |
| **Calendar** | Local offline event list with event creation, deletion, and private on-device persistence. | No full calendar grid, recurring events, reminders, or native Calendar Provider synchronization yet. |
| **Weather** | City lookup, current conditions, seven-day forecast through Open-Meteo, cached snapshots, and cached-data fallback when refresh fails. | Requires network access for new locations and fresh forecasts; it is not a fully offline weather service. |
| **Launcher** | Native app drawer, installed-app discovery, search, icon customization, and monochrome icon-mask handling with adaptive-icon support where available. | This is an early launcher implementation; widgets, folders, gestures, and full home-screen replacement behavior are not complete. |
| **Device utilities** | Shared native information screens for device, storage, battery, sensors, compass, and display; reads available device/sensor/battery information and links to Android settings where appropriate. | These are information and settings-shortcut tools, not privileged system-control apps. |
| **Store** | Native catalogue browsing/filtering, web-service entries, latest GitHub release lookup, and links to published APK assets. | It does not silently install apps, provide a complete in-app download manager, or yet provide full installed-version/update management. |

### Integration-shell apps

The remaining catalogue entries currently route through a shared Compose integration screen. Depending on the app, that screen can show its catalogue description and offer supported Android intents, settings pages, document pickers, external web services, or an informational status. These handoffs are useful starting points, but they are **not** implementations of the planned native app.

In particular, the presence of APK targets for Writer, Sheets, Slides, PDF, Messages, Files, Gallery, Music, Mail, Maps, Translate, VPN, Vault, and the other catalogue entries must not be interpreted as those full applications already existing.

### Rust implementation status

The Cargo workspace currently contains one crate, `hsos-core`. Its implemented functionality is a validated `AppId` type and unit tests. The repository does **not yet** contain the planned shared Rust database, crypto, networking, sync, office/PDF engines, or Kotlin–Rust UniFFI/JNI bridge. Most app behavior is currently Kotlin/Jetpack Compose or Android integration code. Rust-first application logic remains an active architecture task.

### Build and release pipeline

The `.github/workflows/ci.yml` workflow runs Rust formatting, Clippy, and tests, then runs the single `hsosSuite` Gradle task across the app modules. It validates that the catalogue contains 84 targets, checks APK package IDs, verifies release signatures and a consistent signing certificate, calculates SHA-256 hashes, and publishes the signed APKs as GitHub Release assets. APK availability is confirmed only after the workflow completes and the release assets are verified.


---

## Contents

- [Vision and principles](#vision-and-principles)
- [Product families and application catalogue](#product-families-and-application-catalogue)
- [Application boundaries](#application-boundaries)
- [Android compatibility and system integration](#android-compatibility-and-system-integration)
- [Architecture](#architecture)
- [Repository layout](#repository-layout)
- [Rust-first development approach](#rust-first-development-approach)
- [Office and document ecosystem](#office-and-document-ecosystem)
- [Design system](#design-system)
- [Privacy and security](#privacy-and-security)
- [Performance and quality](#performance-and-quality)
- [Build and development](#build-and-development)
- [Testing and device validation](#testing-and-device-validation)
- [Roadmap](#roadmap)
- [Releases and distribution](#releases-and-distribution)
- [Contribution and project workflow](#contribution-and-project-workflow)
- [Documentation](#documentation)
- [License](#license)

---

## Vision and principles

HSOS Suite aims to give Android users a coherent, useful alternative to bundled application ecosystems from Google, device manufacturers, and other vendors.

Every application should aim to be:

- Free and open-source.
- Lightweight, responsive, and reliable.
- Respectful of privacy, with no advertising or tracking.
- Offline-first whenever the feature permits it.
- Useful without an HSOS account or cloud service.
- Independently installable and removable.
- Consistent with the HSOS design language.
- Accessible and compatible with ordinary Android devices.
- Clear about its permissions and platform limitations.

We will prioritize real usefulness, reliability, security, and compatibility over application count. A feature should not become a separate application unless independent installation, permissions, lifecycle, or user experience makes that separation worthwhile.

### Two deployment environments

1. **Standard Android:** HSOS applications are ordinary installable apps. They use public Android APIs, user-granted permissions, and Android's default-app role mechanisms.
2. **Future HSOS Android ROM:** the ROM may preinstall HSOS applications, configure default handlers, provide approved privileged integrations, and include platform-level components where genuinely necessary.

Applications must not require the custom ROM to function. ROM-only capabilities must be isolated behind optional integration interfaces and must have safe behavior on standard Android.

---

## Product families and application catalogue

The catalogue is the intended product scope. It is not a statement that these applications have already been implemented. Names and boundaries may be refined as development and technical evaluation progress.

Priority guide:

- **P0 — Foundation:** essential phone experience and platform foundations.
- **P1 — Everyday:** common daily-use applications.
- **P2 — Extended:** productivity, privacy, media, and connectivity.
- **P3 — Optional:** specialized tools and services.

### 1. HSOS Core — P0

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Phone** | Dial pad, call UI, incoming-call interface, call history, favorites, supported call screening, and carrier voicemail integration where available. |
| **HSOS Messages** | SMS and MMS conversations, attachments, group messaging where supported, search, notifications, and spam controls. |
| **HSOS Contacts** | Contact creation and editing, groups, favorites, photos, search, import/export, and Android Contacts Provider integration. |
| **HSOS Launcher** | Home screen, app drawer, folders, widgets, shortcuts, gestures, search, icon support, and wallpaper integration. |
| **HSOS Settings** | HSOS application preferences and, in a future ROM, an integrated settings experience. Android-enforced settings remain under platform control. |
| **HSOS Keyboard** | On-screen keyboard (IME), multilingual input, suggestions, layouts, privacy-conscious local dictionaries, and accessibility options. |
| **HSOS Camera** | Camera capture, photo/video modes, camera controls exposed by the device, and MediaStore integration. |
| **HSOS Setup** | First-run setup for HSOS applications; a future ROM may provide a separate system setup wizard. |
| **HSOS Clock** | Alarms, timers, stopwatch, world clock, and supported alarm scheduling. |
| **HSOS Calculator** | Basic, scientific, programmer, and unit-conversion calculations. |

### 2. HSOS Productivity and Office — P1/P2

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Writer** | Word-processor for rich text, pages, styles, tables, images, headers/footers, references, templates, and document export. |
| **HSOS Sheets** | Spreadsheet editor with worksheets, formulas, formatting, charts, sorting, filtering, and CSV support. |
| **HSOS Slides** | Presentation editor with slides, layouts, text, images, shapes, charts, presenter mode, and export. |
| **HSOS PDF** | PDF viewer and editor: navigation, search, annotations, forms, page operations, signing, creation, and export. |
| **HSOS Draw** | Vector drawing, diagrams, shapes, and illustration. |
| **HSOS Paint** | Raster drawing and basic image creation. |
| **HSOS Forms** | Create and complete forms, subject to supported document formats. |
| **HSOS Diagram** | Flowcharts, mind maps, and structured diagrams. |
| **HSOS Notes** | Local notes, folders, search, formatting, and attachments. |
| **HSOS Tasks** | To-do lists, priorities, deadlines, recurring tasks, and reminders. |
| **HSOS Calendar** | Events, calendar views, reminders, and Android Calendar Provider integration. |
| **HSOS Journal** | Private, local-first personal journal. |
| **HSOS Scan** | Document capture, page correction, PDF creation, and optional OCR. |
| **HSOS Reader** | E-book reading, including EPUB and other evaluated formats. |
| **HSOS Templates** | Reusable document, spreadsheet, presentation, and form templates. |
| **HSOS Fonts** | Font discovery and document typography support, within Android's installation restrictions. |
| **HSOS Print** | Printing integration and print-job handling through Android's supported print framework. |

**Office goal:** provide a practical, offline-capable alternative to Microsoft Office and Google productivity applications. Prioritize DOCX, XLSX, PPTX, ODT, ODS, ODP, CSV, and PDF compatibility. Exact feature parity is not assumed; compatibility must be tested with real-world documents.

The four principal editors (Writer, Sheets, Slides, PDF) should be independently installable. An optional **HSOS Office** hub may provide a unified entry point without being a required runtime dependency.

### 3. HSOS Files and Sharing — P1

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Files** | File browsing, folders, search, file operations, SAF integration, and storage locations. |
| **HSOS Downloads** | Download history and downloaded-file organization; may initially be a Files feature rather than a separate APK. |
| **HSOS Archive** | Create and extract supported archive formats. |
| **HSOS Share** | Nearby, local-network, QR-assisted, and Android Sharesheet-based file sharing. |
| **HSOS Backup** | User-controlled local and optional encrypted backups. |
| **HSOS Sync** | Optional file synchronization with user-selected endpoints. |
| **HSOS Cloud** | Optional client for compatible cloud-storage services; no mandatory HSOS cloud. |

### 4. HSOS Media and Creativity — P1/P2

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Gallery** | Photo and video library, albums, favorites, metadata, and MediaStore integration. |
| **HSOS Music** | Local audio library, playlists, queue, metadata, playback, and audio focus. |
| **HSOS Video** | Local video playback, subtitles, playback controls, and supported formats. |
| **HSOS Podcasts** | Podcast feeds, subscriptions, downloads, and playback. |
| **HSOS Recorder** | Voice and audio recording, subject to microphone permission and background restrictions. |
| **HSOS Photo** | Basic photo editing, cropping, adjustments, and export. |
| **HSOS Audio** | Audio library utilities and evaluated audio processing/conversion features. |
| **HSOS Comics** | Local comic and image-based book reading. |

### 5. HSOS Internet and Communication — P1/P2

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Browser** | Web browsing, tabs, bookmarks, downloads, privacy controls, and optional private browsing. |
| **HSOS Mail** | Email client supporting standard, documented mail protocols and provider configurations. |
| **HSOS RSS** | RSS/Atom subscriptions, offline article reading, and feed organization. |
| **HSOS Translate** | Translation with offline language packs where suitable models are available. |
| **HSOS Chat** | Optional internet messaging using documented, interoperable protocols. |
| **HSOS Meet** | Optional voice/video meetings, subject to network and service requirements. |
| **HSOS Calls** | Optional internet voice/video calling; distinct from the cellular Phone application. |
| **HSOS Nearby** | Nearby-device discovery and local connection utilities, using supported Android APIs. |
| **HSOS Network** | Network diagnostics, connection information, and troubleshooting tools. |
| **HSOS Wi-Fi** | Wi-Fi information and user-mediated configuration through supported Android APIs. |
| **HSOS Bluetooth** | Bluetooth device discovery and diagnostics within Android permission and pairing rules. |
| **HSOS VPN** | VPN client integration through Android VpnService; connection requires user approval. |

### 6. HSOS Privacy and Security — P1/P2

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Vault** | Password manager with protected local storage and secure import/export. |
| **HSOS Authenticator** | Time-based one-time passwords (TOTP) and protected secret storage. |
| **HSOS Secure Notes** | Encrypted local notes. |
| **HSOS Encrypt** | File encryption and decryption using reviewed cryptographic libraries and formats. |
| **HSOS Privacy** | Permission information, privacy education, and links to Android privacy controls. |
| **HSOS App Privacy** | Installed-app overview and privacy-relevant information exposed by Android. |
| **HSOS Private Browser** | May be a mode within Browser rather than a separate application. |
| **HSOS Security** | Local security checks and actionable guidance; must not claim to replace Android's security enforcement. |

### 7. HSOS Device Utilities — P2

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Device** | Device model, Android version, hardware and software information exposed by the platform. |
| **HSOS Storage** | Storage usage overview and user-accessible cleanup guidance. |
| **HSOS Battery** | Battery status, supported usage information, and battery-setting shortcuts. |
| **HSOS Sensors** | Information from sensors available to the application. |
| **HSOS Display** | Display information and shortcuts to system display settings. |
| **HSOS Apps** | Installed-application overview using package visibility rules and permitted APIs. |
| **HSOS Diagnostics** | Device troubleshooting and diagnostic reports based on available interfaces. |
| **HSOS Accessibility** | Accessibility helpers and shortcuts; accessibility services only where justified and explicitly enabled. |
| **HSOS Notifications** | Notification preferences and helpers; notification-listener access only when a feature genuinely requires it. |
| **HSOS Emergency Info** | Emergency information shortcuts and supported Android integration; never replaces Android's emergency-call system. |

### 8. HSOS Maps and Personal Tools — P2/P3

| Planned application | Purpose and planned capabilities |
|---|---|
| **HSOS Maps** | Maps and navigation, with offline map support where licensing and data sources permit. |
| **HSOS Weather** | Weather information through configurable providers. |
| **HSOS Compass** | Compass and orientation using available sensors. |
| **HSOS Finance** | Local-first budgeting, expenses, and personal finance records. |
| **HSOS Habits** | Habit tracking and reminders. |
| **HSOS Fitness** | Personal activity and fitness journal. |
| **HSOS Health** | Personal health journal and user-controlled data import. |
| **HSOS Wallet** | Personal cards, loyalty information, and document organization; payment functionality is not assumed. |
| **HSOS Home** | Smart-home client and optional integrations. |
| **HSOS Remote** | Remote desktop client using evaluated protocols. |
| **HSOS Clipboard** | Clipboard helpers; background clipboard history is limited by Android privacy restrictions. |

### 9. Future ROM-integrated components

Some experiences may require platform-level integration rather than an ordinary APK:

- System updater and verified OS update flow.
- System permission controller and privileged permission allowlists.
- Package installer integration.
- System setup wizard.
- System settings and device configuration.
- System UI, status bar, quick settings, and lock-screen integration.
- Emergency interface integration.
- Hardware abstraction and device-specific services.
- System-wide backup/restore integration.
- Default-app configuration and privileged service management.

These are future ROM/platform responsibilities. They are not promises that ordinary HSOS applications can control the operating system.

---

## Application boundaries

The catalogue is a product map, not a requirement to create a separate APK for every row.

A feature should become a standalone application when it has a distinct user purpose, lifecycle, permissions, distribution value, or maintenance boundary. Otherwise it should be a feature or module of a related application.

Examples:

- Downloads can initially be a section of Files.
- Private browsing can initially be a Browser mode.
- Office can offer four independent editors plus an optional hub.
- Audio utilities can be part of Music until a separate app is justified.
- Notification helpers must not become a broad notification-monitoring service without a compelling, transparent use case.

Every published application must have its own application ID, manifest, permission declarations, tests, release notes, and independently installable APK.

Planned package namespace:

`com.hsos.<application>`

Examples:

- `com.hsos.phone`
- `com.hsos.messages`
- `com.hsos.contacts`
- `com.hsos.launcher`
- `com.hsos.writer`
- `com.hsos.sheets`
- `com.hsos.slides`
- `com.hsos.pdf`

Package IDs must be checked for availability and finalized before the first public release. Once published, package IDs and signing identities must remain stable.

---

## Android compatibility and system integration

HSOS Suite targets ordinary Android devices first. It must not require root, a custom ROM, or privileged permissions for its baseline functionality.

### Default applications and roles

Where Android exposes a role, HSOS should use the official role-request flow and explain why it is needed.

| Capability | Standard Android approach | Important limitation |
|---|---|---|
| Default dialer | Implement required Telecom integration, including the applicable InCallService contract, and request the dialer role. | Carrier and system behavior varies. |
| Default SMS app | Implement the required SMS application components and request the SMS role. | SMS/MMS access is role- and platform-controlled. |
| Contacts | Contacts Provider and runtime permissions. | Account synchronization depends on configured providers/adapters. |
| Launcher | Implement Home intent handling; user chooses the default Home app. | OEM behavior and widget support must be tested. |
| Browser | Handle web intents and request the browser role where supported. | Some links may be explicitly handled by other apps. |
| Calendar | Calendar Provider and runtime permissions. | Provider data remains subject to user permission. |
| Files | Storage Access Framework and MediaStore. | Broad filesystem access is not assumed. |
| Notifications | Notification APIs. | Notification-listener access is special user-authorized access. |
| VPN | Android VpnService. | User approval is required; VPN operation has lifecycle constraints. |
| Biometrics | BiometricPrompt and Android Keystore. | Depends on device hardware and enrollment. |
| Background work | WorkManager and platform scheduling APIs. | Android may defer or restrict background execution. |
| Widgets | AppWidget framework. | Host launcher controls widget placement and behavior. |
| Backup | Android-supported backup mechanisms and user-selected destinations. | Not all application or system data is accessible. |
| Camera/microphone | Camera and audio APIs. | Runtime permissions and background-use restrictions apply. |
| Bluetooth/location | Version-appropriate platform APIs and permissions. | Permission requirements differ across Android releases. |

### Important limitations

- **Emergency calling:** must remain under Android, modem, and carrier control. HSOS must never interfere with emergency calling.
- **Call recording:** cannot be promised universally. Device, Android version, region, carrier, and privileged implementation restrictions apply.
- **RCS:** cannot be promised as a universal third-party feature. It depends on carrier services and supported implementations.
- **MMS and voicemail:** behavior depends on carrier configuration and Android telephony integration.
- **SIM and mobile network settings:** ordinary apps cannot freely control all modem and radio configuration.
- **Other apps' data:** Android's application sandbox must be respected.
- **Permission enforcement:** ordinary applications cannot replace Android's permission controller or grant themselves privileges.
- **App management:** package visibility, installation, and removal are subject to Android's package-management rules.
- **Clipboard:** background clipboard access and history are restricted for privacy.
- **System UI:** replacing status bar, lock screen, quick settings, or other protected components requires ROM/system integration.

### Standard Android and ROM-only capability separation

Use explicit integration boundaries:

- **Public API path:** works on standard Android.
- **Role/permission path:** requires a user-selected default role or explicit permission.
- **ROM extension path:** optional, explicitly versioned interface for approved system integrations.

Do not silently fall back to insecure behavior if a ROM extension is unavailable.

---

## Architecture

### Rust-first, native Android integration

The recommended architecture is a shared Rust core with native Android application shells.

- **Rust:** business logic, domain models, database operations, search, parsing, document engines, cryptography, file processing, synchronization, and reusable algorithms.
- **Kotlin:** Android lifecycle, UI, platform services, Telecom, role requests, providers, notifications, widgets, intents, permissions, and Android-specific integration.
- **Jetpack Compose:** native Android UI with Material 3.
- **JNI / UniFFI:** explicit boundaries between Kotlin and Rust.

Rust is the primary language for reusable application logic. Kotlin is used where Android's framework and tooling provide the correct integration. Do not force all UI rendering or platform behavior into Rust.

### Shared Rust crates

Planned shared crates (create only when there is a real reusable consumer):

| Crate | Responsibility |
|---|---|
| `hsos-core` | Common types, errors, configuration, and application-independent primitives. |
| `hsos-database` | Shared database abstractions, migrations, and SQLite utilities. |
| `hsos-crypto` | Reviewed cryptographic building blocks and safe wrappers. |
| `hsos-search` | Local indexing and search utilities. |
| `hsos-network` | Reusable networking abstractions and protocol clients. |
| `hsos-sync` | Optional synchronization engine and conflict handling. |
| `hsos-office` | Shared office document model and processing interfaces. |
| `hsos-pdf` | PDF processing abstractions and evaluated engine integration. |
| `hsos-media` | Shared media metadata and processing utilities. |
| `hsos-contacts` | Platform-independent contact models and logic. |
| `hsos-messaging` | Platform-independent messaging models and logic. |
| `hsos-platform-bridge` | Carefully scoped FFI interfaces. |

Each application owns its data by default. Sharing should happen through Android providers, documented interfaces, or explicit user-authorized export/import—not by assuming that one app can read another app's private storage.

### Android shared modules

Potential shared modules:

- `platform`: common Android platform adapters.
- `permissions`: permission explanation and request helpers.
- `storage`: SAF and MediaStore adapters.
- `notifications`: notification-channel conventions.
- `design-system`: shared Material 3 tokens and components.
- `widgets`: shared widget utilities where appropriate.
- `build-logic`: Gradle conventions and build configuration.

Shared modules must not create unnecessary runtime dependencies between separately installable applications.

### Proposed high-level architecture

```text
Independent HSOS Android applications
        |
        +-- Native Kotlin / Jetpack Compose UI
        |
        +-- Android platform adapters
        |      +-- Roles and permissions
        |      +-- Telecom / SMS / Contacts / Calendar
        |      +-- Storage / MediaStore / SAF
        |      +-- Notifications / Widgets / Intents
        |
        +-- UniFFI / JNI boundary
               |
               +-- Shared Rust crates
                      +-- Domain logic
                      +-- Databases and search
                      +-- Office and PDF engines
                      +-- Cryptography
                      +-- Media and networking
```

---

## Repository layout

The intended repository is a monorepo. The structure below is the target architecture; directories should be introduced incrementally as real modules are implemented.

```text
hsos-suite/
├── apps/
│   ├── phone/
│   ├── messages/
│   ├── contacts/
│   ├── launcher/
│   ├── settings/
│   ├── keyboard/
│   ├── camera/
│   ├── writer/
│   ├── sheets/
│   ├── slides/
│   ├── pdf/
│   ├── files/
│   ├── gallery/
│   ├── music/
│   └── ...
├── android/
│   ├── common/
│   └── build-logic/
├── crates/
│   ├── hsos-core/
│   ├── hsos-database/
│   ├── hsos-crypto/
│   ├── hsos-search/
│   ├── hsos-network/
│   ├── hsos-sync/
│   ├── hsos-office/
│   ├── hsos-pdf/
│   └── hsos-platform-bridge/
├── design/
│   ├── tokens/
│   ├── typography/
│   ├── icons/
│   └── guidelines/
├── rom/
│   ├── product/
│   ├── overlays/
│   ├── permissions/
│   ├── privileged-apps/
│   └── system-integration/
├── docs/
├── scripts/
├── .github/
│   └── workflows/
├── Cargo.toml
├── settings.gradle.kts
├── build.gradle.kts
├── README.md
└── LICENSE
```

The `rom/` directory is reserved for future platform integration. HSOS Suite application development must remain possible without a ROM checkout or ROM build environment.

---

## Rust-first development approach

### Android targets and native builds

Use Rust's supported Android targets and the Android NDK toolchain. Build only the ABIs required by the supported device matrix, initially prioritizing ARM64.

Potential targets:

- `aarch64-linux-android`
- `armv7-linux-androideabi` (where 32-bit support is required)
- `x86_64-linux-android` (emulator/testing where useful)

The exact ABI matrix must be established from supported devices and release-size measurements.

### Interoperability

- Prefer UniFFI for stable, reusable Rust APIs exposed to Kotlin.
- Use JNI directly for specialized Android framework integration when necessary.
- Keep FFI interfaces small, typed, documented, and versioned.
- Avoid passing complex Android framework objects into the Rust core.
- Handle errors explicitly across the language boundary.
- Never allow Rust panics to cross FFI boundaries.

### Dependencies

- Prefer maintained, auditable, permissively licensed dependencies where feasible.
- Review transitive dependencies and licenses.
- Pin and update dependencies deliberately.
- Avoid adding large frameworks for small features.
- Evaluate security and maintenance status before adopting cryptography, document, media, or network libraries.

---

## Office and document ecosystem

HSOS Office is a major part of the project, not an afterthought.

### Product design

- **Writer:** independent word processor.
- **Sheets:** independent spreadsheet editor.
- **Slides:** independent presentation editor.
- **PDF:** independent PDF viewer/editor.
- **HSOS Office hub:** optional unified launcher for the four applications.

All four primary applications should be useful offline. No subscription, account, or proprietary cloud service should be required for ordinary local editing.

### Format goals

| Format | Planned use |
|---|---|
| DOCX | Word document import/export and editing |
| ODT | OpenDocument text |
| XLSX | Excel spreadsheet import/export and editing |
| ODS | OpenDocument spreadsheet |
| CSV | Tabular data import/export |
| PPTX | PowerPoint presentation import/export and editing |
| ODP | OpenDocument presentation |
| PDF | Viewing, creation, annotation, forms, and editing |
| TXT / Markdown | Plain text and lightweight documents |

Compatibility is a progressive engineering target. Complex layouts, macros, embedded objects, formulas, animations, fonts, and vendor-specific extensions require dedicated testing. Never claim complete Microsoft Office compatibility without a documented test suite and results.

### Rust document-engine strategy

Investigate existing Rust libraries and projects before implementing new format engines. Candidate projects may include Office Open XML readers/writers and PDF engines, but each must be evaluated for:

- Current maintenance and release activity.
- License compatibility.
- Android/NDK build support.
- Format coverage and round-trip behavior.
- Rendering quality.
- Memory use and performance.
- Security history and parser robustness.
- Ability to preserve unsupported document features.

A library that can parse or generate a file is not automatically a complete office editor.

### Document safety

- Treat imported documents as untrusted input.
- Avoid executing macros or embedded code.
- Validate archives and resource sizes.
- Defend against malformed files and decompression bombs.
- Preserve originals until a save operation succeeds.
- Make destructive conversions explicit.
- Provide safe temporary-file handling.
- Test round-trip fidelity with real-world files.

### PDF scope

PDF capabilities are separate engineering features and should be delivered incrementally:

1. Rendering and navigation.
2. Text selection and search.
3. Annotations and highlighting.
4. Form filling.
5. Page insertion, deletion, rotation, and reordering.
6. Merge and split.
7. PDF creation and export.
8. Digital signatures and signature verification.
9. Redaction that actually removes underlying content.
10. OCR and accessibility improvements.

A visual overlay is not secure redaction. A drawn signature is not automatically a cryptographic digital signature.

---

## Design system

HSOS applications should feel like one family while retaining interfaces appropriate to their purpose.

### Visual principles

- Native Android design.
- Material 3 components.
- Dynamic wallpaper-derived colors where supported.
- Light, dark, and system theme options.
- Consistent typography and iconography.
- Minimal visual clutter.
- Accessible contrast and touch targets.
- Smooth, restrained animations.
- Responsive layouts for phones, tablets, and foldables where practical.
- Clear loading, error, empty, and permission states.

Use Jetpack Compose for native Android interfaces. Share design tokens and components without forcing unrelated applications into identical layouts.

---

## Privacy and security

Privacy is a product requirement, not a marketing label.

- No advertisements.
- No tracking or analytics by default.
- No mandatory accounts.
- No mandatory cloud services.
- No unnecessary network requests.
- Local-first storage.
- Minimal permissions.
- Clear explanations before sensitive access.
- Secure handling of personal information.
- No secrets in logs, crash reports, or analytics.
- No root requirement for ordinary application functionality.
- No misuse of Accessibility Services or notification access.
- No hidden data collection.

### Security foundations

- Use Android Keystore for keys that should be hardware-backed where supported.
- Use reviewed cryptographic libraries and established formats.
- Prefer authenticated encryption.
- Use memory-clearing techniques where appropriate, while recognizing their platform limitations.
- Protect backup/export flows.
- Apply database encryption only with a clearly defined threat model and key-management design.
- Keep security-sensitive code small and reviewable.
- Publish vulnerability-reporting guidance before security-critical applications reach stable release.

Security claims must be specific and testable. An application must not be called secure merely because it is written in Rust.

---

## Performance and quality

The suite targets low resource consumption, including older supported Android devices.

| Area | Engineering approach |
|---|---|
| APK size | Minimize dependencies; package only required native ABIs. |
| Cold start | Lazy initialization; avoid heavy work on the main thread. |
| RAM | Lifecycle-aware resources and measured memory use. |
| CPU | Efficient algorithms; avoid unnecessary background computation. |
| Battery | No needless polling, wake locks, or persistent services. |
| Storage | Efficient SQLite schemas, migrations, and file handling. |
| Network | Offline-first; no unnecessary requests. |
| UI | Native components and smooth interaction on supported devices. |
| Reliability | Unit, integration, and real-device testing. |

Benchmarks must be measured on named devices and Android versions using documented procedures. Never invent performance results or claim that Rust automatically makes an application faster.

---

## Build and development

### Prerequisites

A development environment will generally need:

- Git.
- Rust toolchain and Cargo.
- Android Studio or Android SDK command-line tools.
- Android SDK Platform Tools.
- Android NDK.
- A compatible JDK for the selected Gradle version.
- Gradle wrapper (committed to the repository).
- UniFFI tooling where used.

Exact versions will be pinned and documented when the initial build system is implemented.

### Intended build workflow

The project will use Gradle for Android application builds and Cargo for Rust crates.

Typical Rust checks:

```bash
cargo fmt --all -- --check
cargo clippy --workspace --all-targets -- -D warnings
cargo test --workspace
```

Typical Android checks (once the Gradle project and tasks exist):

```bash
./gradlew test
./gradlew lint
```

Application-specific assemble tasks and release commands will be documented after the actual module names and build variants are established. Do not assume that placeholder commands or modules already exist.

### Development rules

- Work directly on `main`.
- Do not create pull requests.
- Do not create alternate branches.
- Make changes in short implementation and test cycles.
- Prefer complete files and reproducible scripts over instructions requiring fragile manual edits.
- Use GitHub Actions when local build tools are unavailable.
- Do not report a build as successful until the actual workflow result has been checked.
- Do not report an APK as released until the GitHub Release and its assets have been verified.

---

## Testing and device validation

Every application should have an appropriate test plan.

### Test layers

1. Rust unit tests for business logic and data processing.
2. Kotlin unit tests for Android adapters and application logic.
3. Android instrumentation tests for framework integration.
4. Format compatibility tests for document and media applications.
5. Permission and default-role tests.
6. Accessibility checks.
7. Lifecycle and background-execution tests.
8. Real-device tests across supported Android versions and manufacturers.
9. Security tests for parsers, storage, cryptography, and import/export.
10. Regression tests for every fixed defect.

### Essential phone-app tests

Phone, Messages, and Contacts require real-device validation of supported SIM configurations, incoming/outgoing calls, SMS/MMS behavior, role changes, notifications, contact-provider behavior, and OEM-specific restrictions.

Emulators are useful but do not replace testing with real telephony hardware and carrier services.

### Office compatibility tests

Maintain a test corpus of representative DOCX, XLSX, PPTX, ODT, ODS, ODP, and PDF documents. Test opening, editing, saving, reopening, and round-trip preservation. Include malformed and adversarial files in parser tests.

---

## Roadmap

Development should proceed in short, verifiable milestones. Do not build every application simultaneously.

### Phase 0 — Repository and technical foundation

- [ ] Establish the repository documentation and contribution conventions.
- [ ] Create the Cargo workspace.
- [ ] Create the Gradle Android project.
- [ ] Configure Android Rust targets and NDK builds.
- [ ] Establish Kotlin–Rust interoperability.
- [ ] Create shared Material 3 design tokens and components.
- [ ] Create an independent-app template.
- [ ] Establish package-ID and signing-key policies.
- [ ] Configure GitHub Actions for checks and signed release builds.
- [ ] Document supported Android versions and ABI targets.

### Phase 1 — Essential phone applications

- [ ] HSOS Contacts: functional contact browsing, creation, editing, and provider integration.
- [ ] HSOS Phone: actual Telecom integration and default-dialer role flow.
- [ ] HSOS Messages: SMS application requirements and default-SMS role flow.
- [ ] HSOS Launcher: functional Home application and app drawer.
- [ ] Test all four independently on real devices.

These essential applications are early priorities, not deferred end-of-project features.

### Phase 2 — Everyday core

- [ ] Files and sharing.
- [ ] Gallery and Music.
- [ ] Calendar and Clock.
- [ ] Calculator, Notes, and Tasks.
- [ ] Recorder and PDF viewing.
- [ ] Camera and Keyboard.

### Phase 3 — Office foundations

- [ ] Evaluate Rust document-processing libraries.
- [ ] Establish shared document models and file-safety rules.
- [ ] Implement Writer foundations.
- [ ] Implement Sheets foundations.
- [ ] Implement Slides foundations.
- [ ] Implement PDF foundations.
- [ ] Build format compatibility and round-trip tests.

### Phase 4 — Privacy and security

- [ ] Vault and password manager.
- [ ] Authenticator.
- [ ] Secure Notes.
- [ ] File encryption.
- [ ] Backup and restore.
- [ ] Privacy utilities.
- [ ] Security review.

### Phase 5 — Internet, media, and extended productivity

- [ ] Browser, Mail, and RSS.
- [ ] Translation and offline language support.
- [ ] Video, Podcasts, and media tools.
- [ ] Scan, OCR, Draw, Paint, and Diagram.
- [ ] Network and connectivity utilities.

### Phase 6 — Specialized applications

- [ ] Maps and Weather.
- [ ] Finance, Habits, Fitness, and Journal.
- [ ] Smart-home integration.
- [ ] Sync and Cloud clients.
- [ ] Remote desktop.
- [ ] Other optional applications based on demonstrated value.

### Phase 7 — HSOS ROM integration preparation

- [ ] Define a versioned ROM integration interface.
- [ ] Define default application configuration.
- [ ] Prepare privileged permission allowlists where justified.
- [ ] Define system-app signing and update strategy.
- [ ] Evaluate Settings, System UI, package installer, updater, and setup integration.
- [ ] Keep ordinary APK functionality independent of ROM extensions.
- [ ] Validate platform security and SELinux requirements with the future ROM project.

---

## Releases and distribution

Planned distribution channels:

### GitHub Releases

Primary project release channel. Publish individually installable, signed APKs for each application.

Every release should include:

- Version and release notes.
- Supported Android versions and ABIs.
- APK assets.
- SHA-256 checksums.
- Build/test status.
- Known limitations.

### F-Droid

Investigate F-Droid metadata, licensing, build reproducibility, dependency availability, and repository inclusion requirements. Do not claim F-Droid compatibility until the application and build process satisfy the applicable requirements.

### Obtainium

Support direct updates from GitHub Releases with stable release naming and predictable APK assets.

### Signing and supply chain

- Each application has a stable application ID and signing identity.
- Never commit private signing keys.
- Store CI signing credentials in protected GitHub Actions Secrets.
- Maintain secure offline backups of signing keys.
- Verify signatures and checksums.
- Prefer reproducible builds and document any remaining non-reproducible inputs.
- Never publish debug APKs as production releases.

GitHub Actions should build and test on pushes to `main`, and publish release assets only through a verified release workflow. A green build is not sufficient proof that an APK was uploaded correctly: verify the actual GitHub Release and assets.

---

## Contribution and project workflow

Contributions should improve real functionality, reliability, security, accessibility, compatibility, or maintainability.

Before adding a dependency or creating a new application, consider:

1. Is the feature genuinely useful?
2. Can an existing HSOS application provide it without becoming bloated?
3. Is the Android API available to ordinary applications?
4. Does the feature require a default role, explicit permission, or ROM integration?
5. Can the functionality work offline?
6. Is the dependency maintained and appropriately licensed?
7. Can the behavior be tested on a real device?

Keep changes focused. Prefer short implementation/test cycles and document platform limitations clearly.
- Update this README in the same change whenever app functionality, architecture, build behavior, or verified completion status changes. Describe only what is present in source and tests; keep planned features clearly separate.

---

## Documentation

Documentation will grow alongside implementation.

Planned documents:

- `docs/ARCHITECTURE.md` — system architecture and module boundaries.
- `docs/APPLICATIONS.md` — application catalogue, package IDs, status, and ownership.
- `docs/ANDROID_COMPATIBILITY.md` — Android API levels, roles, permissions, and OEM limitations.
- `docs/PRIVACY.md` — data handling and network behavior.
- `docs/SECURITY.md` — threat models, secure development, and vulnerability reporting.
- `docs/BUILDING.md` — reproducible local and CI build instructions.
- `docs/RELEASING.md` — signing, versioning, and GitHub Releases.
- `docs/DESIGN_SYSTEM.md` — Material 3 tokens, components, and accessibility.
- `docs/OFFICE_COMPATIBILITY.md` — document formats and compatibility test results.
- `docs/ROM_INTEGRATION.md` — future ROM extension interfaces and privileged integration.

---

## License

The project intends to be free and open-source. The final repository license and per-component licensing policy must be selected and published before code is distributed.

Every dependency, font, icon, document engine, model, and bundled asset must have its license reviewed. Do not assume that an open-source project or file format makes every associated asset or dependency freely redistributable.

---

## Project status

**Current stage:** early implementation. The repository and 84-target signed-release pipeline exist; a limited set of apps has dedicated functionality, while most catalogue targets remain integration shells. Progress claims must be based on source, tests, and verified release assets.

The catalogue describes intended applications and capabilities. Implementation status, Android compatibility, performance, security, and release availability must be updated only when verified by code, tests, and published artifacts.

**HSOS Suite — independent applications today; a deeply integrated application ecosystem for a future HSOS Android ROM.**
