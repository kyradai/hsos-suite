# Building HSOS Suite

## Current toolchain baseline

- JDK 17.
- Gradle 9.5.0.
- Android Gradle Plugin 9.3.0.
- Android SDK platform 37 and Build Tools 36.0.0.
- Kotlin built-in support from AGP 9.3; Compose compiler plugin 2.2.10.
- Compose BOM 2026.12.00.
- Rust stable with the 2024 edition.

Versions are pinned in the build files and Rust toolchain file. Review official compatibility notes before upgrades.

## Build HSOS Store

Install JDK 17, Android SDK platform 37, Build Tools 36.0.0, and Gradle 9.5.0, then run:

    gradle :apps:store:testReleaseUnitTest
    gradle :apps:store:lintRelease
    gradle :apps:store:assembleRelease

CI provisions Gradle 9.5.0 and Android SDK packages. The initial foundation does not yet include a generated Gradle Wrapper; its scripts and JAR must be generated from the pinned Gradle distribution and checksum-verified together before committing.

## Rust checks

    cargo fmt --all -- --check
    cargo clippy --workspace --all-targets -- -D warnings
    cargo test --workspace --locked

## APK delivery policy

CI builds are verification-only. It does not upload APKs to Actions artifacts. Production APKs will be signed with the user's own keystore and uploaded directly to per-app GitHub Releases after signing is configured.
