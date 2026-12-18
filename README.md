# Royalty Smart Keyboard

A native Android keyboard (input method editor) by **Royalty Tech Limited**.

## Platform
- Minimum Android: 5.0 (API 21); compatible in principle with Android 9 and newer.
- Package: `com.royaltytech.smartkeyboard`
- Development version: 2027.1

## Implemented in the current development branch
- Android keyboard registration and onboarding to enable/select the keyboard.
- QWERTY typing with shift, one-shot uppercase and double-tap Caps Lock.
- Permanent number row and quick punctuation row.
- Long-press character alternatives with a selectable popup.
- Dedicated symbols page with currencies (including Nigerian Naira), mathematics, technical symbols and punctuation.
- Offline emoji picker with categories for faces, hands, hearts, nature and objects.
- Basic word suggestions from a bundled offline word list, with optional Android spell-checker suggestions when available.
- Backspace, forward delete and session-only undo for text deleted through this keyboard.
- Voice typing through the Android speech-recognition service when available and microphone permission is granted.
- On-device appearance preferences: Midnight, Ocean Blue, Forest Green and Clean Light.
- Optional key vibration feedback, disabled by default and controlled in settings.
- Three on-device keyboard size choices (Compact, Standard and Tall) that scale key rows.
- A named platform-verification catalogue. The catalogue is not yet populated with authentic official badge artwork; badge insertion is intentionally unavailable until assets are verified and packaged.

## Privacy and limitations
- The keyboard currently has no network permission and does not collect or transmit typed text.
- Undo history is held in memory for the active keyboard session and cleared when input ends or changes.
- Voice typing is handled by the speech-recognition service on the device; that service may have its own network and privacy behaviour.
- Android may restrict keyboards in password/secure fields and some apps.
- Users must explicitly enable and select the keyboard in Android settings.
- Personal photo backgrounds, expanded language layouts/dictionaries, clipboard history, custom font styles, swipe typing, stickers/GIFs and genuine platform badge artwork are not yet implemented.
- This is a development build. Automated compilation is not a substitute for installation, runtime, accessibility, privacy and compatibility testing on physical devices.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Debug APKs are for testing and are not signed for Play Store release.
