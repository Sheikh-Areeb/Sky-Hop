# KMP Guide For This Project

## What KMP Is

Kotlin Multiplatform lets us share Kotlin code across Android and iOS while still using native app hosts.

In this project:

- `composeApp/src/commonMain/app` contains the shared app shell and top-level app state.
- `composeApp/src/commonMain/feature` contains feature-first code such as auth and flights.
- `composeApp/src/commonMain/core` contains cross-cutting shared utilities like platform abstractions.
- `composeApp/src/androidMain` contains the Android entry point.
- `composeApp/src/iosMain` contains the iOS bridge that exposes the shared Compose UI to Swift.
- `iosApp` is the native iOS host app written in SwiftUI that embeds the shared screen.

Think of it like this:

- `commonMain` is the shared engine plus shared screens.
- `androidMain` and `iosMain` are thin adapters that launch the shared app.

## How This App Is Structured

We converted the starter template into a flight-search app called `SkyHop`.

The key shared files are:

- `app/App.kt`: the root Compose UI and all visible screens.
- `app/AppController.kt`: the state holder and event handler for the app.
- `app/AppState.kt`: top-level app state.
- `feature/auth/domain/AuthModels.kt`: auth-related shared models.
- `feature/auth/data/AuthRepository.kt`: local sign-up persistence using multiplatform settings.
- `feature/flights/domain/FlightModels.kt`: shared flight models and search form state.
- `feature/flights/data/SkyScrapperApi.kt`: the RapidAPI client for airport lookup and flight search.
- `core/platform/Platform.kt`: platform abstraction used by shared code.

## App Flow

The flow is:

1. The app starts in `App()`.
2. `App()` creates `AppController()`.
3. `AppController` loads any locally saved user from `AuthRepository`.
4. If no user exists, the sign-up screen is shown.
5. After sign-up, the search screen is shown.
6. Typing in origin or destination triggers airport suggestion lookups.
7. Pressing `Search flights` calls the Sky Scrapper API.
8. Results are mapped into simple `FlightOffer` cards and shown in the list.

## How Each Main File Works

### `feature/auth/domain/AuthModels.kt` and `feature/flights/domain/FlightModels.kt`

These files define the data that moves through the app.

- `TripType`: whether the user is searching round-trip or one-way.
- `CabinClass`: maps UI labels like `Economy` to API values like `economy`.
- `SuggestionField`: tells us whether we are loading origin or destination suggestions.
- `RegisteredUser`: the locally stored sign-up record.
- `SignUpFormState`: the text field state for the sign-up form.
- `AirportOption`: a normalized airport/city suggestion from the API.
- `SearchFormState`: all flight-search inputs and suggestion lists.
- `FlightOffer`: the simplified result card model used by the UI.
- `FlightSearchRequest`: the normalized request object sent to the API layer.

### `app/AppState.kt`

This file contains `AppUiState`, the top-level screen state for the whole app.

This is similar to TypeScript interfaces in React Native, except these models are compiled and used directly by both Android and iOS.

### `feature/auth/data/AuthRepository.kt`

This file handles the local account.

- `currentUser()`: reads a saved user from local storage.
- `signUp(form)`: validates form values, creates a `RegisteredUser`, and stores it.
- `signOut()`: removes the saved user.

Important note:

- This is local-device sign-up, not a real backend authentication system.
- Passwords are stored locally for demo purposes only.
- In a production app, we would use a backend plus secure storage.

### `feature/flights/data/SkyScrapperApi.kt`

This file owns networking.

Important pieces:

- `RapidApiConfig`: holds the API key and host.
- `rapidApiConfig`: current config instance.
- `buildHttpClient()`: creates a Ktor HTTP client with JSON parsing.
- `isConfigured`: checks whether the API key is still the placeholder.
- `searchAirports(query)`: calls the airport autosuggest endpoint and maps it into `AirportOption`.
- `searchFlights(request)`: calls the flight search endpoint and maps the response into `FlightOffer`.

The two-step search matters:

1. We search airports/cities first.
2. We extract `skyId` and `entityId`.
3. We pass those IDs into the flight search endpoint.

That is why the UI stores both free-text queries and selected airport objects.

### `app/AppController.kt`

This is the app brain.

Responsibilities:

- Holds `uiState`.
- Reacts to text-field edits.
- Runs sign-up validation.
- Starts airport suggestion searches.
- Starts flight searches.
- Handles loading, success, and error states.

Main functions:

- `updateName`, `updateEmail`, `updatePassword`, `updateConfirmPassword`
  These update sign-up fields.
- `submitSignUp()`
  Validates and saves the user.
- `signOut()`
  Clears the local user and returns to the sign-up wall.
- `updateOriginQuery()` and `updateDestinationQuery()`
  Update the text fields and trigger autocomplete.
- `selectOrigin()` and `selectDestination()`
  Save the selected airport object from suggestions.
- `updateDepartDate()`, `updateReturnDate()`, `updateAdults()`
  Update form values.
- `updateTripType()` and `updateCabinClass()`
  Update selected filters.
- `searchFlights()`
  Validates the form, calls the API, and stores the resulting offers.
- `fetchSuggestions()`
  Shared helper for loading airport suggestions.

If you come from React Native, `AppController` is closest to:

- a custom hook with a lot of state, plus
- async action handlers, plus
- a lightweight view model.

### `app/App.kt`

This file renders the UI.

Main composables:

- `App()`
  Creates the controller and disposes it when needed.
