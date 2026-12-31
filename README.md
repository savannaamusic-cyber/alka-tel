# ALKA TEL — Android Contact Manager

ALKA TEL is a complete Android application for cleaning up your address book
safely and generating sample numbers. It reads real contacts directly from
the device through the Android Contacts Provider API, lets you filter them
by country code or keyword, preview and select matches, back them up, and
only then delete — after explicit confirmation.

**Version 1.2** — full Persian (فارسی) RTL interface with the bundled
Vazirmatn font, a text-only **ALKA** gradient wordmark logo, a premium
emerald redesign with smooth animated navigation (bottom bar, staggered
cards, gradient buttons), country flags next to prefixes/numbers, a number
generator, and signed release builds from GitHub Actions.

## Features

### Number Generator (تولید شماره)
- Enter a sample number (e.g. `+79123456789`) or just a country code
  (e.g. `+7`); the app detects the country (flag + Persian name), number
  type and validity using Google libphonenumber. With only a country code,
  a valid example number for that region supplies the length/prefix.
- Choose how many leading digits after the calling code stay fixed
  (default: all but the last 7), then generate 1–5000 unique, validated
  numbers with the remaining digits randomised. Generation is fully
  offline/local and runs off the UI thread.
- Prominent **«ذخیره در مخاطب‌ها»** flow: name prefix (default `ALKA` →
  `ALKA 1`, `ALKA 2`, …), confirmation dialog with count, batch insert via
  the Contacts Provider, progress and success/failure report.
- Copy all numbers, or export them as CSV/VCF via the Storage Access
  Framework.
- Optional **«جستجوی اینترنتی پیش‌شماره»** button: only when tapped, it
  opens a web search for the prefix/operator in the browser (this is the
  only use of the `INTERNET` permission; nothing is uploaded automatically).
- Generated numbers are random samples for testing and may belong to real
  people — use responsibly.

### Country Code Filtering
- Scans real phone contacts directly from the Android device.
- Filters by international prefixes such as `+7`, `+61`, `+44`, `+1`,
  shown with country flags (🇷🇺 +7, 🇮🇷 +98, …). Each contact row also
  shows the flag of the country detected for its specific number.
- Supports multiple country codes at once (comma separated).
- Numbers stored as `0044…` are normalised and matched as `+44…`.
- Select individual contacts or all matching contacts.

### Keyword Contact Filtering
- Searches contact names by custom keywords (e.g. `unknown`, `spam`, `test`,
  `unwanted`). Case-insensitive, exact and partial matches, multiple keywords.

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
- Fully Persian RTL Material 3 interface with bundled Vazirmatn font.
- Premium emerald identity: deep-green gradients, glassy cards, generous
  rounded corners, in both light (soft mint) and dark (green-black) themes
  (system / light / dark, persisted).
- Text-only **ALKA** gradient wordmark on the animated splash, dashboard
  hero header and about card; adaptive launcher icon with the ALKA text on
  a dark-green gradient.
- Smooth motion: animated screen transitions, bottom navigation with
  indicator pill, staggered card entrances, count-up stats, press-scale
  gradient buttons, animated list items.

### Screens
Splash · Dashboard · Number Generator · Country Code Filter · Keyword
Filter · Contact Selection · Backup & Export · Settings

## Privacy

- All contact processing and number generation happens **locally on the
  device**, offline.
- Contacts and generated numbers are **never uploaded** to external servers.
- Permissions: `READ_CONTACTS`, `WRITE_CONTACTS`, and `INTERNET` (only for
  the optional prefix web-search button, which opens the browser).
- Contacts are **never deleted or saved without your explicit confirmation**.
- Backups/exports are written only to a location you pick in the file picker.

## Tech Stack

- Kotlin + Jetpack Compose + Material 3, Vazirmatn font
- Android Contacts Provider API (`ContactsContract`)
- Google libphonenumber 8.13.50 (parsing, validation, region detection)
- Minimum Android 8.0 (API 26), target/compile SDK 35
- Clean, modular structure: `data/` (repository, filters, export, number
  generator), `ui/` (screens, theme, ViewModel), `MainActivity`

## Build with GitHub Actions (recommended)

The workflow at `.github/workflows/android-build.yml` builds a **signed
release APK** automatically on every push to `main`/`master`, and can also
be run manually.

Release signing uses repository secrets (never committed):

| Secret | Purpose |
| --- | --- |
| `ALKA_KEYSTORE_BASE64` | Base64-encoded PKCS12 keystore |
| `ALKA_KEYSTORE_PASSWORD` | Keystore/key password |
| `ALKA_KEY_ALIAS` | Key alias (e.g. `alka`) |

The workflow decodes the keystore to a temp file and passes
`KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` as
environment variables to Gradle. Without the secrets it still builds
(unsigned release), so forks keep working.

1. Push this project to a GitHub repository and set the secrets above.
2. Open the repository's **Actions** tab.
3. Select the **Android Build** workflow (or push a commit to trigger it).
   For a manual build, click **Run workflow**.
4. When the run finishes, open it and download the
   **`alka-tel-release-apk`** artifact from the **Artifacts** section.
5. Unzip the artifact to get `app-release.apk` and install it on your phone
   (you may need to allow installation from unknown sources).

## Build locally

Requirements: JDK 17 and the Android SDK (API 35).

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk

# Signed release (optional):
KEYSTORE_FILE=/path/to/keystore.p12 KEYSTORE_PASSWORD=… \
KEY_ALIAS=alka KEY_PASSWORD=… ./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

Or open the project in Android Studio and run the `app` configuration.

## Project Structure

```
alka-tel/
├── .github/workflows/android-build.yml   # CI: signed release APK
├── app/
│   ├── build.gradle.kts                  # signing from env, version 1.2
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/alkatel/app/
│       │   ├── MainActivity.kt           # permissions, RTL, theme
│       │   ├── data/
│       │   │   ├── Models.kt
│       │   │   ├── ContactsRepository.kt # read/delete/insert contacts
│       │   │   ├── ContactFilters.kt     # country-code + keyword matching
│       │   │   ├── ContactExport.kt      # CSV / VCF builders
│       │   │   └── NumberGenerator.kt    # libphonenumber analysis/generation
│       │   └── ui/
│       │       ├── AlkaApp.kt            # all Compose screens (Persian)
│       │       ├── ContactsViewModel.kt  # UI state + operations
│       │       └── Theme.kt              # themes + Vazirmatn typography
│       └── res/                          # fonts, launcher icon
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/wrapper/                       # Gradle 8.9 wrapper
```
