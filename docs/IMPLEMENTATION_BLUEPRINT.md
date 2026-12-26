# HSOS Suite — implementation blueprint

**Status:** Approved technical direction for the planning stage  
**Repository:** \`kyradai/hsos-suite\`  
**Default branch:** \`main\`  
**Last researched:** 2026-12-26

This document turns the HSOS Suite product plan into an implementable architecture. It is a design baseline, not a claim that the features or apps already exist. Re-check volatile Android APIs, SDK availability, device compatibility, and dependency versions immediately before implementation.

## 1. Product and packaging decisions

HSOS Suite is a family of independently installable Android applications. Each implemented application gets its own directory under \`apps/<app-id>/\`, its own Android application module, stable package ID, manifest, permissions, tests, version, changelog, and signed APK release.

Shared code is compiled into each app at build time. An installed app must not require another optional HSOS APK to be present just to launch or perform its core function. Cross-app integrations use documented Android intents, content URIs, and versioned public contracts; they must degrade gracefully when another HSOS app is absent.

Do not create dozens of empty placeholder app directories. Add an app directory when its module has a defined scope, build configuration, tests, and an implementation milestone.

### Office and productivity installation tiers

The initial device/ROM baseline should contain only the useful essentials:

- **Office Essentials:** HSOS Writer, HSOS Sheets, HSOS Slides, and HSOS PDF (initially a viewer with a deliberately small, reliable feature set).
- **Productivity Essentials:** HSOS Notes, HSOS Calendar, and HSOS Tasks.
- **HSOS Store:** preinstalled as the catalogue and user-controlled installer/updater for optional HSOS applications.

The four primary office apps remain separate APKs. “Essentials” means the basic offline use cases work; it does not mean every advanced feature is preinstalled or complete.

Specialist and extended tools are opt-in through HSOS Store, including Draw, Paint, Forms, Diagram, Journal, Scan/OCR, Reader, Templates, Fonts, Print, and other future tools. Store listings must show app purpose, size, version, Android compatibility, permissions, changelog, and whether an app is optional. No hidden downloads or automatic installation of optional apps.

Do not bundle a huge suite into one APK merely to simplify installation. Do not make an office hub a runtime dependency of Writer, Sheets, Slides, or PDF.

## 2. HSOS Share interoperability

HSOS Share is one app and one user experience with multiple explicit transfer providers. It must not pretend that all transports are interchangeable or available on every device.

### 2.1 Native Quick Share / AirDrop route — first implementation

For sending content to external apps/devices, use Android's public Sharesheet contract:

- Use \`Intent.ACTION_SEND\` for one item and \`Intent.ACTION_SEND_MULTIPLE\` for multiple items.
- Use \`Intent.createChooser()\` to show the system chooser.
- Share content through app-controlled \`content://\` URIs, normally using \`FileProvider\`, correct MIME types, \`ClipData\`, and temporary read grants.
- Keep the system chooser as the authority for which installed sharing targets are actually available.
- Do not hard-code Google Play services component names, undocumented Quick Share actions, OEM package names, or private APIs.
- Do not claim that a Quick Share target is available until the OS actually exposes it.

On supported Android models, the system's Quick Share implementation can interoperate with Apple's AirDrop. Apple users may need to set AirDrop visibility to “Everyone for 10 Minutes” and accept the incoming transfer. Compatibility depends on the particular Android device and its system Quick Share implementation; it is not an HSOS app-level guarantee. Keep the compatibility list external/configurable and re-check Google's current support page rather than hard-coding a permanent model list.

This route is the reliable initial bridge to Quick Share and, on supported systems, AirDrop. HSOS does not implement Apple's proprietary AirDrop protocol.

### 2.2 Future official Quick Share SDK adapter

Google announced a Quick Share SDK for direct third-party Android/iOS app integration at Android Dev Summit 2026. Reporting from the event described an expected first-half-2027 availability. At the time of this research, do not treat that timeline as a released production SDK.

Create a provider boundary so a future implementation can be added without rewriting the UI:

- \`SystemSharesheetProvider\` — public Android Sharesheet integration, available now.
- \`QuickShareSdkProvider\` — optional future adapter, added only after Google publishes stable production documentation/artifacts and licensing/dependency requirements are reviewed.
- \`HsosNearbyProvider\` — HSOS-owned transfer protocol.
- \`QrBrowserProvider\` — carefully reviewed cross-platform browser fallback.

Before using a future SDK, verify the release channel, supported Android/iOS versions, supported devices, licensing, Google Play services dependency, data/security model, offline behavior, and whether its API supports both send and receive. The HSOS app must continue to work when Google Play services or the future SDK is absent.

The Cross-device SDK currently documented by Android is a separate preview path; its preview documentation says it requires Quick Share and Google Play services beta. Do not make a preview SDK a production dependency.

### 2.3 HSOS-to-HSOS nearby transfer

This is HSOS's own cross-device protocol. It should work between devices with HSOS Share installed, without an HSOS account or mandatory external server.

Initial engineering direction:

1. Foreground-only discovery with a clearly visible “Make device discoverable” / “Find devices” action.
2. Prefer supported Android network-service discovery (NSD/DNS-SD/mDNS) for devices on the same local network. Evaluate Bluetooth LE as an optional discovery/rendezvous mechanism, not the bulk data channel.
3. Evaluate Wi-Fi Direct as an optional direct-link transport when supported. Do not assume every OEM implements it identically.
4. Use a reviewed, authenticated, encrypted transport. Target TLS 1.3 or another reviewed standard protocol with a clearly documented peer-authentication handshake; do not invent cryptography.
5. Require explicit recipient acceptance before receiving files. Show sender, file names/types/sizes, total size, and destination.
6. Stream large files with bounded memory; support pause/cancel/retry where the transport allows it.
7. Verify each completed file using a cryptographic digest. Write to a temporary destination and atomically finalize only after verification.
8. Keep transfers foreground-visible and battery-conscious. Do not add a persistent discovery service or background scanning by default.
9. Never auto-open received files. Save through MediaStore/Storage Access Framework into a user-visible location and show the result.
10. Add rate limits, file-size limits, safe filenames, path traversal protection, duplicate handling, and cleanup of expired partial transfers.

Android 17 (API 37) introduces enforced local-network access permission for apps targeting API 37+. Local TCP/UDP and local-network discovery can require \`ACCESS_LOCAL_NETWORK\`. Android's NSD API documents a system service picker path (\`DiscoveryRequest.FLAG_SHOW_PICKER\`) that can grant access to a user-selected service without the broad permission. Prefer scoped selection where it fits; otherwise explain why the broad local-network permission is needed and request it only when the user starts a local transfer. Implement version/SDK-extension checks against current official Android documentation.

### 2.4 QR / browser fallback — security gate

A QR code can make a transfer usable from an iPhone or other device that cannot install HSOS Share. However, a QR code alone does not make a transfer secure.

Do not ship an unauthenticated local HTTP upload server or claim end-to-end encryption without a reviewed design. Before production, select and threat-model a cross-platform receiver design that covers server authenticity, session-key establishment, one-time authorization, replay prevention, expiry, consent, file integrity, local-network permission behavior, Safari/iOS limitations, and protection against active local-network attackers. Prefer audited protocol implementations over custom cryptography.

The first version may expose the system Quick Share route and HSOS-to-HSOS route while the browser fallback is still under security review. Do not use Google's hosted Quick Share QR flow as though it were HSOS infrastructure, and do not silently upload files to a cloud relay.

### 2.5 Sharing UX and test matrix

The HSOS Share UI should show route availability as detected, explain unavailable routes, and provide a clear fallback. Do not label the native system chooser as an AirDrop implementation. Do not infer success from the chooser closing; report completion only from a reliable provider callback or confirmed receiver acknowledgement.

Test at minimum:
- One file and multiple files; large files; zero-byte files; long names; Unicode names; unknown MIME types.
- Android-to-Android through system Quick Share.
- Android-to-Apple through Quick Share on currently supported hardware.
- Apple-to-Android receive path where official system support exposes it.
- Android-to-Android through HSOS Share.
- Cancellation, rejection, disconnect, duplicate file, low storage, permission denial, app backgrounding, and process death.
- Android 17/API 37 local-network permission granted/denied and the NSD picker path.
- iOS browser path only after a security review and real iPhone Safari validation.

## 3. App Store and install/update architecture

HSOS Store is an ordinary Android app. It is a catalogue and user-directed installer, not a way to bypass Android's package security.

### 3.1 Catalogue

Each app has a machine-readable manifest in its folder (for example \`app.json\`) containing at least:

- Stable app ID and Android package name.
- Display name, summary, category, icon/screenshot references.
- Current version name/code and release channel.
- Minimum supported Android API and supported ABIs.
- APK asset name and trusted download URL.
- SHA-256 digest and signing-certificate fingerprint.
- Declared high-level permissions/capabilities.
- Installation tier: \`core\`, \`office_essentials\`, \`productivity_essentials\`, or \`optional\`.
- Implementation/release status and changelog URL.

Generate a consolidated catalogue from the per-app manifests. Never maintain conflicting hand-written version numbers in several places.

### 3.2 Installing packages

Use Android's official package installation flow, preferably \`PackageInstaller\` sessions for controlled download/staging/status handling. Declare \`REQUEST_INSTALL_PACKAGES\` only for the legitimate store use case and only after checking current Play distribution policy if Play Store distribution is ever pursued. Android requires the user to trust HSOS Store as an installation source in Settings and may require confirmation for each install/update.

Requirements:
- Show the package name, version, source, requested permissions, file size, and signer before install.
- Verify HTTPS, expected package ID, version, SHA-256, and expected signing-certificate fingerprint before invoking the installer.
- Let Android verify the APK signature; never weaken or bypass signature validation.
- Handle pending-user-action, cancellation, insufficient storage, downgrade, signature mismatch, parse failure, and install failure explicitly.
- Never silently install or update ordinary apps. Silent installation is reserved for permitted device-owner/privileged ROM integration and is not the standard Android behavior.
- Do not ask the user to disable Play Protect or other Android protections.
- Support user-controlled updates and an option to disable update checks.
- Never embed a personal GitHub token, PAT, signing password, or private key in the APK.

### 3.3 Release hosting and repository visibility

The current repository is private. A normal app installed on a user's phone cannot anonymously download private GitHub Releases. Do not embed a personal access token in the Store app and do not assume the user's GitHub login is available.

Before public self-updating distribution, choose one:
1. Make the release/catalogue repository publicly readable; or
2. Keep the source repository private and publish signed APK assets plus a read-only catalogue to a separate public distribution repository/static host; or
3. Implement an explicitly authenticated user-controlled distribution service.

This is a distribution decision, not a reason to weaken security. The Store should consume a configurable catalogue endpoint so the hosting choice does not require redesigning the installer.

## 4. Repository architecture

Keep each application directory at the repository root under \`apps/\`. Root Gradle settings include these directories as independent application modules.

Target layout:

\`\`\`
hsos-suite/
├── apps/
│   ├── phone/
│   ├── messages/
│   ├── contacts/
│   ├── launcher/
│   ├── settings/
│   ├── keyboard/
│   ├── camera/
│   ├── store/
│   ├── share/
│   ├── writer/
│   ├── sheets/
│   ├── slides/
│   ├── pdf/
│   ├── notes/
│   ├── calendar/
│   └── tasks/
├── android/
│   ├── core/
│   ├── design-system/
│   ├── sharing/
│   ├── installer/
│   ├── testing/
│   └── build-logic/
├── crates/
│   ├── hsos-core/
│   ├── hsos-share-protocol/
│   ├── hsos-crypto/
│   ├── hsos-document-model/
│   └── ...
├── catalog/
│   └── app-catalog.json
├── design/
├── docs/
├── scripts/
├── .github/workflows/
├── Cargo.toml
├── Cargo.lock
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml
├── gradle/wrapper/
└── README.md
\`\`\`

This is a target layout, not a requirement to create empty placeholders for every planned app. The future ROM project remains separate; no ordinary Android app may require the ROM checkout.

### 4.1 Android app structure

Each \`apps/<id>/\` contains:
- \`app.json\` (catalogue/build metadata).
- \`README.md\` (scope, permissions, capabilities, limitations).
- \`build.gradle.kts\`.
- \`src/main/AndroidManifest.xml\`.
- \`src/main/kotlin/...\` with UI, state holders, platform adapters, repositories, and domain code.
- \`src/test/...\` unit tests.
- \`src/androidTest/...\` instrumentation/UI tests where appropriate.
- \`src/testFixtures/...\` only when genuinely useful.

Use separate package IDs under \`com.hsos.*\`. Finalize each ID before its first production release; never change a published ID casually.

### 4.2 Shared Android modules

- \`android:core\`: small common primitives, result/error types, logging policy, settings/data-store helpers.
- \`android:design-system\`: Material 3 themes, dynamic color handling, typography, icons, reusable accessible components.
- \`android:sharing\`: Android intents, Sharesheet, content URI helpers, provider interfaces.
- \`android:installer\`: catalogue parsing, integrity checks, download management, PackageInstaller wrapper.
- \`android:testing\`: test fixtures and helper code.
- \`android:build-logic\`: convention plugins and shared Gradle build configuration.

These are compile-time Android library dependencies. Avoid a central runtime service that every app must contact.

### 4.3 Rust and Kotlin responsibility split

Use Kotlin for Android lifecycle, UI, permissions, roles, Telecom, SMS, Contacts Provider, MediaStore, SAF, notification, Bluetooth/Wi-Fi, PackageInstaller, WorkManager, and platform-specific interactions.

Use Rust when it creates a real benefit: portable domain logic, secure file-processing core, document parsing/model operations, archive processing, cryptographic operations using audited crates, search/indexing, and protocol/state machines shared across platforms.

Do not force every UI callback or small Android feature through Rust. Avoid FFI where it adds complexity without reuse or security value.

Use UniFFI for stable typed Rust APIs exposed to Kotlin when appropriate. Keep FFI interfaces small; map errors explicitly; never allow panics across the boundary; avoid exposing Android framework objects to Rust.

Build Rust Android libraries with the Android NDK and supported Rust targets. Prioritize \`aarch64-linux-android\` / \`arm64-v8a\`; add \`x86_64\` for emulator validation and \`armeabi-v7a\` only if a documented compatibility need justifies it. Evaluate \`cargo-ndk\` as a build helper and pin its version. Keep \`Cargo.lock\`.

### 4.4 Android architecture and UI

Use Kotlin, Jetpack Compose, Material 3, Material 3 adaptive components where they add value, lifecycle-aware state collection, ViewModels/state holders, repositories, coroutines/Flow, and unidirectional data flow.

Keep UI, data, and optional domain layers separate. Use platform APIs behind small interfaces so core logic can be unit tested. Keep screens adaptive to phones, tablets, foldables, font scaling, and accessibility settings.

Use a small shared design system, but do not force unrelated apps into an identical navigation structure.

### 4.5 Dependency and version management

- Pin mutually compatible stable JDK, Gradle wrapper, Android Gradle Plugin, Kotlin, Compose, Android SDK/NDK, Rust toolchain, UniFFI, and cargo-ndk versions.
- Do not use alpha, beta, preview, or unpinned dynamic versions in production.
- Centralize Android dependency versions in the version catalog and enable Gradle dependency verification/locking where feasible.
- Keep Cargo.lock and review Rust advisories.
- Review licensing, maintenance, transitive dependencies, Android ABI support, security history, and size before adding a dependency.
- Use only current stable SDK/target API values available at implementation time. Choose a baseline minSdk (initial proposal: API 26) and document any app that needs a higher minimum. Gate newer features by API/extension checks.
- Never update every toolchain blindly in the same commit. Upgrade one compatibility layer at a time and verify all workflows.

## 5. CI, signing, and GitHub Releases

GitHub Actions is the authoritative build/test system. All changes go directly to \`main\`; no pull requests or alternate branches are part of this workflow.

### 5.1 Main-branch CI

On each push to \`main\`:
- Check formatting and lint.
- Run Rust tests and clippy with warnings treated as errors.
- Run Kotlin/JVM unit tests and Android lint.
- Build every implemented Android app in a non-published verification mode.
- Run app-specific compatibility tests that do not require hardware.
- Validate app manifests/catalogue metadata and stable package IDs.
- Produce readable summaries identifying exactly which apps passed or failed.

Do not upload APKs to Actions artifacts. Temporary build outputs stay on the runner and are discarded.

### 5.2 Production release workflow

Only a deliberate version tag or explicitly approved release dispatch may publish installable APKs. A successful main build is not an automatic production release.

- Build signed release APKs, never publish debug APKs.
- Sign using the user's own keystore. Provide a copy-paste key-generation command and secure backup instructions when the release-signing milestone begins.
- Store keystore bytes and passwords in protected GitHub Actions Secrets; never commit them or ask for them in chat.
- Use least-privilege workflow permissions (\`contents: write\` only for release publication), protected environments where available, and pin third-party Actions to full commit SHAs.
- Generate SHA-256 checksums, signer-certificate fingerprints, version metadata, and release notes.
- Upload the APK files directly to GitHub Releases using the GitHub CLI/API.
- Do not use Actions artifacts as the APK delivery/distribution channel, even temporarily as an intermediate transfer mechanism.
- Publish only after all required test/build/signature checks pass.
- Verify the created release and every APK asset by querying GitHub after publication. A successful workflow alone is not proof that the assets exist.
- Fail closed if secrets, signatures, checksums, package identity, or release assets do not match.

Use app-specific release tags so each app can ship independently: `hsos-<app-id>-v<semver>` (for example, `hsos-writer-v1.0.0`). Keep each app's `versionName` and monotonically increasing `versionCode` in its app manifest/build metadata. A tag builds only that app, creates its own GitHub Release page, and attaches that app's signed APK asset(s), checksum file, signing fingerprint, and release notes. The Store catalogue must refer to exact assets and versions; it must never guess a `latest.apk` URL.

### 5.3 Signing policy

Android will not accept an update that changes an app's signing identity unless a valid signing-key rotation lineage is used. Treat each app's application ID and signing identity as permanent release infrastructure.

A single shared suite signing certificate is operationally simple but increases the impact of a compromised key. Decide whether to use one certificate across the suite or distinct keys per app before the first external release. In either case:
- Generate keys locally under the user's control.
- Keep offline encrypted backups in at least two safe locations.
- Do not share private keys/passwords in ChatGPT, GitHub commits, logs, or issues.
- Put CI copies only in protected secrets.
- Publish and record the expected public certificate fingerprint.
- Never use debug signing for a production release.

## 6. Quality plan — no unverified release claims

The user may not have a physical device available for immediate testing. CI must therefore be strong, but automated tests cannot prove every OEM, radio, carrier, Bluetooth, camera, or AirDrop interaction.

### Required automated gates

**Rust**
- \`cargo fmt --all -- --check\`
- \`cargo clippy --workspace --all-targets -- -D warnings\`
- \`cargo test --workspace\`
- Parser/protocol tests and fuzzing/property tests for attackable input paths where appropriate.

**Android**
- Gradle unit tests, lint, dependency checks, manifest checks, and release compilation.
- Compose/UI and instrumentation tests on an emulator for ordinary flows where practical.
- Test permission denial, lifecycle recreation, rotation/configuration change, process recreation, offline state, storage errors, and large inputs.
- Validate every built APK with Android build tools: package ID, version, minSdk, ABI, signature, certificate fingerprint, and checksum.

**Application-specific**
- Phone/SMS/Contacts: test default roles, provider interactions, telephony permissions, notifications, and carrier/device differences.
- Share: test system chooser contracts, URI grants, transfer acceptance/rejection, integrity, local-network permissions, and real supported devices for AirDrop interoperability.
- Store: test corrupt manifests, invalid hashes, wrong signer, wrong package, downgrade, unavailable host, cancellation, pending user action, and insufficient space.
- Office: maintain a document corpus; test open-edit-save-reopen and round-trip behavior, plus malformed/adversarial files.

### Release eligibility levels

Use explicit statuses:
- \`prototype\`: internal experimentation only.
- \`automated-tested\`: required CI gates passed; not hardware-certified.
- \`device-validated\`: tested on named devices and OS versions for declared capabilities.
- \`stable\`: release criteria, regression tests, security review where relevant, and documented known limitations satisfied.

Never label an app stable or fully compatible solely because it compiles. For hardware-dependent features that cannot be tested, keep the relevant functionality clearly marked experimental or withheld from stable release. Do not invent test results. A build that cannot be verified must not be reported as successful.

## 7. First implementation sequence

1. Audit repository, README, branch, actions, toolchain availability, and current stable upstream versions. Preserve the existing README and work directly on \`main\`.
2. Commit the concrete architecture, security, distribution, and build decisions before writing application features.
3. Establish a reproducible root Cargo workspace and a reproducible Gradle project with wrapper, version catalog, Android libraries, and one real, buildable reference app. Do not create fake empty APK projects for the entire catalogue.
4. Configure Actions for tests and release compilation without storing APKs in Actions artifacts.
5. Add the user-owned signing workflow only when the user is ready to generate and store their keystore.
6. Implement HSOS Store foundations early enough to validate catalogue and user-confirmed installation/update flows.
7. Implement HSOS Share with the system Sharesheet route and the HSOS-to-HSOS protocol. Keep AirDrop-specific claims tied to system support; keep QR browser receive behind a security gate; add the official SDK adapter only after a stable SDK is available.
8. Build app families in short, independently testable milestones. Prioritize correctness over speed and catalogue size.
9. After every change, inspect Actions run results and, for releases, verify Release assets directly.
