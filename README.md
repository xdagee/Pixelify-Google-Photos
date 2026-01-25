# Pixelify-Google-Photos

LSPosed / EdXposed module to add Google Pixel features on Google Photos for any device.

## Supported Devices

- Pixel XL through Pixel 10 Pro Fold
- Android 7.1.2 (Nougat) through Android 16 (Baklava)

## Installation

1. Install Magisk, [LSPosed](https://github.com/LSPosed/LSPosed) or [EdXposed](https://github.com/ElderDrivers/EdXposed)
2. Install the APK from the [Releases](https://github.com/BaltiApps/Pixelify-Google-Photos/releases) page
3. Open LSPosed/EdXposed and enable the module (Google Photos is auto-selected on LSPosed)
4. Reboot your device
5. Clear Google Photos app data if features don't appear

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
