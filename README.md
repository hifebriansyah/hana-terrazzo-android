# Hana Terrazzo for Android

The native Android app of [hana.situs.id](https://hana.situs.id) (project `../hana-terrazzo-web`; the iOS app is
`../hana-terrazzo-ios`): the catalogue of Hana Terrazzo. Kotlin and Jetpack Compose, no WebView; Android 8.0 (API 26)
and later. App id: `id.situs.hanaterrazzo`.

- **Home**: slides, featured products, all products and the shop's address.
- **A product**: price, delivery time, sizes and material, and a button to ask about it on WhatsApp.
- **View in 3D and in your room**: opens Google's Scene Viewer, with AR on phones that can do it. Without the Google
  app, the product's page on the website opens.
- **The products come from the website** (`data/items.json`), so a change there shows here without an update of the app.
  The last list is kept on the phone for when there is no connection.

Not here, but on the website: the links to shops and social media, because they have no address yet.

## Build

Needs JDK 17 and the Android SDK with platform 36 (`ANDROID_HOME`).

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew testDebugUnitTest lintDebug assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The release APK is signed with this machine's debug key, which is fine for installing it by hand. Google Play needs a real upload key.
