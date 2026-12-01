# Netplay

Netplay is an Android movie discovery and playback starter built with Kotlin, Jetpack Compose and Media3.

## Build
GitHub Actions runs **Build Netplay APK** on every push to `main` and on manual dispatch. Download the `Netplay-debug-apk` artifact from the workflow run.

## Included
- Dark Material 3 interface with Home, Search and Watchlist navigation
- Media3 / ExoPlayer demo playback screen
- Firebase Android configuration for project `netplay-pro`
- Google Cast dependency
- GitHub Actions APK workflow

## Important
The visible catalogue and sample video URLs are public demo assets, not a commercial movie catalogue. Add a licensed metadata API and authorized playback URLs before publishing. Firebase Auth, Firestore, Remote Config and Crashlytics dependencies are included; their app flows/rules still need configuration. The Android package is `com.takano3d.netplay`; register this exact package in Firebase.

Restrict the Firebase API key by Android package + SHA-1/SHA-256 in Google Cloud Console and enable only required APIs. Never commit service-account keys or private signing keys.
