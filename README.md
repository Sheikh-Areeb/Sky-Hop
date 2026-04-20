# SkyHop ✈

A Kotlin Multiplatform flight search app built with Compose Multiplatform, targeting **Android** and **iOS**.

---

## Features

- Sign up / log in with local in-memory auth
- Search flights by route, date, passengers, and cabin class
- Airport suggestions with 300 ms debounce (mock data, min 3 chars)
- ± passenger stepper (1–9 adults)
- Dedicated Results screen with a back button and trip summary header
- Color-coded stop badges (green = Nonstop, orange = 1 stop, red = 2+ stops)
- Flight timeline cards showing departure/arrival times and +1-day indicator

---

## Project Structure

```
composeApp/src/commonMain/
└── kotlin/com/example/mykotlinapplication/
    ├── app/
    │   ├── App.kt                  # Thin router — screen switching only
    │   ├── AppController.kt        # Business logic + state mutations
    │   ├── AppState.kt             # AppUiState data class + Screen enum
    │   ├── Theme.kt                # SkyHopTheme (Material 3, brand blue #1060AC)
    │   └── screens/
    │       ├── auth/
    │       │   ├── SignUpScreen.kt
    │       │   └── LoginScreen.kt
    │       ├── search/
    │       │   └── SearchScreen.kt # Form + suggestion list + empty state
    │       └── results/
    │           └── ResultsScreen.kt # Flight offer cards + leg timeline
    ├── feature/
    │   ├── auth/
    │   │   ├── data/AuthRepository.kt
    │   │   └── domain/AuthModels.kt
    │   └── flights/
    │       ├── data/
    │       │   ├── FlightRepository.kt   # Data layer used by AppController
    │       │   ├── MockFlightData.kt     # 20 airports + 6 flight offers
    │       │   └── SkyScrapperApi.kt     # Kept for future live API integration
    │       └── domain/FlightModels.kt
    └── core/
        └── platform/               # Platform-specific expect/actual declarations
```

---

## Architecture

```
UI (Compose screens)
        │ reads
        ▼
AppUiState  (immutable data class, observed via Compose state)
        ▲ mutated by
        │
AppController  (single source of truth, coroutine scope)
        │ calls
        ▼
FlightRepository  ──► MockFlightData (airports + offers)
AuthRepository    ──► In-memory user store
```

State flows down, events go up — no ViewModel, no external navigation library. Navigation is a `Screen` enum in `AppUiState`; routing lives in `App.kt`.

---

## Getting Started

### Prerequisites

| Tool           | Version                 |
| -------------- | ----------------------- |
| Android Studio | Meerkat or newer        |
| JDK            | 17+                     |
| Android SDK    | API 26+ (target API 36) |
| Xcode          | 15+ (iOS only)          |

### Run on Android

```shell
# Windows
.\gradlew :composeApp:installDebug

# macOS / Linux
./gradlew :composeApp:installDebug
```

Or open in Android Studio and run the `composeApp` configuration.

### Run on iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and press **Run** (`⌘R`).

### Run on Web (Wasm)

```shell
.\gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

---

## Tech Stack

| Layer         | Library                                  |
| ------------- | ---------------------------------------- |
| UI            | Compose Multiplatform 1.10.3             |
| Design system | Material 3 1.10.0-alpha05                |
| HTTP client   | Ktor 3.3.1 (kept for future API)         |
| JSON          | kotlinx.serialization                    |
| Local storage | multiplatform-settings 1.3.0             |
| Build         | Gradle Kotlin DSL + `libs.versions.toml` |

---

## Mock Data

All flight and airport data is served from `MockFlightData.kt`. No API key is required to run the app. The `SkyScrapperApi` class (RapidAPI sky-scrapper) is preserved in the codebase for future live-data integration.

---

## Git History

```
ea22bec  chore: initial project state before refactor
c7612e2  refactor: wire FlightRepository, remove live API from controller
bfb3e50  ui: improve search form and flight offer cards
16adb3b  refactor: split screens into dedicated files, add Results screen with back navigation
```

- [/composeApp](./composeApp/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./composeApp/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./composeApp/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./composeApp/src/jvmMain/kotlin)
    folder is the appropriate location.

- [/iosApp](./iosApp/iosApp) contains iOS applications. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

### Build and Run Android Application

To build and run the development version of the Android app, use the run configuration from the run widget
in your IDE’s toolbar or build it directly from the terminal:

- on macOS/Linux
  ```shell
  ./gradlew :composeApp:assembleDebug
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:assembleDebug
  ```

### Build and Run Web Application

To build and run the development version of the web app, use the run configuration from the run widget
in your IDE's toolbar or run it directly from the terminal:

- for the Wasm target (faster, modern browsers):
  - on macOS/Linux
    ```shell
    ./gradlew :composeApp:wasmJsBrowserDevelopmentRun
    ```
  - on Windows
    ```shell
    .\gradlew.bat :composeApp:wasmJsBrowserDevelopmentRun
    ```
- for the JS target (slower, supports older browsers):
  - on macOS/Linux
    ```shell
    ./gradlew :composeApp:jsBrowserDevelopmentRun
    ```
  - on Windows
    ```shell
    .\gradlew.bat :composeApp:jsBrowserDevelopmentRun
    ```

### Build and Run iOS Application

To build and run the development version of the iOS app, use the run configuration from the run widget
in your IDE’s toolbar or open the [/iosApp](./iosApp) directory in Xcode and run it from there.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/#compose-multiplatform),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).
