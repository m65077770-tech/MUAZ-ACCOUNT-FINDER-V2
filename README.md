# MUAZ SECURITY / ACCOUNT FINDER V2

Android native Kotlin starter redesigned around the supplied dark-neon security dashboard reference.

## V2 interface
- Dark black/blue-green gradient panels, emerald/cyan accents
- Protection gauge-style dashboard and quick action cards
- Bottom navigation: Home / Scan / Tools / Alerts
- URL safety heuristic checker and local alert history
- Local password-strength guidance
- Personal account inventory stored on-device
- Free / Premium / Ultra VIP plan structure retained
- Admin dashboard preview
- GitHub Actions APK build

## Important limitations
The protection gauge is a visual dashboard indicator, not a measured device-security score. The URL checker is a lightweight local heuristic, not a reputation service, antivirus, or guarantee. The app does not discover accounts from a phone number or email; platforms do not provide a reliable public endpoint for listing all accounts associated with an identifier. Inventory entries are manually added by the user and remain on the device.

## Subscription prices (display only)
- Free: ৳0
- Premium: ৳149/month
- Ultra VIP: ৳299/month

Real subscriptions, bKash/Nagad payment processing, Firebase backend, OAuth account integrations, and admin permissions are NOT active in this starter. Production implementation requires merchant-approved payment integration, server-side verification, Firebase Auth/Firestore security rules, privacy policy, and store-policy review.

## Build APK with GitHub Actions
1. Upload the project to a GitHub repository.
2. Push to `main`, or run **Build MUAZ SECURITY APK** from Actions.
3. Download artifact `MUAZ-SECURITY-V2-debug`.
4. Install `app-debug.apk` for testing. Public release needs a signed release build.

## Termux
Use JDK 17 + Gradle compatible with Android Gradle Plugin 8.7.3:
```bash
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`
