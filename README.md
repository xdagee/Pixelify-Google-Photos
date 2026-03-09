# Pixelify-Google-Photos

LSPosed / EdXposed module to spoof Google Pixel device properties and features for the Google Photos application (`com.google.android.apps.photos`).

## Features

- **Jetpack Compose UI:** A modern, Material 3 based interface for easy configuration.
- **Device Spoofing:** Mimic any Pixel device from Pixel 1 through Pixel 10a.
- **Android 16 (Baklava) Support:** Updated for the latest Android version (SDK 36).
- **Granular Feature Control:** Selectively enable Pixel-exclusive features like unlimited backup, Magic Eraser, and more.
- **Remote Configuration:** Dynamically updates device profiles without app updates.

## Supported Devices & Versions

- **Devices:** Pixel XL through Pixel 10a
- **Android Versions:** Android 7.1.2 (Nougat) through Android 16 (Baklava)

## Installation

1. Ensure your device is rooted with Magisk or KernelSU.
2. Install [LSPosed](https://github.com/LSPosed/LSPosed) or [EdXposed](https://github.com/ElderDrivers/EdXposed).
3. Install the Pixelify-Google-Photos APK.
4. Enable the module in your Xposed manager and ensure "Google Photos" is in the scope.
5. Reboot your device (or force stop Google Photos).
6. Clear Google Photos app data if features don't appear immediately.

## Links

- [LSPosed Module Repo](https://github.com/Xposed-Modules-Repo/balti.xposed.pixelifygooglephotos)
- [Development Repo](https://github.com/BaltiApps/Pixelify-Google-Photos)
- [Telegram Group](https://t.me/pixelifyGooglePhotos)

## How It Works

The module hooks `hasSystemFeature()` in `android.app.ApplicationPackageManager`. When Google Photos checks for Pixel-specific features, the module returns `true`, enabling Pixel-exclusive functionality.

Additionally, the module can spoof `build.prop` values (`BRAND`, `MANUFACTURER`, `MODEL`, `FINGERPRINT`) to match various Pixel devices.

Feature flags are derived from:

- [DotOS sources](https://github.com/DotOS/android_vendor_dot)
- [PixelFeatureDrops](https://github.com/ayush5harma/PixelFeatureDrops)

## Disclaimer

The user takes sole responsibility for any damage arising from use of this module, including physical damage, injury, data loss, or legal matters. This project is provided for educational purposes.
