# ALKA TEL — Android Contact Manager

ALKA TEL is a complete, professional Android application for cleaning up your
address book safely. It reads real contacts directly from the device through
the Android Contacts Provider API, lets you filter them by country code or
keyword, preview and select matches, back them up, and only then delete —
after explicit confirmation.

## Features

### Country Code Filtering
- Scans real phone contacts directly from the Android device.
- Filters by international prefixes such as `+7`, `+61`, `+44`, `+1`.
- Supports multiple country codes at once (comma separated).
- Numbers stored as `0044…` are normalised and matched as `+44…`.
- Select individual contacts or all matching contacts.

### Keyword Contact Filtering
- Searches contact names by custom keywords (e.g. `unknown`, `spam`, `test`,
  `unwanted`).
- Exact and partial name matches, case-insensitive.
- Multiple keywords at once.

### Bulk Contact Deletion
- Deletes selected contacts from the actual Android address book using
  Contacts Provider batch operations on raw contacts.
- Full preview of matching contacts before deletion, with selected counts.
- Explicit confirmation dialog listing contacts before anything is deleted.
- Backup/export (CSV and VCF) before deletion via the Storage Access
  Framework — you choose where the file goes.
- Per-contact deletion results, including error messages for failures.

### Direct Phone Integration
- Reads contacts from Google, SIM, and other synchronised accounts via the
  Contacts Provider API. No manual file imports.
- Runtime permission flow for `READ_CONTACTS` / `WRITE_CONTACTS`.
- One-tap refresh straight from the device.

### Design
- Material 3 interface with premium dark and light themes (system / light /
  dark, persisted).
- Splash screen, dashboard with live stats, rounded cards, smooth animations.
- Custom ALKA TEL branding and adaptive launcher icon.

### Screens
Splash · Dashboard · Country Code Filter · Keyword Filter · Contact
Selection · Backup & Export · Settings

## Privacy

- All contact processing happens **locally on the device**.
- Contacts are **never uploaded** to external servers.
- Only two permissions are requested: `READ_CONTACTS` and `WRITE_CONTACTS`.
- Contacts are **never deleted without explicit user confirmation**.
- Backups are written only to a location you pick in the system file picker.

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- Android Contacts Provider API (`ContactsContract`)
- Minimum Android 8.0 (API 26), target/compile SDK 35
- Clean, modular structure: `data/` (repository, filters, export),
  `ui/` (screens, theme, ViewModel), `MainActivity`

## Build with GitHub Actions (recommended)

This repository includes a ready-to-use workflow at
`.github/workflows/android-build.yml`. It builds a debug APK automatically on
every push to `main`/`master`, and can also be run manually.

1. Push this project to a GitHub repository.
2. Open the repository's **Actions** tab.
3. Select the **Android Build** workflow (or push a commit to trigger it).
   For a manual build, click **Run workflow**.
4. When the run finishes, open it and download the
   **`alka-tel-debug-apk`** artifact from the **Artifacts** section.
5. Unzip the artifact to get `app-debug.apk` and install it on your phone
   (you may need to allow installation from unknown sources).

## Build locally

Requirements: JDK 17 and the Android SDK (API 35).

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Or open the project in Android Studio and run the `app` configuration.

## Project Structure

```
alka-tel/
├── .github/workflows/android-build.yml   # CI: builds + uploads debug APK
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/alkatel/app/
│       │   ├── MainActivity.kt           # permissions, theme persistence
│       │   ├── data/
│       │   │   ├── Models.kt
│       │   │   ├── ContactsRepository.kt # Contacts Provider read/delete
│       │   │   ├── ContactFilters.kt     # country-code + keyword matching
│       │   │   └── ContactExport.kt      # CSV / VCF backup builders
│       │   └── ui/
│       │       ├── AlkaApp.kt            # all Compose screens
│       │       ├── ContactsViewModel.kt  # UI state + operations
│       │       └── Theme.kt              # Material 3 light/dark themes
│       └── res/                          # strings, themes, launcher icon
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/wrapper/                       # Gradle 8.9 wrapper
```
