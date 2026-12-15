# MultiSpace

A native Android launcher by Royalty Tech Limited.

## Current foundation
- Kotlin Android application.
- Minimum Android version: Android 9 (API 28).
- Launcher entry point and a first home screen.
- Initial Living Wallpapers gallery categories.
- No paid AI API or cloud backend is required for this foundation.

## Planned development stages
1. Launcher foundation and navigation.
2. Video live-wallpaper engine and local wallpaper preview/apply flow.
3. Home-screen personalisation, app drawer, folders and widgets.
4. Camera experience using device camera capabilities.
5. SmartBoost and BoomSound where supported by Android/device hardware.
6. Secure subscription verification and Paystack payment integration.

## Important limitations
The current gallery is a UI foundation, not a delivered video catalogue. Real video assets must be supplied or licensed, and live wallpaper support on the lock screen depends on the phone manufacturer. Camera quality, optical zoom and audio capabilities remain limited by the device hardware.

## Build
The GitHub Actions workflow builds a debug APK. A debug APK is for testing and is not the signed release package for Play Store distribution.

## Build status
The first source-code foundation has been committed. GitHub Actions is configured to attempt a debug APK build on pushes to `main`.
