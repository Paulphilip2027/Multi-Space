# Smart Keyboard – 2026 Edition

A native Android Input Method Editor (IME) by **Royalty Tech Limited**.

## Platform
- Minimum Android: 5.0 (API 21)
- Build target: Android API 35
- Package: `com.royaltytech.smartkeyboard`
- Version: 2026.1

## First working foundation
- Android system keyboard service registration.
- Onboarding screen with explicit Android enable/select keyboard steps.
- Basic offline QWERTY typing, shift, delete, space and enter.
- Offline currency/symbol panel including Nigerian Naira (₦), US dollar ($), euro (€), pound (£), yen (¥), rupee (₹), cedi (₵), won (₩), ruble (₽), lira (₺), dong (₫), peso (₱), baht (฿), shekel (₪), hryvnia (₴), colón (₡), guaraní (₲), kip (₭), tögrög (₮), manat (₼), and common punctuation.
- Basic emoji shortcut.
- Local setup and settings screens.
- No network permission and no keystroke collection/transmission.

## Planned stages (not yet implemented)
- Personal photo backgrounds and multiple polished themes.
- Full emoji and sticker library, GIF search/download.
- Clipboard manager with Android version and privacy restrictions respected.
- Voice typing through available device speech services.
- Decorative font/Unicode styles and personal dictionary.
- Laugh audio playback and user-initiated audio sharing.
- More advanced predictive typing and swipe typing.

## Important compatibility notes
The app cannot silently become the default keyboard. Users must enable and select it in Android settings. Some secure/password fields and some apps restrict input method features. Android APKs do not install on iPhone; iOS support would require a separate iOS keyboard app.

Basic typing and bundled symbols work offline. Online GIF search and online speech services, if added, will require connectivity. The current code is an initial functional foundation and must pass the automated build and device testing before being called release-ready.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Debug APKs are for testing, not Play Store release signing.
