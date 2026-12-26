# HSOS Suite — research notes and technical decisions

**Research date:** 2026-12-26  
**Repository:** \`kyradai/hsos-suite\` (private; default branch \`main\`)  
**Purpose:** Record the authoritative platform behavior and external facts behind the implementation blueprint. Re-check every API and release status before implementation because Android SDKs and device support change.

## Confirmed findings

### Quick Share and AirDrop

1. Google's current Quick Share help says Android-to-Apple transfers are supported on selected Android devices. The Apple recipient must enable AirDrop visibility for “Everyone for 10 Minutes” and accept the transfer. Devices without direct support can use Google's QR workflow, which uploads encrypted content to Google servers and makes it available for 24 hours. That Google fallback is not the HSOS privacy-preserving local transfer and must not be represented as one.
2. Google's security announcement (2025-11-20) described Quick Share interoperability with AirDrop as two-way file sharing, initially starting with the Pixel 10 family. Actual support has since expanded and remains device-specific.
3. Android's public app-sharing API is the Android Sharesheet using \`ACTION_SEND\`/\`ACTION_SEND_MULTIPLE\` and \`Intent.createChooser()\`. This is the supported first integration for HSOS Share. Do not depend on private component names or undocumented intents.
4. At Android Dev Summit 2026, Google announced a Quick Share SDK for direct integration in Android/iOS apps. Reporting from the event described a planned first-half-2027 availability. As of this research date, treat it as upcoming, not a stable dependency. Verify official release notes, Maven/package artifacts, licensing, platform requirements, and production documentation when implementation begins.
5. The separate Android Cross-device SDK documentation currently describes a developer preview that requires Quick Share and Google Play services beta. Do not make that preview a production dependency or assume it works on every AOSP Android build.

### Android local networking

Android's \`NsdManager\` implements DNS-SD/mDNS discovery and is specifically documented for nearby local-network services, including peer-to-peer applications. Android 17 (API 37) adds enforced local-network access protections for apps targeting API 37+. Current documentation describes an NSD system-picker path that can grant access to a selected service without granting the app broad local-network access. This is directly relevant to HSOS Share's permission model; re-check the precise API/SDK Extension requirements at implementation time.

### Android app architecture

Android's official architecture guidance recommends clear UI and data layers, repositories, unidirectional data flow, lifecycle-aware state, coroutines/Flow, and Jetpack Compose for new Android UI. Android's modularization guide describes multi-module projects as a way to keep code loosely coupled and independently understandable. HSOS adopts those principles while making every application a separate installable application module.

### Store installation and package identity

Android's \`PackageInstaller\` supports staged package installation sessions. Committing a session may require user intervention. Android's package-manager documentation states that apps requesting package installation need the \`REQUEST_INSTALL_PACKAGES\` permission and user approval to trust that source. This confirms that HSOS Store must use the Android installer confirmation flow on ordinary devices; it cannot silently install optional apps.

Android updates must retain the signing identity of the already-installed package unless a valid certificate-rotation lineage applies. Stable app IDs and signing identity must be treated as permanent release decisions.

### Rust integration

Rust supports Android cross-compilation targets including \`aarch64-linux-android\`, \`armv7-linux-androideabi\`, \`i686-linux-android\`, and \`x86_64-linux-android\`, using the Android NDK. \`cargo-ndk\` is a helper for producing libraries in the JNI layout expected by Android. UniFFI supports Kotlin bindings and is suitable for selected stable Rust APIs; it does not itself build/package the native libraries.

### GitHub distribution

GitHub Releases are the intended user-facing location for installable APK assets. The release workflow must attach APKs to Releases and verify those exact assets after publication. The repository is currently private; an ordinary Store APK cannot anonymously access private release assets. No personal token may be embedded in the Android app. Public distribution therefore requires a public release/catalogue endpoint or a separately designed authenticated service.

## Primary sources

### Google / Android — sharing and compatibility

- Android Quick Share with iPhone, current supported-device guidance and QR fallback: https://support.google.com/android/answer/9286773
- Android Quick Share / AirDrop product information: https://www.android.com/quick-share/with-iphone/
- Google's security explanation of Quick Share and AirDrop interoperability (2025-11-20): https://blog.google/security/android-quick-share-support-for-airdrop-security/
- Android Sharesheet send-content guide: https://developer.android.com/develop/ui/compose/sharing/send
- Android Cross-device SDK overview: https://developer.android.com/guide/topics/connectivity/cross-device-sdk/overview
- Android Cross-device SDK preview setup (includes preview / Google Play services beta requirements): https://developer.android.com/guide/topics/connectivity/cross-device-sdk/get-started

### Google / Android — networking, architecture, and installation

- Android NSD API: https://developer.android.com/reference/android/net/nsd/NsdManager
- Android NSD guide: https://developer.android.com/develop/connectivity/wifi/use-nsd
- Android local network permission (API 37): https://developer.android.com/privacy-and-security/local-network-permission
- Android architecture guide: https://developer.android.com/topic/architecture
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Android modularization guide: https://developer.android.com/topic/modularization
- Android PackageInstaller: https://developer.android.com/reference/android/content/pm/PackageInstaller
- PackageInstaller session commit/user action: https://developer.android.com/reference/android/content/pm/PackageInstaller.Session
- PackageInstaller unknown-source permission check: https://developer.android.com/reference/android/content/pm/PackageManager#canRequestPackageInstalls()
- Android app signing and updates: https://developer.android.com/studio/publish/app-signing

### Rust and bindings

- Rust Android platform support: https://doc.rust-lang.org/rustc/platform-support/android.html
- cargo-ndk: https://github.com/bbqsrc/cargo-ndk
- UniFFI overview: https://mozilla.github.io/uniffi-rs/latest/
- UniFFI Gradle/Kotlin integration: https://mozilla.github.io/uniffi-rs/next/kotlin/gradle.html

### GitHub Releases

- GitHub documentation: managing releases and release assets: https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository

## Decisions derived from research

- Use the public Android Sharesheet for initial Quick Share handoff; do not reverse engineer private Quick Share internals.
- Treat official Quick Share-to-AirDrop as a capability of supported system implementations, not a guarantee of every HSOS device.
- Keep a Quick Share SDK adapter interface ready, but do not use an unreleased or preview SDK in production.
- Keep HSOS's own local transfer protocol separate from Google's proprietary protocol.
- Treat QR/browser fallback as a security-sensitive feature requiring threat modelling and real iOS Safari testing.
- Request local-network permission only at the point of need; use the scoped NSD system picker where supported and appropriate.
- Ship only essential office/productivity apps by default; surface specialist tools in HSOS Store.
- Keep apps independently installable with compile-time shared modules rather than mandatory shared runtime services.
- Use Kotlin for Android platform integration and Compose UI; use Rust selectively for portable, CPU-intensive or security-critical domain logic.
- Use Actions for verification and signed release builds; attach installable APKs to GitHub Releases, not Actions artifacts.
- Decide public distribution hosting before the Store is expected to update apps on ordinary user devices.