- `AppContent()`
  Decides whether to show sign-up or search.
- `SignUpScreen()`
  Shows the required account creation form.
- `SearchScreen()`
  Shows the Google Flights style search controls and results.
- `FlightLegSummary()`
  Renders one flight leg section.
- `SuggestionRow()`
  Renders airport suggestion chips under a text field.

How Compose works here:

- The UI reads from `uiState`.
- User actions call controller functions.
- The controller updates `uiState`.
- Compose automatically redraws the affected UI.

This is conceptually very similar to React:

- `uiState` is like React state.
- composable functions are like function components.
- recomposition is like rerendering.

## Android And iOS Entry Points

### Android

`composeApp/src/androidMain/.../MainActivity.kt`

- Android launches `MainActivity`.
- `MainActivity` calls `setContent { App() }`.
- That means Android directly shows the shared Compose screen.

### iOS

`composeApp/src/iosMain/.../MainViewController.kt`

- `MainViewController()` wraps the shared `App()` composable in a UIKit controller.

`iosApp/iosApp/ContentView.swift`

- SwiftUI embeds that shared controller using `UIViewControllerRepresentable`.

So on iOS:

- SwiftUI is the outer shell.
- Shared Compose Multiplatform UI is the actual screen content.

## KMP vs React Native

### What Feels Similar

- Shared business logic exists in one place.
- Shared UI can exist in one place.
- State updates drive rerenders.
- You can keep platform-specific wrappers thin.

### What Feels Different

- KMP compiles to native binaries instead of running JavaScript.
- You write Kotlin, not JavaScript/TypeScript.
- Native APIs are usually easier to access directly from Kotlin when needed.
- There is no JS bridge in the React Native sense.

### Mapping Concepts

- React component -> Compose `@Composable`
- `useState` -> `mutableStateOf`
- custom hook -> controller/state-holder or view model
- fetch/axios service -> Ktor client
- AsyncStorage -> multiplatform settings or platform storage
- screen state object -> `AppUiState`

### Why KMP Can Feel Nice

- Better native interop.
- One language for shared layers.
- Shared UI is possible with Compose Multiplatform.
- Strong compile-time checks across shared code.

### Why RN Can Feel Easier At First

- Larger ecosystem for beginner tutorials.
- Simpler mental model if you already know React.
- Faster to prototype if your team is deeply JS-focused.

## Why We Used Shared Compose UI Here

There are two broad KMP styles:

1. Share logic only, keep Android/iOS UIs separate.
2. Share both logic and UI using Compose Multiplatform.

This project uses option 2.

That is why most of the app lives in `commonMain`.

## Why The Sign-Up Is Implemented This Way

You asked for required user sign-up before flight search.

We implemented:

- a local sign-up wall
- persisted local account data
- sign-out support

This is great for:

- product demos
- architecture learning
- local app flow testing

This is not enough for:

- real user accounts
- cloud sync
- forgot-password flows
- secure production authentication

## How Airport Search Works

Airport search is not just text search for display.

The API expects IDs:

- `skyId`
- `entityId`

So the flow is:

1. User types `Karachi`.
2. `updateOriginQuery()` runs.
3. `fetchSuggestions(ORIGIN, "Karachi")` runs.
4. `searchAirports("Karachi")` calls the API.
5. User taps a suggestion.
6. `selectOrigin()` stores the full `AirportOption`.
7. When searching flights, we pass the stored IDs to the flight endpoint.

This is a common production pattern:

- UI shows human-readable text.
- backend/API calls use machine-readable IDs.

## How Flight Search Works

When the user presses `Search flights`:

1. `searchFlights()` validates form values.
2. `FlightSearchRequest` is created.
3. `SkyScrapperApi.searchFlights()` is called.
4. The request is sent to the RapidAPI endpoint.
5. Raw API JSON is decoded into DTO classes.
6. DTOs are mapped into simple `FlightOffer` objects.
7. The UI renders those offers as cards.

The DTO layer is important because API responses are usually too noisy for direct UI usage.

## Why We Added Repositories And A Controller

This separation keeps the app teachable:

- models describe data
- repositories/services talk to storage or network
- controller coordinates behavior
- composables render UI

If everything lived in one screen file, it would work for a demo, but it would become much harder to learn and extend.

## What To Change Next If You Want To Grow This App

Good next steps:

- move the RapidAPI key out of source code and into a safer secret flow
- add a real backend auth system
- add date pickers instead of text entry
- support multi-city journeys
- add favorites and recent searches
- split `App.kt` into smaller feature files
- add unit tests for `AuthRepository` and `AppController`
- add better response mapping for durations, layovers, and airline logos

## Beginner Reading Order

If you are new to KMP, read the files in this order:

1. `feature/auth/domain/AuthModels.kt`
2. `feature/flights/domain/FlightModels.kt`
3. `app/AppState.kt`
4. `feature/auth/data/AuthRepository.kt`
5. `feature/flights/data/SkyScrapperApi.kt`
6. `app/AppController.kt`
7. `app/App.kt`
8. `MainActivity.kt`
9. `MainViewController.kt`
10. `iosApp/iosApp/ContentView.swift`

That order moves from simple data to behavior to UI to platform hosting.

## Final Mental Model

The easiest way to think about this project is:

- `commonMain` is the real app.
- Android and iOS mostly host that shared app.
- Compose renders the UI.
- the controller changes state.
- the repositories talk to storage and network.
- KMP lets both mobile platforms reuse the same Kotlin code.
