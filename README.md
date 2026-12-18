# Royalty Smart Keyboard

A native Android keyboard (input method editor) by **Royalty Tech Limited**.

## Platform
- Minimum Android: 5.0 (API 21); designed for Android 9 and newer.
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
- A 17-entry platform badge **sticker catalogue** with separate platform/variant names, a scrollable picker, and local transparent-image preview loading.
- Android rich-content image insertion code for packaged PNG stickers on Android 7.1+ when the receiving text field advertises PNG or wildcard image MIME support. The content provider is non-exported and grants read access for the submitted content URI.

## Badge sticker status — not yet complete
The badge feature is decorative only. It does not connect to platforms, verify accounts, or confer verification.

The picker and insertion mechanism are implemented, but the 17 original badge image files have **not yet been added** to `app/src/main/assets/badges/`. Until those authentic assets are packaged, the picker reports that artwork is pending and insertion cannot succeed. No generic or imitation images are substituted.

The following work remains before the badge feature can be called complete:
1. Obtain and verify the original visual artwork for each named platform/variant.
2. Package each image under its mapped filename in `app/src/main/assets/badges/`.
3. Check transparent edges, original colours, silhouette, internal symbol and proportions.
4. Test image insertion on a physical Android 9+ phone in receiving apps that support rich image content.
5. Decide whether a safe fallback is possible for apps that do not accept image content; no clipboard/share fallback is currently implemented.

## Privacy and limitations
- The keyboard currently has no network permission and does not collect or transmit typed text.
- Undo history is held in memory for the active keyboard session and cleared when input ends or changes.
- Voice typing is handled by the speech-recognition service on the device; that service may have its own network and privacy behaviour.
- Android may restrict keyboards in password/secure fields and some apps.
- Users must explicitly enable and select the keyboard in Android settings.
- Personal photo backgrounds, expanded language layouts/dictionaries, clipboard history, custom font styles and swipe typing are not yet implemented.
- Automated compilation is not a substitute for installation, runtime, accessibility, privacy and compatibility testing on physical devices.

## Build
GitHub Actions builds a debug APK on pushes to `main`. Debug APKs are for testing and are not signed for Play Store release.
