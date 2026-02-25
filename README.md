# SmartBooking SDK

**AI-powered appointment booking for Android, iOS, and Kotlin Multiplatform.** Parse natural language (e.g. *"Book a haircut for tomorrow at 4 PM"*), check availability, resolve conflicts, sync with device calendars, and schedule reminders—with a single shared codebase.

---

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Technical stack](#technical-stack)
- [Prerequisites](#prerequisites)
- [Adding the SDK](#adding-the-sdk)
  - [Android](#android)
  - [iOS](#ios)
  - [Kotlin Multiplatform (KMP)](#kotlin-multiplatform-kmp)
- [End-to-end flow](#end-to-end-flow)
- [API usage](#api-usage)
- [Voice input (speech-to-text)](#voice-input-speech-to-text)
- [Calendar integration](#calendar-integration)
- [Firebase setup](#firebase-setup)
- [Backend (Firestore & custom)](#backend-firestore--custom)
- [How to call sync](#how-to-call-sync)
- [Demo applications](#demo-applications)
- [Building the SDK](#building-the-sdk)
- [Testing](#testing)
- [Versioning & license](#versioning--license)

---

## Overview

SmartBooking SDK is a **Kotlin Multiplatform** library that provides:

- **Natural language parsing** — Extract service type, date, and time from free-form text.
- **Availability & conflict handling** — Check slots and avoid double-booking.
- **Calendar sync** — EventKit (iOS) and Google Calendar (Android) integration.
- **Reminders** — Local notifications (e.g. 1 hour before an appointment).
- **Persistence** — In-memory stores or Firebase (Auth + Firestore) with platform-specific implementations.

The **public API** is minimal: create an SDK instance, call `parse(input)`, and optionally plug in repositories and use cases for full booking flow. Host apps can use the parser only or the full pipeline.

---

## Features

| Feature | Description |
|--------|-------------|
| **Natural language parser** | Extracts `serviceType`, `dateTime`, `instant`, and `confidence` from phrases like *"Book a haircut for tomorrow at 4 PM"* or *"Schedule a dental appointment for next Monday at 10 am"*. |
| **Service types** | HAIRCUT, DENTAL, MASSAGE, CONSULTATION, FITNESS, BEAUTY, MEDICAL, APPOINTMENT (generic), OTHER. Detection uses an alias map (e.g. "haircut", "dentist", "appointment", "booking"). |
| **Availability engine** | Checks slot availability against a `SlotRepository` (in-memory or remote). |
| **Conflict resolution** | Prevents double-booking using a `ConflictResolver` and existing appointments. |
| **Calendar sync** | `expect`/`actual`: Apple EventKit (iOS), Google Calendar API (Android). |
| **Reminders** | `expect`/`actual`: Local notifications at a configurable time before the appointment. |
| **Voice input (speech-to-text)** | Speak a booking phrase; SDK returns transcribed text. Android: `SpeechRecognizer`; iOS: stub (add `SFSpeechRecognizer` in app). Use with `parse()` for voice-driven booking. |
| **Firebase** | Android: Auth + Firestore via `FirestoreAppointmentRepository`. iOS: app can use Firebase in Swift; SDK provides stubs for auth/calendar/reminder. |

---

## Architecture

The SDK follows **clean architecture** with clear layers and platform abstractions.

### High-level layers

```
┌─────────────────────────────────────────────────────────────────┐
│  Public API (SmartBookingSDK)                                     │
│  parse(input) → ParsedIntent                                      │
└─────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────┐
│  Domain layer (commonMain)                                        │
│  • Entities: ParsedIntent, ServiceType, Appointment, TimeSlot     │
│  • Repositories (interfaces): AppointmentRepository, SlotRepo,   │
│    AuthRepository                                                 │
│  • Use cases: BookAppointmentUseCase                             │
└─────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────┐
│  Core logic (commonMain)                                          │
│  • NaturalLanguageParser (date/time + service type extraction)    │
│  • AvailabilityEngine, ConflictResolver                          │
│  • CalendarSync, ReminderScheduler (expect/actual)                │
└─────────────────────────────────────────────────────────────────┘
                                    │
┌─────────────────────────────────────────────────────────────────┐
│  Data & platform (commonMain + androidMain / iosMain)             │
│  • InMemoryAppointmentRepository, InMemorySlotRepository         │
│  • FirestoreAppointmentRepository (Android)                      │
│  • PlatformAuth, PlatformCalendarSync, PlatformReminderScheduler │
│    (expect in commonMain, actual in androidMain/iosMain)         │
└─────────────────────────────────────────────────────────────────┘
```

### Source set layout

| Source set | Role |
|------------|------|
| **commonMain** | Parser, domain entities, repositories interfaces, use cases, availability/conflict logic, expect declarations for auth/calendar/reminder. |
| **androidMain** | Firebase Auth + Firestore implementation, Google Calendar and Android reminder actuals. |
| **iosMain** | Stubs for auth/calendar/reminder (host app can use EventKit/UserNotifications in Swift). |
| **commonTest** | Unit tests for parser, conflict resolver, in-memory repos, SDK facade. |

### Key design decisions

- **Single entry point:** `SmartBookingSDK` exposes `parse(input: String): ParsedIntent`. Full booking is orchestrated by `BookAppointmentUseCase`, which can be wired by the host with custom repositories and platform implementations.
- **No default DI:** The SDK does not ship a DI framework. Host apps pass in parser (or use default) and, for full flow, repositories and engines.
- **Expect/actual for platform:** Calendar, reminders, and auth are abstract in `commonMain` and implemented per platform so that iOS apps can use native Firebase/EventKit without depending on Kotlin for those features.

---

## Technical stack

- **Kotlin** 2.x, **Kotlin Multiplatform** (Android, iOS arm64 & simulator).
- **kotlinx-datetime** — Dates, times, timezones, `Instant`, `LocalDateTime`.
- **kotlinx-coroutines** — Concurrency and suspend APIs.
- **Firebase** — Auth and Firestore on Android (BOM 33.7.x); iOS app may use Firebase via Swift.
- **Testing** — Kotlin Test, Kotest, JUnit 5; Android: JUnit 4, Mockk, Turbine where applicable.

---

## Prerequisites

- **JDK 17+**
- **Android:** Android SDK (compileSdk 35, minSdk 24), Android Studio or Gradle CLI.
- **iOS:** Xcode 15+, macOS (Apple Silicon or Intel). CocoaPods not required; framework is linked manually or via Xcode.
- **Gradle:** 8.x (wrapper included). To regenerate: `gradle wrapper --gradle-version 8.9`.

---

## Adding the SDK

You can consume the SDK in three ways: as an **Android** dependency, as an **iOS** framework, or as a **KMP** shared module. The repository layout is:

```
smrtBookingSDK/
├── shared/          # KMP module (SDK code + framework output for iOS)
├── android/         # Optional Android library wrapper
├── app/             # Android demo app
├── iosApp/          # iOS demo app (Xcode project)
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/
```

---

### Android

**Step 1 — Include the project**

In `settings.gradle.kts` (or `settings.gradle`):

```kotlin
include(":shared")
// If you use a separate android library: include(":android")
```

Point `include` to the path where the `shared` module lives (e.g. submodule or copied path).

**Step 2 — Add dependency**

In your app (or module) `build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":shared"))
    // Optional: Firebase for Auth + Firestore
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
```

**Step 3 — Use the SDK in code**

```kotlin
import co.smrtbooking.sdk.SmartBookingSDK
import co.smrtbooking.sdk.domain.entity.ParsedIntent
import co.smrtbooking.sdk.domain.entity.ServiceType

val sdk = SmartBookingSDK()
val parsed: ParsedIntent = sdk.parse("Book a haircut for tomorrow at 4 PM")
// parsed.serviceType == ServiceType.HAIRCUT
// parsed.dateTime, parsed.instant, parsed.confidence
```

**Step 4 (optional) — Firebase**

- Place `google-services.json` in the app module and apply the Google Services plugin in the app `build.gradle.kts`:
  `id("com.google.gms.google-services")`
- The shared module’s Android source set uses Firebase Auth and Firestore; your app can use `FirestoreAppointmentRepository` and the SDK’s auth expectations by providing the required platform implementations.

---

### iOS

The SDK is consumed as a **static framework** (`SmartBookingSDK.framework`) produced by the Kotlin/Native compiler. There is no CocoaPods or SPM package in this repo; you link the framework manually.

**Step 1 — Build the framework**

From the repository root:

```bash
# Simulator (M1/M2 Macs)
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64

# Physical device
./gradlew :shared:linkDebugFrameworkIosArm64
```

Output directories:

- Simulator: `shared/build/bin/iosSimulatorArm64/debugFramework/`
- Device: `shared/build/bin/iosArm64/debugFramework/`

Each contains `SmartBookingSDK.framework`.

**Step 2 — Add framework to Xcode**

1. Open your `.xcodeproj` or `.xcworkspace`.
2. Select your app target → **General** → **Frameworks, Libraries, and Embedded Content**.
3. Click **+** → **Add Other…** → **Add Files…** and select `SmartBookingSDK.framework` from the path above (or leave it as a path dependency; see Step 3). Do **not** embed the framework as “Embed & Sign” for a static framework; **Do Not Embed** is typical.
4. Ensure the framework is linked: **Build Phases** → **Link Binary With Libraries** → `SmartBookingSDK.framework` (or use linker flags as below).

**Step 3 — Framework search path and linker flags**

In your target’s **Build Settings**:

- **Framework Search Paths** (e.g. `FRAMEWORK_SEARCH_PATHS`):
  - `$(PROJECT_DIR)/path/to/shared/build/bin/iosSimulatorArm64/debugFramework`
  - `$(PROJECT_DIR)/path/to/shared/build/bin/iosArm64/debugFramework`  
  (Adjust `path/to` so it points to the `shared` module from your Xcode project.)

- **Other Linker Flags** (`OTHER_LDFLAGS`):
  - `-framework SmartBookingSDK`

So Xcode can find the framework for both simulator and device when you switch destinations.

**Step 4 — Build the framework before compiling the app (recommended)**

Add a **Run Script** build phase before **Compile Sources**:

- **Shell:** `/bin/sh`
- **Script:**  
  (Replace `REPO` with the path to the repo root that contains `gradlew` and the `shared` module.)

```bash
REPO="${SRCROOT}/../.."
# Or: REPO="${PROJECT_DIR}/path/to/smrtBookingSDK"
cd "$REPO" 2>/dev/null || true
if [ -f ./gradlew ]; then
  if [ "${PLATFORM_NAME}" = "iphonesimulator" ]; then
    ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64 --no-daemon
  else
    ./gradlew :shared:linkDebugFrameworkIosArm64 --no-daemon
  fi
fi
```

This keeps the framework up to date when you build in Xcode. Optionally uncheck “Based on dependency analysis” so the script runs every time.

**Step 5 — Use the SDK in Swift**

```swift
import SmartBookingSDK

let sdk = SmartBookingSDK.companion.createDefault()
let parsed = sdk.parse(input: "Book a haircut for tomorrow at 4 PM")
// parsed.serviceType (enum: haircut, dental, ...)
// parsed.dateTime, parsed.instant, parsed.confidence
```

Kotlin default arguments are not always exposed to Swift; use `SmartBookingSDK.companion.createDefault()` to get an instance with default parser.

---

### Kotlin Multiplatform (KMP)

If your project is already a KMP project (or you are adding the SDK as the shared module):

**Step 1 — Include the shared module**

In `settings.gradle.kts`:

```kotlin
include(":shared")
// If shared lives in a submodule or another path, use that path.
```

**Step 2 — Dependencies from other KMP targets**

From your KMP source sets that need the SDK:

```kotlin
// In a multiplatform project that has commonMain and androidMain/iosMain
kotlin {
    androidTarget { ... }
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { ... }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
        }
        androidMain.dependencies {
            implementation(project(":shared"))
        }
    }
}
```

For **iOS**, you still need to **build the framework** and link it in Xcode as in the [iOS](#ios) section; KMP does not auto-embed the framework into the iOS app. The shared module is a dependency at compile time; the artifact you link in Xcode is the built framework.

**Step 3 — Optional: Publish shared as a library**

You can publish the `shared` module to Maven (or another repo) and depend on it with `implementation("co.smrtbooking:shared:1.0.0")` from Android. For iOS, you would typically still ship the framework (e.g. via a binary target or XCFramework) and document the same Xcode steps.

---

## End-to-end flow

A full booking flow typically looks like this:

```
  User input (e.g. "Book a haircut for tomorrow at 4 PM")
           │
           ▼
  ┌─────────────────────┐
  │ NaturalLanguageParser │  →  ParsedIntent (serviceType, dateTime, instant, confidence)
  └─────────────────────┘
           │
           ▼
  ┌─────────────────────┐
  │ AvailabilityEngine   │  →  Check SlotRepository for (start, end, serviceType)
  └─────────────────────┘
           │
           ▼
  ┌─────────────────────┐
  │ ConflictResolver     │  →  Compare with existing appointments (same user)
  └─────────────────────┘
           │
           ▼
  ┌─────────────────────┐
  │ AppointmentRepository│  →  save(Appointment)
  └─────────────────────┘
           │
           ▼
  ┌─────────────────────┐     ┌─────────────────────┐
  │ CalendarSync         │     │ ReminderScheduler    │
  │ (EventKit / Google)  │     │ (local notification) │
  └─────────────────────┘     └─────────────────────┘
```

1. **Parse** — `SmartBookingSDK.parse(input)` returns a `ParsedIntent` with `serviceType`, `dateTime`, `instant`, and `confidence`.
2. **Availability** — Your code (or `BookAppointmentUseCase`) calls `AvailabilityEngine.checkAvailability(start, end, serviceType)` or `isSlotAvailable(slot, serviceType)` using a `SlotRepository` (in-memory or remote).
3. **Conflict** — `ConflictResolver.hasConflict(slot, existingAppointments)` ensures no double-booking.
4. **Persist** — `AppointmentRepository.save(appointment)` (e.g. in-memory or Firestore).
5. **Calendar** — `CalendarSync.addEvent(appointment)` (platform implementation).
6. **Reminder** — `ReminderScheduler.scheduleReminder(appointment, triggerAt)` (platform implementation).

The demo apps use **parse** immediately in the UI; persistence and calendar/reminder are wired in the app (e.g. Firebase in Swift on iOS, Firebase in Kotlin on Android).

---

## API usage

### Parsing only

```kotlin
val sdk = SmartBookingSDK()
val parsed = sdk.parse("Book a haircut for tomorrow at 4 PM")

// parsed.serviceType: ServiceType (HAIRCUT, DENTAL, APPOINTMENT, OTHER, ...)
// parsed.dateTime: LocalDateTime?
// parsed.instant: Instant?
// parsed.rawInput: String
// parsed.confidence: Float (0f..1f)
// parsed.hasDateTime: Boolean
```

### Service types

Recognized via phrase matching (longest match). Examples:

- **HAIRCUT** — "haircut", "hair cut", "hair"
- **DENTAL** — "dentist", "dental", "teeth"
- **MASSAGE** — "massage", "spa"
- **CONSULTATION** — "consultation", "consult"
- **FITNESS** — "fitness", "gym", "workout"
- **BEAUTY** — "beauty"
- **MEDICAL** — "medical", "doctor", "checkup"
- **APPOINTMENT** — "appointment", "appointments", "booking", "meeting"
- **OTHER** — unrecognized

### Full booking (with use case)

Construct `BookAppointmentUseCase` with your `AvailabilityEngine`, `AppointmentRepository`, `ConflictResolver`, `CalendarSync`, and `ReminderScheduler`, then:

```kotlin
val result = bookAppointmentUseCase.execute(
    parsed = parsedIntent,
    userId = "user_123",
    timezone = "America/New_York"
)
result.onSuccess { appointment -> /* ... */ }
     .onFailure { error -> /* ... */ }
```

The use case performs availability check, conflict check, save, calendar add, and reminder schedule in one call.

---

## Voice input (speech-to-text)

The SDK supports **speech-to-text** so users can speak a booking phrase (e.g. *"Book a haircut for tomorrow at 4 PM"*) instead of typing. You get back the transcribed string and then pass it to `parse()`.

### API

```kotlin
// commonMain
expect fun createVoiceInput(platformContext: Any?): VoiceInput

interface VoiceInput {
    fun startListening(onResult: (Result<String>) -> Unit)
    fun cancel()
}
```

- **createVoiceInput(platformContext)** — Pass platform context (e.g. Android `Context`). On Android this returns a working implementation; on iOS it returns a stub.
- **startListening(onResult)** — Start the microphone; when recognition finishes, `onResult` is called with `Result.success(transcribedText)` or `Result.failure(Throwable)`.
- **cancel()** — Stop listening and release the recognizer.

### Android

1. **Permission** — Request `RECORD_AUDIO` at runtime (e.g. `ActivityResultContracts.RequestPermission()`). If denied, voice input will fail with a permission error.

2. **Create and use** — Pass an Android `Context` (e.g. `LocalContext.current` or `applicationContext`):

   ```kotlin
   val voiceInput = createVoiceInput(context)
   voiceInput.startListening { result ->
       result.onSuccess { text ->
           // Use text in your UI (e.g. set input field) then parse:
           val parsed = sdk.parse(text)
       }
       result.onFailure { e -> /* show e.message */ }
   }
   ```

3. **Availability** — The Android implementation checks `SpeechRecognizer.isRecognitionAvailable(context)`. If the device has no recognizer (e.g. no Google app), it returns a failure.

4. **Locale** — The SDK uses `Locale.getDefault()` for recognition language. For a different language, you would need to extend or replace the Android actual (e.g. pass language in `RecognizerIntent.EXTRA_LANGUAGE`).

The demo app (`app/`) has a mic button that calls `createVoiceInput(applicationContext)`, requests `RECORD_AUDIO` if needed, then `startListening` and sets the returned text into the input field so the user can tap **Parse with SDK** or **Book appointment**.

### iOS

The SDK’s iOS actual is a **stub**: `createVoiceInput(...)` returns an implementation that always calls `onResult(Result.failure(UnsupportedOperationException("Voice input: add iOS SFSpeechRecognizer")))`.

To add speech-to-text on iOS in your app:

1. Use **Speech** framework: `SFSpeechRecognizer`, `SFSpeechAudioBufferRecognitionRequest` (or `SFSpeechURLRecognitionRequest`).
2. Request **microphone** and **speech recognition** usage (and `NSSpeechRecognitionUsageDescription` in Info.plist).
3. Start recognition and in the result handler set the transcribed string; then call `sdk.parse(input: text)` in Swift.

The SDK does not provide a Swift `VoiceInput` implementation; implement the flow in Swift and pass the resulting string to the SDK’s parser.

### Flow (voice → book)

1. User taps mic → **startListening**.
2. User speaks → platform recognizer returns **text**.
3. App sets text as input (or uses it directly) → **sdk.parse(text)** → `ParsedIntent`.
4. App shows parsed result and/or calls **BookAppointmentUseCase.execute(parsed, userId, timezone)**.

---

## Calendar integration

The SDK exposes a **CalendarSync** interface (add event, update, delete, get events). Platform code provides the actual implementation: **Google Calendar** on Android and **EventKit** on iOS. The SDK’s Android/iOS modules ship **stubs** by default; you can replace them with real implementations in your app.

### CalendarSync API

```kotlin
interface CalendarSync {
    suspend fun addEvent(appointment: Appointment): Result<Unit>
    suspend fun updateEvent(appointment: Appointment): Result<Unit>
    suspend fun deleteEvent(appointmentId: String): Result<Unit>
    suspend fun getEvents(fromEpochMs: Long, toEpochMs: Long): Result<List<Appointment>>
}
```

### Android — Google Calendar

1. **Add dependencies** (in the app or module that implements calendar):

   ```kotlin
   implementation("com.google.android.gms:play-services-auth:21.2.0")
   implementation("com.google.api-client:google-api-client-android:2.2.0")
   implementation("com.google.apis:google-api-services-calendar:v3-rev20220715-2.0.0")
   ```

2. **Request Google Sign-In with Calendar scope** (e.g. in your UI):

   ```kotlin
   val scope = "https://www.googleapis.com/auth/calendar"
   val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
       .requestEmail()
       .requestScopes(Scope(scope))
       .build()
   val signInIntent = GoogleSignIn.getClient(context, options).signInIntent
   // Launch signInIntent; after success, user can create events.
   ```

3. **Implement CalendarSync** in your app (not in the SDK). Use `GoogleAccountCredential` and the Calendar API to create/update/delete/list events. Map `Appointment` to Calendar API event (title, start/end date-time). Pass this implementation into `BookAppointmentUseCase(..., calendarSync = yourCalendarSync, ...)`.

4. **When sync is called** — See [How to call sync](#how-to-call-sync): `addEvent` runs automatically when a booking succeeds via `BookAppointmentUseCase`; call `getEvents(from, to)` when you want to load and show upcoming events (e.g. “Load events from Google Calendar”).

The demo app (`app/`) includes a placeholder `GoogleCalendarSync` and `GoogleSignInHelper`; replace the stub body with real Calendar API calls when you add the dependencies above.

### iOS — EventKit

The SDK’s iOS actual for calendar is a **stub** (no-op). The iOS app does not call into Kotlin for calendar; it writes to Firestore in Swift. To add calendar sync on iOS:

1. **Add EventKit** — Use `EventKit` and `EventKitUI`: request calendar access, get `EKEventStore`, create `EKEvent` with title and start/end from your appointment.

2. **After saving a booking** — When you write the appointment to Firestore (or after any successful book), in Swift add the same event to the user’s calendar with `EKEventStore.save(_:span:commit:)`.

3. **Loading events** — Use `EKEventStore` to fetch events in a date range and show them in your UI (the SDK does not provide an iOS implementation of `getEvents`; implement this in Swift if needed).

So on iOS: **Calendar = EventKit in Swift**, triggered after your app saves the booking (e.g. to Firestore). The SDK’s `BookAppointmentUseCase` is not used from the iOS app today; the app parses with the SDK and then persists + (optionally) calendar in Swift.

---

## Firebase setup

Firebase is used for **Authentication** (sign-in/sign-up) and **Firestore** (appointments backend). Setup is per platform.

### Android

1. **Create a Firebase project** at [Firebase Console](https://console.firebase.google.com/). Add an **Android app** with your package name (e.g. `co.smrtbooking.demo`). Download **google-services.json** and place it in your app module root (e.g. `app/google-services.json`).

2. **Apply the Google Services plugin** in the **root** `build.gradle.kts`:

   ```kotlin
   plugins {
       id("com.google.gms.google-services") version "4.4.2" apply false
   }
   ```

   And in the **app** `build.gradle.kts`:

   ```kotlin
   plugins {
       id("com.google.gms.google-services")
   }
   dependencies {
       implementation(project(":shared"))
       implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
       implementation("com.google.firebase:firebase-auth-ktx")
       implementation("com.google.firebase:firebase-firestore-ktx")
   }
   ```

3. **Enable Auth** — In Firebase Console → **Authentication** → Sign-in method → enable **Email/Password**.

4. **Enable Firestore** — Firebase Console → **Firestore Database** → Create database (start in test mode or set rules). The SDK and demo use collection name **`appointments`** (see [Backend](#backend-firestore--custom)).

5. **Use the SDK’s auth** — On Android, the shared module provides `createAuthRepository()` (actual = Firebase Auth). In your app:

   ```kotlin
   val authRepository = createAuthRepository()
   authRepository.signInWithEmailAndPassword(email, password)
   authRepository.signUpWithEmailAndPassword(email, password)
   authRepository.signOut()
   val user = authRepository.currentUser()  // AuthUser(uid, email)
   ```

   Use `user.uid` when saving appointments and when calling `BookAppointmentUseCase.execute(..., userId = user.uid, ...)`.

### iOS

1. **Same Firebase project** — In Firebase Console, add an **iOS app** with bundle ID (e.g. `co.smrtbooking.demo.ios`). Download **GoogleService-Info.plist**.

2. **Add the plist** — Drag `GoogleService-Info.plist` into your Xcode project (e.g. into the app target group) and ensure it is included in the app target (Copy Bundle Resources).

3. **Add Firebase via SPM** — File → Add Package Dependencies → `https://github.com/firebase/firebase-ios-sdk`. Add **FirebaseAuth**, **FirebaseFirestore**, **FirebaseCore**.

4. **Configure at launch** — In your app entry (e.g. `@main` or `AppDelegate`), call `FirebaseApp.configure()` once, preferably only if the plist is present in the bundle.

5. **Auth in Swift** — Use Firebase Auth directly in Swift (`Auth.auth().signIn(withEmail:password:...)`, `Auth.auth().currentUser`). The SDK’s iOS auth is a stub; the demo app uses Firebase Auth from Swift.

6. **Firestore in Swift** — Use `Firestore.firestore()` to write/read the **`appointments`** collection with the same document shape as Android (see [Backend](#backend-firestore--custom)). The iOS demo writes appointments in Swift after parsing with the SDK.

---

## Backend (Firestore & custom)

### Firestore as backend

The SDK’s **FirestoreAppointmentRepository** (Android) and the demo apps use Firestore as the appointments backend.

- **Collection name:** `appointments` (configurable in `FirestoreAppointmentRepository(collectionName = "appointments")`).
- **Document ID:** Appointment `id` (e.g. generated UUID or `apt_<epochMs>`).
- **Document fields:**

  | Field | Type | Description |
  |-------|------|-------------|
  | `id` | String | Appointment ID |
  | `serviceType` | String | Enum name (e.g. `HAIRCUT`, `APPOINTMENT`) |
  | `startEpochMs` | Number | Start time (epoch milliseconds) |
  | `endEpochMs` | Number | End time (epoch milliseconds) |
  | `title` | String | e.g. "HAIRCUT appointment" |
  | `userId` | String | Firebase Auth UID |
  | `timezone` | String | e.g. "America/New_York" |
  | `reminderMinutesBefore` | Number | e.g. 60 |
  | `metadata` | Map&lt;String, String&gt; | Optional key-value |

**Security rules (example):** Restrict read/write by `request.auth != null` and optionally by `resource.data.userId == request.auth.uid` for user-specific documents.

### Custom backend

To use your own REST API or another backend instead of Firestore:

1. **AppointmentRepository** — Implement the interface in your app (or a separate module) and call your API in `save`, `getByUserId`, `getById`, `delete`. Pass this implementation into `BookAppointmentUseCase(..., appointmentRepository = yourRepo, ...)`.

2. **SlotRepository** — If you use `AvailabilityEngine` or `BookAppointmentUseCase`, implement `SlotRepository` (e.g. `getAvailableSlots`, `isSlotAvailable`) with calls to your backend. Pass it into `AvailabilityEngine(slotRepository)` and then into the use case.

3. **Auth** — Auth stays platform-specific (Firebase or your own login). Use the returned user ID as `userId` when saving appointments and when calling the use case.

---

## How to call sync

Sync here means: **persisting the appointment** (backend), **adding it to the device calendar**, and **scheduling a reminder**. The SDK does not run a background “sync job”; sync is triggered when you book.

### Automatic sync on book (Android / full KMP flow)

When you use **BookAppointmentUseCase** with a real **CalendarSync** and **ReminderScheduler**:

1. You call:  
   `bookAppointmentUseCase.execute(parsed, userId, timezone)`
2. The use case, in order:  
   - Checks availability → resolves conflicts → **saves** via `AppointmentRepository.save(appointment)` (e.g. Firestore).  
   - Then calls **`calendarSync.addEvent(saved)`** (sync to Google Calendar or EventKit if you implemented it).  
   - Then calls **`reminderScheduler.scheduleReminder(saved, triggerAt)`** (e.g. 1 hour before).

So **one book call** triggers: backend save → calendar add → reminder. No separate “sync” API; sync is part of the same flow.

**Android example (demo style):**

```kotlin
val bookUseCase = BookAppointmentUseCase(
    availabilityEngine = availabilityEngine,
    appointmentRepository = FirestoreAppointmentRepository(FirebaseFirestore.getInstance()),
    conflictResolver = ConflictResolver(),
    calendarSync = yourCalendarSync,  // Your Google Calendar implementation
    reminderScheduler = createReminderScheduler()
)
// After user taps "Book appointment":
viewModelScope.launch {
    val parsed = sdk.parse(input)
    bookUseCase.execute(parsed, user.uid, parsed.timezone ?: "UTC")
        .onSuccess { /* "Booked! Saved to Firestore and Google Calendar." */ }
        .onFailure { /* show error */ }
}
```

### Manual “load events” (pull from calendar)

To **show** upcoming events (e.g. “Load events from Google Calendar”):

- Call **`calendarSync.getEvents(fromEpochMs, toEpochMs)`** with a time range (e.g. now → 7 days).  
- Use the returned `List<Appointment>` (or map to your UI model) to display events.

This does not write to the backend; it only reads from the calendar implementation (Google Calendar or EventKit) if you implemented `getEvents` to do so.

### iOS (current demo)

The iOS demo does **not** use `BookAppointmentUseCase`. It:

1. Parses with the SDK: `sdk.parse(input)`.
2. Writes directly to Firestore in Swift with the same document shape.
3. Does **not** call the SDK for calendar or reminders.

To add **calendar sync on iOS**: after a successful Firestore write, in Swift add an event to the user’s calendar via EventKit (see [Calendar integration — iOS](#ios--eventkit)). To add **reminders**, use UserNotifications in Swift after saving.

### Summary

| Action | How to call |
|--------|-------------|
| **Save + calendar + reminder in one go** | Use `BookAppointmentUseCase.execute(...)` with real `CalendarSync` and `ReminderScheduler` (Android / KMP). |
| **Only save to backend** | Use `AppointmentRepository.save(appointment)` (e.g. Firestore or your custom repo). |
| **Add to calendar after save** | Call `calendarSync.addEvent(appointment)` after you have the saved appointment (or rely on the use case). |
| **Load events from calendar** | Call `calendarSync.getEvents(fromEpochMs, toEpochMs)`. |
| **iOS: save + calendar** | Save to Firestore in Swift, then add event with EventKit in Swift. |

---

## Demo applications

- **Android:** `app/` — Compose UI, Firebase Auth + Firestore, uses `implementation(project(":shared"))`. Run with a real or emulator device; add `google-services.json` for Firebase.
- **iOS:** `iosApp/SmartBookingDemo.xcodeproj` — SwiftUI, Firebase (SPM), links `SmartBookingSDK.framework` from `shared/build/bin/iosSimulatorArm64/debugFramework` (simulator) or `iosArm64/debugFramework` (device). See `iosApp/README.md` for Firebase setup and run instructions.

---

## Building the SDK

From the repository root:

```bash
# All Android + shared
./gradlew build

# iOS simulator framework only
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64

# iOS device framework only
./gradlew :shared:linkDebugFrameworkIosArm64

# Clean
./gradlew clean
```

The first Xcode build of the iOS demo can run a script that invokes `linkDebugFrameworkIosSimulatorArm64` or `linkDebugFrameworkIosArm64` so the framework is built automatically.

---

## Testing

```bash
# Unit tests (shared + Android)
./gradlew :shared:testDebugUnitTest
```

Tests cover the natural language parser, conflict resolver, in-memory repositories, and the SDK facade. Some test targets may require fixing unrelated compile errors in other test files (e.g. `AvailabilityEngineTest`) before the full suite passes.

---

## Versioning & license

- **Group:** `co.smrtbooking`
- **Version:** `1.0.0` (see `build.gradle.kts` or root `allprojects`).
- **License:** MIT.

---

For a short iOS-only setup, see **iosApp/README.md**. For Android app setup and Firebase, see the **app** module and the Android section above.
