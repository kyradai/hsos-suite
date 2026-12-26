# HSOS Suite — Material You, Store, and Future ROM Integration

## Scope

This document records the current application-layer direction. It does not create, build, flash, or configure the future HSOS custom GSI.

## Shared Material 3 design system

All HSOS applications should use the shared `:android:design-system` module and wrap their Compose UI in `HSOSTheme`.

The common appearance controls provide:

- Theme mode: System, Light, Dark.
- Colour palette: Wallpaper (Android Monet dynamic colour), Blue, Green, Purple, Orange, Monochrome.
- Material 3 colour roles and shared component styling.
- Persistent per-application appearance preferences on ordinary Android.

On Android 12 and newer, Wallpaper mode uses Android dynamic colours. Older Android versions fall back to the HSOS Blue palette.

The current implementation stores preferences inside each app's private storage. This is deliberate for ordinary Android compatibility. The future ROM setup contract declares the same defaults and choices so the ROM can seed consistent settings for preinstalled apps. A later ROM-level settings provider can synchronize changes globally without requiring privileged behavior on ordinary Android.


## HSOS Launcher — Monet monochrome icon system

The launcher is responsible for icon theming. Individual app APKs are not required to ship separate HSOS-specific monochrome assets.

The launcher implementation:
- Enumerates installed launcher activities using Android package visibility declarations.
- Uses an app's adaptive-icon monochrome layer on Android 13+ when one exists.
- Falls back to a generated monochrome mask from the app icon when the native layer is absent.
- Applies the active Material 3 Monet primary colour as the icon tint.
- Offers an original-colour toggle.
- Allows per-app custom PNG, JPEG, or WebP icon imports, automatic monochromatization, and reset to the automatic icon.
- Stores icon overrides locally on the device.

Ordinary Android: the themed appearance is guaranteed only inside HSOS Launcher. Other launchers decide independently whether to use Android's themed-icon metadata.

Future GSI: integrate HSOS Launcher with the platform's themed-icon configuration and expose a system-level preference where the selected Android base supports it. The ROM setup metadata enables monochrome icons by default.

Future installer ISO: include the launcher and its default appearance configuration. An ISO does not itself grant privileged Android system integration; that comes from the Android system image.

## HSOS Store

HSOS Store is the first-party catalogue and distribution entry point for separately installable HSOS APKs.

First-party release rules:

- Installable HSOS APKs come from public GitHub Releases.
- Release APKs must be signed with the user's private release identity.
- Package IDs and signing identity remain stable after publication.
- The Store must not treat a debug APK or an Actions-only artifact as a production release.
- The Store should display availability and verification state honestly.

### External sources

Aurora Store is an optional, separately maintained external source. HSOS Store may launch the installed Aurora Store application, or open its official website when it is not installed. HSOS does not bundle, fork, re-sign, or claim ownership of Aurora Store.

Google Play application installation through Aurora remains subject to Aurora's own behavior, Android's package installer and user approval, device compatibility, and the relevant service terms.

Google Drive, Proton VPN, RustDesk, Google Meet, YouTube Music, and other selected external services remain external apps/services unless a specific, supported integration is implemented.

## Future ROM setup contract

`catalog/rom-setup.json` is machine-readable planning metadata for a future HSOS ROM setup wizard. It records:

- The Material 3 theme modes and palettes.
- Default dynamic-colour behavior.
- Required and recommended first-party applications.
- Optional app selection.
- HSOS Store as the first-party installation source.
- Aurora Store as an optional external source.

This metadata is not a ROM installer and does not grant system privileges. The future GSI remains a separate project and is not part of the current HSOS Suite build.

## Next implementation milestones

1. Verify the shared theme implementation across every APK target.
2. Build the HSOS Store release catalogue from the canonical app metadata rather than duplicated hard-coded lists.
3. Implement secure first-party APK installation from signed GitHub Releases, with Android's user-approved package installation flow.
4. Keep Aurora Store as a clearly labelled optional external source.
5. Apply the agreed service decisions to the catalogue and remove apps replaced by external services.
6. Implement dedicated app functionality incrementally; an integration shell is never represented as feature-complete.
