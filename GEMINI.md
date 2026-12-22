# Pixelify-Google-Photos: Gemini Context

This project is an **LSPosed/EdXposed module** designed to spoof Google Pixel device properties and features specifically for the Google Photos application (`com.google.android.apps.photos`).

## Project Overview

- **Purpose:** Enable Pixel-exclusive features (such as unlimited Storage Saver backup, Magic Eraser, and Pixel feature drops) on any Android device.
- **Main Technologies:** Kotlin, Jetpack Compose (Material 3), Android SDK 36 (Android 16), AGP 9.0.1, Gradle 9.1.0, Xposed API 82.
- **Architecture:**
    - **Spoofing Logic:** Hooks `android.os.Build` / `android.os.Build.VERSION` fields and `android.app.ApplicationPackageManager.hasSystemFeature()` to mimic Pixel hardware and software capabilities.
    - **Configuration:** `DeviceProps.kt` stores verified Pixel device profiles (Pixel XL through Pixel 10 Pro Fold) and feature drops, defaulting to **Pixel 5** (`Pixel 2020`) to preserve unlimited Storage Saver backup by default, with non-destructive legacy alias resolution for `Pixel 10a` -> `Pixel 10`.
    - **User Interface:** Jetpack Compose Material 3 settings screens (`MainScreen`, `FeatureCustomizeScreen`, `AdvancedOptionsScreen`) backed by ViewModels and `XSharedPreferences`.

## Key Files & Modules

- `app/src/main/java/balti/xposed/pixelifygooglephotos/`:
    - `DeviceProps.kt`: Hardcoded verified Pixel build properties (`BRAND`, `MANUFACTURER`, `DEVICE`, `PRODUCT`, `MODEL`, `FINGERPRINT`), feature levels, Android versions up to SDK 36 (Android 16 Baklava), and remote JSON device config loader.
    - `DeviceSpoofer.kt`: Implements `IXposedHookLoadPackage` to reload `XSharedPreferences`, load persisted remote device configs, and spoof `Build` and `Build.VERSION` fields with per-key fault isolation.
    - `FeatureSpoofer.kt`: Hooks both `ApplicationPackageManager.hasSystemFeature` overloads with duplicate-hook protection and O(1) `Set` feature lookups.
    - `ActivityMain.kt`, `FeatureCustomize.kt`, `AdvancedOptionsActivity.kt`, and `ui/`: Jetpack Compose configuration UI and ViewModels.
    - `Utils.kt`: Root force-stop execution, JSON config import/export, and remote `device_config.json` fetching and persistence.
- `app/src/main/assets/xposed_init`: Declares the module entry points for the Xposed framework.
- `device_config.json`: Remote device configuration endpoint consumed by `Utils.fetchDeviceConfig`.

## Building and Running

The project uses Gradle 9.1.0 with Android Gradle Plugin 9.0.1 (compatible with JDK 17 through JDK 25):

- **Run Unit Tests:** `./gradlew testDebugUnitTest`
- **Build Debug APK:** `./gradlew assembleDebug`
- **Build Release APK:** `./gradlew assembleRelease`
- **Install (via ADB):** `adb install app/build/outputs/apk/debug/app-debug.apk`

**Note:** After installation, enable the module in LSPosed/EdXposed, ensure `com.google.android.apps.photos` is in scope, and force stop Google Photos.

## Verification Workflow

1. **Unit Tests & Builds:** Run `./gradlew testDebugUnitTest assembleDebug assembleRelease` and confirm release `mapping.txt` preserves `DeviceSpoofer` and `FeatureSpoofer` entry points.
2. **Device Test:** Install the APK on a rooted device with LSPosed, enable `com.google.android.apps.photos` in scope, and verify `PixelifyGooglePhotos` logs in LSPosed/Logcat.
