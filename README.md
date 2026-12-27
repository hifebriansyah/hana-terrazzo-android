# Hana Terrazzo for Android

The native Android app of [hana.situs.id](https://hana.situs.id) (project `../hana-terrazzo-web`; the iOS app is
`../hana-terrazzo-ios`): the catalogue of Hana Terrazzo. Kotlin and Jetpack Compose, no WebView; Android 8.0 (API 26)
and later. App id: `id.situs.hanaterrazzo`.

- **Home**: slides, featured products, all products and the shop's address.
- **A product**: price, delivery time, sizes and material, and a button to ask about it on WhatsApp.
- **View in 3D and in your room**: a screen of the app itself (`ModelScreen.kt`), made with
  [SceneView](https://github.com/sceneview/sceneview).
  - **3D**: one finger turns the product, two fingers make it bigger.
  - **In your room** (AR): point the ring at the floor and tap; the product stands there in its real size. This mode only
    shows on phones that Google's AR service (ARCore) supports, and it asks for the camera. The picture stays on the phone.
    The controls are like those of `../pocket-web` (`Hands.kt`, tested by `HandsTest.kt`):

    | You | It |
    |---|---|
    | Drag beside the product | Turns it |
    | Drag the product, or tap another place | Moves it |
    | Two fingers | Bigger or smaller, 10% to 300%; twist to turn. The size is shown at the top |
    | Tap the size at the top | Real size again |
    | Hold one finger still | First size and direction again |

    The iOS app does not have these: Quick Look is Apple's own viewer, with its own controls.
  - Tested on a Redmi Note 14. It must use ARCore's own camera setting (`sessionCameraConfig = null`): with SceneView's
    default, the highest resolution, ARCore crashed there and took the app down with it.
  - It does not use Google's Scene Viewer: that closed by itself on a Redmi Note 14, also with Google's own sample.
- **The products come from the website** (`data/items.json`), so a change there shows here without an update of the app.
  The last list is kept on the phone for when there is no connection.

Not here, but on the website: the links to shops and social media, because they have no address yet.

SceneView stays at 4.34: every newer version that was checked needs Android platform 37, and this project builds with 36.
The 3D engine makes the APK about 17 MB; it holds only the two kinds of processor that real phones have (arm64, armeabi-v7a).

## Build

Needs JDK 17 and the Android SDK with platform 36 (`ANDROID_HOME`).

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew testDebugUnitTest lintDebug assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The release APK is signed with this machine's debug key, which is fine for installing it by hand. Google Play needs a real upload key.
