# HSOS Store

HSOS Store is the Material 3 catalogue and discovery centre for HSOS Suite.

## Catalogue

- Browse, search and filter the 83 HSOS app entries.
- Check the latest public GitHub Release when the Store opens, and manually refresh.
- Download the matching signed APK asset from the latest release page.
- Browse official web services (Proton Mail, Gmail, Google Calendar, Drive, Meet, YouTube Music, Google Maps, OpenStreetMap and Google Translate).
- Aurora Store appears as an external app-store source. If installed, HSOS Store opens it; otherwise it opens Aurora's official website.
- Web-app entries open their official websites. If a site and browser support PWA installation, users can use the browser's Install app / Add to Home screen command. HSOS Store does not falsely promise that every website is installable.

## Release updates and installation

The Store reads the public, unauthenticated GitHub Releases API for `kyradai/hsos-suite`. No personal access token or signing secret is embedded in the APK. APKs are fetched from HTTPS GitHub release assets. Android's package installer remains responsible for user confirmation and enforcing signing-certificate compatibility when updating an installed package.

A release existing does not mean every app feature is complete. Each HSOS app's catalogue status remains visible, and integration shells are not presented as finished applications.

## Limitations

- Android does not allow one app to silently install another app on ordinary devices. Users must confirm installation, and may need to allow installs from the chosen source.
- PWA installation is browser-managed and only offered for websites that meet the browser's installability criteria.
- Aurora Store is a separate project; its availability and policies are outside HSOS control.
