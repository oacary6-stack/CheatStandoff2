# Cheat Standoff 2 — CART3R companion panel

This is a Kotlin + Jetpack Compose Android companion app with a movable overlay.
It is intentionally limited to independent practice aids and personal notes. It
does not automate Standoff 2, inspect game memory, inject code, aim, or fire.

## Requirements
- Android Studio (current stable)
- JDK 17
- Android SDK Platform 35
- Android 13 device or emulator (minSdk 33)

## Build
1. Extract the ZIP.
2. Open the `CheatStandoff2` folder in Android Studio.
3. Allow Gradle sync to finish.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Install the APK on an Android 13+ device.

The APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`.

## Floating panel
1. Launch the app.
2. Tap **GRANT OVERLAY ACCESS** and enable “Display over other apps”.
3. Return to the app and tap **SHOW FLOATING PANEL**.
4. Drag the panel to move it. Use `−` to collapse and `×` to close it.
5. Use **STOP FLOATING PANEL** in the main app to stop the service.

Android may restrict background services or overlay behavior depending on
manufacturer settings. Start the panel from the visible app activity.

## Notes
- Package: `com.cart3r.standoff`
- Min SDK: 33 (Android 13)
- Target SDK: 33
- UI: Jetpack Compose
- Language: Kotlin
- Gradle wrapper is not bundled; Android Studio can use its configured Gradle
  installation or generate a wrapper for the project.
