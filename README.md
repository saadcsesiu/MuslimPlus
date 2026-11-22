# Muslim+ (Powered by Sonnet)

An offline-first, privacy-respecting Islamic companion Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, and **DataStore**, tailored for Bangladesh.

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

## Building the APK

### Prerequisites
- Android Studio Ladybug / Meerkat or newer (or Gradle + Android SDK API 36)
- JDK 17 (or JDK 11+)

### Gradle Commands

Run from the project root directory:

```bash
# Run all unit & Robolectric tests
gradle :app:testDebugUnitTest

# Build Debug APK (installable directly on Samsung & Android devices)
gradle :app:assembleDebug

# Build Release APK (requires signing keystore environment variables)
gradle :app:assembleRelease
```

*(If building on a local machine with the Gradle wrapper script present, you can use `./gradlew` instead of `gradle`.)*

### Output APK Location
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK: `app/build/outputs/apk/release/app-release.apk`

---

## Installing on a Samsung Android Device

1. Transfer `app-debug.apk` to your Samsung phone (via USB, Google Drive, or GitHub Actions artifact download).
2. Tap the `.apk` file in **My Files**.
3. If prompted, enable **Install unknown apps** for **My Files** in Settings.
4. Tap **Install** and launch **Muslim+**.

---

## Uploading to GitHub

1. Export or download the complete project ZIP from AI Studio and extract it locally.
2. Create a new repository on [GitHub](https://github.com/new) (e.g. `MuslimPlus`).
3. Initialize Git and push from the extracted folder:

```bash
git init
git add .
git commit -m "Initial commit: Muslim+ Android application"
git branch -M main
git remote add origin https://github.com/<your-username>/MuslimPlus.git
git push -u origin main
```

Once pushed, the included `.github/workflows/android-apk.yml` workflow automatically runs tests and builds the Debug APK under the **Actions** tab.

---

## Troubleshooting Build Errors

- **`JAVA_HOME` / JDK mismatch**: Ensure JDK 17 is selected in **Android Studio → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
- **SDK Platform 36 missing**: Open **SDK Manager** in Android Studio and install **Android SDK Platform 36** and **Android SDK Build-Tools 36**.
- **KSP / Room compilation errors**: Run `gradle --stop` and rebuild (`gradle :app:assembleDebug`).
- **Release APK signing error**: Release builds read `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` from environment variables. Use `assembleDebug` for testing on personal devices.

---

## Developer

**Developed by**  
Saad Ibna Sarwar  
Founder | Sonnet  
GitHub: https://github.com/saadcsesiu  
Instagram: @saad_tahsan
