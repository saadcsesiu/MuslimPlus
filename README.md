# Muslim+ (Powered by Sonnet) — v1.1.0

An offline-first, privacy-respecting Islamic companion Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, and **DataStore**, tailored for Bangladesh.

## Design Identity (v1.1.0)

- **Warm Cream White Canvas**: `#F8F5EF` & Soft Cream `#F1EDE5`
- **Deep Burgundy Signature Accent**: `#721C35` / `#4D1025`
- **Premium Feature Cards**: Black-to-Charcoal gradients (`#151515` → `#242424`) with subtle highlights and crisp contrast
- **Refined Motion & Accessibility**: Lightweight spring interactions and screen transitions that respect Android system reduced-motion settings

---

## Key Features

- **100% Offline Astronomical Prayer Engine (`Asia/Dhaka`, UTC+6)**
  - Calculates Suhoor End, Fajr, Sunrise, Dhuhr, Asr, Maghrib & Iftar, Isha, and Tahajjud (Start & End) dynamically for 100+ years without internet access.
  - Supports all **64 districts of Bangladesh** (default: Dhaka).
  - Immune to device timezone changes by anchoring calculations to Bangladesh Standard Time (`Asia/Dhaka`).
  - Clearly displays **Prohibited Prayer Periods (`নিষিদ্ধ সময়`)**: Sunrise, Solar Noon (Zawal), and Sunset.
  - Configurable calculation methods (Karachi 18°/18°, MWL, ISNA, Egyptian, Umm Al-Qura) and Asr Juristic methods (Hanafi 2x / Standard 1x).
- **Dynamic Bengali & Hijri Calendars**
  - Bangla Academy Revised Calendar conversion (`বৈশাখ`–`চৈত্র`, including leap-year Falgun).
  - Offline Tabular Hijri Calendar conversion with optional ±2 day adjustment for local moon-sighting alignment.
- **Dua (`দুয়া`)**
  - Expandable cards and full reading view with complete Bengali pronunciation and meaning.
- **Features (`ফিচার`)**
  - **নামাজের প্রাথমিক বিষয়াবলী**: আহকাম, আরকান, ওয়াজিব, সুন্নাত, মাকরুহ, ও নামাজ ভঙ্গের কারণ।
  - **নামাজের ওয়াক্ত ও রাকাত**: সহীহ হাদীস অনুসারে নামাজের ওয়াক্ত ও রাকাত বিবরণ।
- **Important Hadith (`গুরুত্বপূর্ণ হাদিস`)**
  - Personal offline Hadith vault backed by **Room Database** with unlimited entries, copy-paste editor, detail reading view, editing, and confirmation-gated deletion.

---

## Building the APK Locally

### Prerequisites
- Android Studio Ladybug / Meerkat or newer (or Gradle 9.3.1 + Android SDK API 36)
- JDK 17 (or JDK 11+)

### Gradle Commands

Run from the project root directory:

```bash
# Run all unit & Robolectric tests
gradle :app:testDebugUnitTest

# Build Debug APK (installable directly on Android devices)
gradle :app:assembleDebug

# Build Signed Release APK (requires signing environment variables)
gradle :app:assembleRelease
```

*(If building on a local machine with the Gradle wrapper script present, you can use `./gradlew` instead of `gradle`.)*

### Output APK Location
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release.apk`

---

## Publishing "Muslim Plus+ Global Release" (v1.1.0) on GitHub

This repository is pre-configured so **zero sensitive files** (`.jks`, `.keystore`, `.keystore.base64`, `.env`, `local.properties`, `.aistudio/`) are ever pushed to GitHub (`.gitignore` blocks all of them automatically). GitHub Actions generates an ephemeral debug keystore when needed and builds, tests, and publishes **`Muslim Plus+ Global Release`** directly from your repository.

### Step 1: Verify No Sensitive Files Are Staged Before Pushing

```bash
git status
```

Make sure no `.jks`, `.keystore`, `.keystore.base64`, `.env`, or `local.properties` files appear in the staged changes.

### Step 2: (Recommended) Add Release Signing Secrets in GitHub

To publish a **production release-signed APK** (`MuslimPlus-v1.1.0-release.apk`) without storing any keystore file in GitHub:

1. Generate a keystore locally (one time only, kept only on your computer):
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convert it to single-line Base64:
   - **macOS / Linux:** `base64 -i my-upload-key.jks | tr -d '\n'`
   - **Windows (PowerShell):** `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))`
3. In GitHub **Settings → Secrets and variables → Actions → New repository secret**, add:

| Secret Name | Value |
|---|---|
| `KEYSTORE_BASE64` | Single-line Base64 string of `my-upload-key.jks` |
| `STORE_PASSWORD` | Your keystore password |
| `KEY_PASSWORD` | Your key password for alias `upload` |

*(If you haven't added these 3 secrets yet, the workflow still succeeds and publishes an installable `MuslimPlus-v1.1.0-debug.apk` to GitHub Releases until you add them.)*

### Step 3: Push & Release Globally

```bash
git add .
git commit -m "v1.1.0: Cream White & Burgundy UI redesign and updated logo"
git push origin main
```

Pushing to `main` (or pushing a `v1.1.0` tag, or clicking **Actions → Build & Release Muslim+ APK → Run workflow**) automatically runs all tests, builds the APK, and publishes it globally under **Releases → Muslim Plus+ Global Release (`v1.1.0`)**.

---

## Installing on a Samsung / Android Device

1. Download `MuslimPlus-v1.1.0-release.apk` (from GitHub **Releases**) or `MuslimPlus-v1.1.0-debug.apk` (from GitHub **Actions** artifacts).
2. Open the `.apk` file in **My Files** (or your device file manager).
3. If prompted, enable **Install unknown apps** for **My Files** in Settings.
4. Tap **Install** and launch **Muslim+**.

---

## Developer

**Developed by**  
Saad Ibna Sarwar  
Founder | Sonnet  
GitHub: https://github.com/saadcsesiu  
Instagram: @saad_tahsan
