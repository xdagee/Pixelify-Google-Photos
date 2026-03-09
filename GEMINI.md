# Pixelify-Google-Photos: Gemini Context

This project is an **LSPosed/EdXposed module** designed to spoof Google Pixel device properties and features specifically for the Google Photos application (`com.google.android.apps.photos`).

## Project Overview

- **Purpose:** Enable Pixel-exclusive features (like unlimited backup, Magic Eraser, etc.) on any Android device.
- **Main Technologies:** Kotlin, Android SDK (Target 36), Xposed API.
- **Architecture:**
    - **Spoofing Logic:** Hooks `android.os.Build` fields and `PackageManager.hasSystemFeature()` to mimic Pixel hardware and software capabilities.
    - **Configuration:** `DeviceProps.kt` contains a comprehensive database of Pixel devices (Pixel 1 through Pixel 10a) and their associated feature drops.
    - **User Interface:** A settings app allows users to select specific devices and granularly control which feature sets are spoofed.

## Key Files & Modules

- `app/src/main/java/balti/xposed/pixelifygooglephotos/`:
    - `DeviceProps.kt`: The "brain" of the module; contains hardcoded properties (BRAND, MODEL, FINGERPRINT) and feature flags for all Pixel generations. Now includes support for **Pixel 10a** and **Android 16 (Baklava)**.
    - `DeviceSpoofer.kt`: Implements `IXposedHookLoadPackage` to modify `Build` and `Build.VERSION` fields at runtime.
    - `FeatureSpoofer.kt`: Hooks `ApplicationPackageManager.hasSystemFeature()` to return `true` for requested Pixel-exclusive features.
    - `ActivityMain.kt` & `FeatureCustomize.kt`: Android Activities for user configuration.
- `app/src/main/assets/xposed_init`: Declares the module entry points for the Xposed framework.
- `device_config.json`: Intended for remote device configuration updates.

## Building and Running

The project uses the standard Android Gradle build system.

- **Build Debug APK:** `./gradlew assembleDebug`
- **Build Release APK:** `./gradlew assembleRelease`
- **Clean Project:** `./gradlew clean`
- **Install (via ADB):** `adb install app/build/outputs/apk/debug/app-debug.apk`

**Note:** After installation, the module must be enabled in the LSPosed/EdXposed manager, and the device (or at least the target app) must be restarted.

## Development Conventions

- **Android Internals:** Development requires deep knowledge of Android system properties and the `PackageManager` service.
- **Xposed Hooking:** Hooks are implemented using `XposedHelpers` and typically target `android.app.ApplicationPackageManager`.
- **Styling & Philosophy:** Follows the "Topjohn-wu" style (as defined in `.agent/rules/topjohn-wu-style.md`), prioritizing systemless modifications and elegant, minimal hooks that avoid breaking system stability.
- **Versioning:** Android version spoofing follows the `AndroidVersion` data class in `DeviceProps.kt`, mapping release strings to SDK integers. Supports up to **SDK 36 (Android 16)**.

## Verification Workflow

1.  **Build & Install:** Generate the APK and install it on a rooted device with LSPosed.
2.  **Enable Module:** Ensure `com.google.android.apps.photos` is selected in the LSPosed scope.
3.  **Check Logs:** Monitor LSPosed/Logcat for tags `PixelifyGooglePhotos` to verify hooks are active:
    - `Loaded DeviceSpoofer for com.google.android.apps.photos`
    - `DEVICE PROPS: MODEL - Pixel 10a`
4.  **Functional Test:** Open Google Photos and verify that Pixel-exclusive features (e.g., "Pixel XL" backup or "Pixel 10a" AI features) are available in settings.
