# HSOS Store

HSOS Store is the independent catalogue and app installation centre for HSOS Suite.

## Current preview scope

- Browse the initial HSOS app catalogue.
- Search by app name and description.
- Filter by app family.
- Display development/availability status.
- Uses the shared HSOS Material 3 design system and Android dynamic colours.

## Installer status

The install button is intentionally unavailable until a signed, versioned app release and trusted public catalogue entry exist. The production installer must verify HTTPS, package ID, version, SHA-256, and expected signing-certificate fingerprint before handing the package to Android's PackageInstaller. Android's own confirmation UI remains mandatory on standard Android devices.

Do not embed GitHub personal access tokens or signing secrets in this app. The repository is currently private; the Store needs a public read-only release/catalogue endpoint or a separately approved authenticated distribution service before remote installs can work for ordinary users.
