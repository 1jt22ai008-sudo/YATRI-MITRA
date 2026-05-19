# YatriMitra

YatriMitra is a Kotlin, Jetpack Compose, MVVM Android app for smart rural/shared-auto public transport tracking.

## Included

- Firebase Authentication with Google sign-in and phone-entry demo login path.
- Firebase Realtime Database route, vehicle, report, notification, and token repositories.
- Firebase Cloud Messaging service and notification channel.
- Gemini API repository with a compile-safe demo fallback.
- Hilt dependency injection.
- Navigation Compose bottom tabs.
- DataStore onboarding/preferences.
- StateFlow, Coroutines, loading/error states, and offline Firebase cache.
- Home dashboard, onboarding, route map, report, pump timer, AI tips, notifications, profile, settings, and splash screens.

## Keys

Set real values in `local.properties`:

```properties
GEMINI_API_KEY=your_gemini_key
WEB_CLIENT_ID=your_firebase_web_client_id
```

Place the official Firebase Android config at `app/google-services.json`. The Google Services Gradle plugin generates Firebase resources automatically at build time.

## Build

```powershell
.\gradlew.bat :app:assembleDebug
```

## Project 84 Success Criteria Mapping

### Problem Statement

In smaller towns, commuters often do not know when the next shared auto will arrive. YatriMitra demonstrates a simple route simulation where shared autos move along a local route and users can estimate arrival time at their selected stop.

### ETA Formula

The app uses the required formula:

```text
ETA = Distance / Speed
```

For looped routes, if an auto has already passed the selected stop, the remaining route distance is added before calculating ETA.

### StateFlow Usage

The Project 84 demo state is exposed from `HomeViewModel` as `simulationState: StateFlow<SimulationUiState>`. The Compose Home screen observes this state and redraws the route, stops, vehicles, and ETA as values change.

### Vehicle Movement Logic

Vehicle movement is elapsed-time based:

```text
nextDistance = currentDistance + speedKmph * elapsedHours
```

The position wraps around the route length to create a continuous loop. This avoids random jumps and keeps vehicle icons moving smoothly.

### Rotation-Safe ViewModel Logic

The simulation is owned by `HomeViewModel`, not by the composable screen. Android keeps the ViewModel across configuration changes, so rotating the device does not reset vehicle positions, selected stop, or pause/resume state.

### UI Criteria

- Home is now a map-first Uber-style live tracking screen using OpenStreetMap/OSMDroid.
- The route polyline is drawn over the real map and stop markers can be tapped to select the ETA target.
- Shared auto markers move continuously along the route and can be tapped to select a vehicle.
- Selected auto state is stored in `SimulationUiState`, so selection and follow mode survive rotation.
- ETA is displayed prominently in the bottom tracking sheet and updates from the current simulated distance and speed.
- Previous/Next stop controls are included in the bottom sheet.
- Pause/Resume controls are included and do not reset vehicle positions.
- The Map tab is an expanded live tracking mode with the same realtime simulation plus street-map context.

### Premium Mobility UI

- Floating route/status card mirrors modern cab-tracking apps.
- Rounded bottom sheet shows auto number, driver, ETA, current/next stop, speed, occupancy, delay, and follow mode.
- Bottom navigation is organized as Home, Map, Reports, AI Tips, and Profile.
- If Firebase vehicle data is empty, the ViewModel still provides seeded demo autos so the app remains alive during presentation.
