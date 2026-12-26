# HSOS Suite

HSOS Suite is a family of lightweight, privacy-respecting, free/open-source Android applications. It is separate from HomeServer OS and the future HSOS custom Android ROM.

## Current repository status

The repository is moving from planning into implementation. The first foundation milestone includes:

- A Gradle multi-project Android build.
- Shared Android core and Material 3 design-system modules.
- A Rust workspace for portable shared logic.
- **HSOS Store**, an independent Android application with a searchable, filterable catalogue preview.
- A machine-readable application catalogue.
- GitHub Actions checks for Rust and Android builds.

The Store's installer is not enabled yet: no signed app releases or trusted public catalogue endpoint exist. The production installer must verify package identity, version, SHA-256, and signing-certificate fingerprint before invoking Android's user-confirmed PackageInstaller flow.

## Product principles

- Free and open-source, no ads, no tracking, no mandatory account or cloud.
- Offline-first wherever practical.
- Small, independent applications; shared code is compiled into each app.
- Kotlin and Jetpack Compose for Android UI and platform integration.
- Rust for portable domain logic when it provides a clear benefit.
- Material 3, Android dynamic colours, light/dark theme and accessibility.
- Conservative permissions and explicit user consent.

## App catalogue and installation tiers

The initial essentials are Phone, Messages, Contacts, Launcher, Settings, Keyboard, Camera, Clock, Calculator, Files, Share, Writer, Sheets, Slides, PDF, Notes, Calendar and Tasks.

Specialist productivity applications (Draw, Paint, Forms, Diagram, Journal, Scan/OCR, Reader, Templates, Fonts, Print and others) are optional and will be discoverable through HSOS Store.

Each implemented app will have its own directory under apps/<app-id>/, a separate Android application module, package ID, manifest, tests, version metadata and independently installable APK.

## Build and verification

See docs/BUILDING.md, docs/IMPLEMENTATION_BLUEPRINT.md, docs/RESEARCH_AND_DECISIONS.md, and docs/BUILD_AGENT_PROMPT.md.

GitHub Actions runs tests and release compilation on pushes to main. CI APK outputs remain ephemeral on the runner and are never uploaded as Actions artifacts. Signed production APKs will be published directly to individual GitHub Releases once signing is configured.

## Release security

The user owns the signing keystore. Private keys and passwords must never be committed or shared in chat. The Store will not embed a personal GitHub token. Public Store distribution requires a public read-only catalogue/release endpoint or a separately approved authenticated service.

## Licensing

Project licensing will be finalized before the first public source release. Every dependency must have its licence reviewed.
