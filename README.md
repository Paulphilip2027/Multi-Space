# Smart Keyboard – 2027 Edition

A native Android Input Method Editor (IME) by **Royalty Tech Limited**.

## Platform
- Minimum Android: 5.0 (API 21)
- Build target: Android API 35
- Package: `com.royaltytech.smartkeyboard`
- Version: 2027.1

## First working foundation
- Android system keyboard service registration.
- Onboarding screen with explicit Android enable/select keyboard steps.
- Basic offline QWERTY typing, shift, delete, space and enter.
- Offline currency/symbol panel including Nigerian Naira (₦), US dollar ($), euro (€), pound (£), yen (¥), rupee (₹), cedi (₵), won (₩), ruble (₽), lira (₺), dong (₫), peso (₱), baht (฿), shekel (₪), hryvnia (₴), colón (₡), guaraní (₲), kip (₭), tögrög (₮), manat (₼), and common punctuation.
- Basic emoji shortcut.
- A named platform badge picker for Facebook, Instagram, TikTok, YouTube, WhatsApp, X, Snap Star and Spotify, with compact transparent preview artwork and brand-colour labels. These are visual references, not official platform-issued assets or proof of account verification.
- Voice typing integration through the device speech-recognition service (requires microphone permission and a compatible recognition service).
- Local setup and settings screens.
- No network permission and no keystroke collection/transmission.

## Planned stages (not yet implemented)
- Personal photo backgrounds and multiple polished themes.
- Full emoji and sticker library, GIF search/download.
- Clipboard manager with Android version and privacy restrictions respected.
- Decorative font/Unicode styles and personal dictionary.
- Laugh audio playback and user-initiated audio sharing.
- More advanced predictive typing and swipe typing.

## Important compatibility notes
The app cannot silently become the default keyboard. Users must enable and select it in Android settings. Some secure/password fields and some apps restrict input method features. Android APKs do not install on iPhone; iOS support would require a separate iOS keyboard app.

Basic typing and bundled symbols work offline. Voice typing depends on the speech-recognition service available on the device and may require internet access. Badge images are currently compact visual references rather than licensed official platform artwork. The current code is still a development build and must pass automated compilation and real-device testing before being called release-ready.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Debug APKs are for testing, not Play Store release signing.
