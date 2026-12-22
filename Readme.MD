# EUFORIA Mobile Application (Android)

Android companion app for the EUFORIA Event Organizer, Multimedia, and Broadcasting platform ([euforia-website-mocha.vercel.app](https://euforia-website-mocha.vercel.app/)). Built with Kotlin, Jetpack Compose, local SQLite storage, and Firebase for the Mobile Application Development final project (Semester 20261, President University).

## Project Overview

EUFORIA brings the web platform's event portfolio, services, and client contact workflow into a native Android app. Beyond browsing the live web experience inside an integrated WebView, users can register and sign in, configure monthly Corporate Media Retainer contracts through a multi-component form, submit event inquiries, and keep local records synced with Firebase.

## Features and Course Requirements

- **Activity Navigation and Intents**: Three main activities (`AuthActivity`, `MainActivity`, and `SubscriptionActivity`) connected with explicit `Intent` navigation and extra flags (such as `EXTRA_FORCE_AUTH` and notification deep-link routes).
- **Interactive Form Components**: Implemented in `AuthActivity` and `SubscriptionActivity` using Material 3 Jetpack Compose:
  - Text input (`OutlinedTextField`) for PIC name, company name, email, WhatsApp number, and project notes.
  - Password input (`OutlinedTextField` with `PasswordVisualTransformation` and visibility toggle) for account login, registration confirmation, and contract authorization PIN.
  - Selection dropdown (`ExposedDropdownMenuBox`, Compose equivalent of `Spinner`) for client role, factory industry category, and production kickoff schedule.
  - Selection controls (`RadioButton` and `Checkbox`) for choosing retainer tiers (`Starter`, `Growth Industrial`, `Enterprise`), tax invoice requests, live townhall add-ons, and contract agreement.
  - Range sliders (`Slider`, Compose equivalent of `SeekBar`) for contract duration (1 to 12 months) and monthly video quota (2 to 20 videos).
  - Action buttons (`Button` and `OutlinedButton`) for authentication, guest access, inquiry submission, and retainer contract activation.
- **Offline-First SQLite + Firebase Sync**: `EuforiaDatabaseHelper` stores `users`, `subscriptions`, `inquiries`, and `studio_plans` locally in SQLite. When `app/google-services.json` is configured, `EuforiaFirebaseManager` authenticates via Firebase Authentication and syncs records to Cloud Firestore collections (`users`, `subscriptions`, `inquiries`, `studio_plans`, and `device_tokens`).

## Project Structure

```text
app/src/main/java/com/euforia/app/
|-- AuthActivity.kt                    # Login, registration, and guest access
|-- MainActivity.kt                    # WebView shell, JS bridge, bottom tabs, top actions
|-- SubscriptionActivity.kt            # Corporate Media Retainer tiers and contract form
|-- data/
|   |-- firebase/EuforiaFirebaseManager.kt  # Firebase Auth, Firestore sync, session prefs
|   |-- local/EuforiaDatabaseHelper.kt      # Local SQLite schema and CRUD helpers
|   |-- model/EuforiaModels.kt              # Data classes and Firestore mappers
|-- notifications/
|   |-- EuforiaMessagingService.kt          # Firebase Cloud Messaging service
|   |-- EuforiaNotificationHelper.kt        # Local notification channels and alerts
|-- ui/
    |-- components/                         # Logo and loader/offline states
    |-- sheets/EuforiaSheets.kt             # Data & Firebase sheet and Notifications sheet
    |-- theme/Theme.kt                      # Material 3 dark theme palette
```

## Tech Stack

- **Language**: Kotlin (JVM 17)
- **UI**: Jetpack Compose (Material 3) + Android WebView
- **Local Database**: Android SQLite (`SQLiteOpenHelper`)
- **Cloud Backend**: Firebase Authentication, Cloud Firestore, Firebase Cloud Messaging, Firebase Analytics
- **IDE & Build**: Android Studio, Gradle (Kotlin DSL), Min SDK 24, Target SDK 35

## Running Locally

1. Clone this repository and open the project root in Android Studio.
2. Add your own `google-services.json` file inside `app/` (register package name `com.euforia.app.debug` for debug builds or `com.euforia.app` for release builds).
3. Set up your fire base account, In Firebase Console, enable **Authentication (Email/Password)** and **Cloud Firestore**.
4. Sync Gradle and run the `app` configuration on an Android device or emulator (API 24+).

## Team Members

| Name | Student ID | Contributions |
| :--- | :--- | :--- |
| Ferdinand Manurung | 001202500056 | Firebase Integration & Documentation |
| Rahsya Benova Akbar | 001202500001 | UI/UX, XML & Compose Layouts |
| Yarisunal Firdaus | 001202500008 | Activity Logic, Intent & Form Handling |
