# One-build HSOS Suite

The repository defines 84 separate Android application targets: every application in the product catalogue plus HSOS Store.

## One command

```bash
gradle hsosSuite
```

This aggregate task runs app-host tests plus unit-test, release-lint and release-assembly tasks for every Android app in a single Gradle invocation. CI runs the same task and then verifies every APK package ID and SHA-256 digest.

## APK layout

Each module produces an unsigned release APK at:

```
apps/<app-id>/build/outputs/apk/release/<app-id>-release-unsigned.apk
```

Every app has its own application ID and launcher entry. Apps share the HSOS design system and a small platform-integration host.

## Current implementation levels

- HSOS Store: catalogue preview. Its installer remains disabled until signed production releases and a trusted public read-only distribution endpoint are available.
- HSOS Calculator, Notes, Tasks: app-specific first versions with unit tests.
- Other catalogue apps: first-build integration shells. Supported Android intents, document pickers, settings pages and share targets work where the platform provides a handler. Dedicated editors, engines, storage, network protocols and specialist services are still in development.
- Vault, Authenticator, Secure Notes and Encrypt deliberately do not accept secrets in the integration shell. They require separate security-reviewed implementations.

CI creates unsigned release APKs for verification only. It never uploads APKs as Actions artifacts. Signed production APKs will be published directly as GitHub Release assets once signing is configured.
