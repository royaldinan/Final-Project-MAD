# EUFORIA Android

An Android Studio project for the EUFORIA event-organizer website:

- Website: https://euforia-website-mocha.vercel.app/
- App name: EUFORIA
- Application ID: `com.euforia.app`
- Minimum Android version: Android 7.0 (API 24)
- Target SDK: 35
- Language/UI: Kotlin + Jetpack Compose + Android WebView

## Implementation approach

This is a **hybrid Android app**. The native Android layer provides the app entry point, branded splash screen, Android back navigation, file selection, downloads, external-link handoff, loading feedback, and a connection-error screen. The responsive EUFORIA website is rendered inside a secured WebView.

This approach preserves the actual live website UI and the full set of public routes without fabricating missing copy, visuals, CMS records, or server behavior. The website itself currently contains several explicitly labelled sample records and contact placeholders; the app displays the live site as published.

The public routes include Home, About, Services and individual service pages, Our Works and project details, Live Studio / AI Event Kit Planner, Contact, Privacy Policy, and Terms & Conditions. These remain website-driven, so changes published to the Vercel site appear in the app without rebuilding the APK.

## Open in Android Studio

1. Extract this ZIP.
2. Open Android Studio and choose **Open**.
3. Select the extracted `EUFORIA_Android` folder (the one containing `settings.gradle.kts`).
4. Allow Gradle sync. Use JDK 17 and Android SDK Platform 35.
5. Run the `app` configuration on an emulator or Android phone.

The included `gradlew` / `gradlew.bat` scripts bootstrap Gradle 8.10.2 on first use. Android Studio can also sync the Gradle project directly.

## Build a debug APK

From the project folder on Windows:

```bat
gradlew.bat assembleDebug
```

Or on macOS/Linux:

```bash
./gradlew assembleDebug
```

The APK is generated at:

`app/build/outputs/apk/debug/app-debug.apk`

To install from a connected Android device:

```bash
gradlew.bat installDebug
```

## App behavior

- Site pages on `euforia-website-mocha.vercel.app` stay inside the app.
- External sites and `tel:`, `mailto:`, WhatsApp, and other non-web schemes are handed to Android.
- The system Back button navigates WebView history first.
- HTML file inputs can open Android's file picker.
- Browser downloads are passed to Android Download Manager.
- The app requires an internet connection; it is not an offline copy of the site.
- JavaScript and DOM storage are enabled because the Live Studio and planner are interactive.
- File-system access from web content and cleartext HTTP traffic are disabled.

## Updating the website URL

The start URL is defined in `app/build.gradle.kts` as `BuildConfig.START_URL` and read by the app at runtime. Change it there if the Vercel deployment URL changes.

## Important scope note

A public website URL does not expose the website's private source repository, CMS credentials, database, or server-side form API. This app therefore hosts the live responsive frontend rather than claiming to be a full offline/native rewrite. A fully native app with independent data storage and native implementations of every business flow would require the website source/API contract and approved image/font assets.
