# KMP_AI-PoweredSmartBookingSDK

A **Kotlin Multiplatform** SDK that handles appointment logic via **Natural Language**. Parse phrases like *"Book a haircut for tomorrow at 4 PM"*, check availability, resolve conflicts, sync with Apple/Google calendars, and schedule reminders.

## Features

- **Natural Language Parser** – Extract `date`, `time`, and `service_type` from raw string input (e.g. *"Book a haircut for tomorrow at 4 PM"*).
- **Availability Engine** – Check slot availability against a local or remote data source.
- **Calendar Sync** – Integration with **Apple EventKit** (iOS) and **Google Calendar API** (Android) for two-way sync.
- **Conflict Resolution** – Prevent double-booking and handle timezone conversions.
- **Automated Reminders** – Local notification system to trigger alerts (e.g. 1 hour before the appointment).
- **Firebase** – Login (Auth) and store (Firestore) with platform-specific implementations.

## Architecture

- **Clean architecture**: domain entities, repositories, use cases; data layer with in-memory and Firebase implementations.
- **Modular**: parser, availability, conflict, calendar, and reminder modules with expect/actual for platform code.
- **TDD**: Unit tests for parser, conflict resolver, availability engine, and repositories.

## Setup

### Prerequisites

- JDK 17+
- Android SDK (for Android)
- Xcode (for iOS)

To generate the Gradle wrapper (if not present): `gradle wrapper --gradle-version 8.9`

### Gradle (KMP)

1. Include the `shared` module in your project.
2. On **Android**: add Firebase (Auth + Firestore) and use `createAuthRepository()`, `FirestoreAppointmentRepository`, and platform calendar/reminder implementations.
3. On **iOS**: link the `SmartBookingSDK` framework; implement or replace EventKit/reminder stubs as needed.

### Usage example

```kotlin
val sdk = SmartBookingSDK()
val parsed = sdk.parse("Book a haircut for tomorrow at 4 PM")
// parsed.serviceType == HAIRCUT, parsed.instant != null
```

## Tech stack

- **Kotlin** 2.0, **Kotlin Multiplatform**
- **kotlinx-datetime** for dates/times and timezones
- **kotlinx-coroutines** for concurrency
- **Firebase Auth** & **Firestore** (Android; iOS stubbed)
- **JUnit 5** / **Kotest** for tests

## CI/CD

- **GitHub Actions** workflow on `main` and `develop`: build (Android + iOS), run unit tests, optional lint.

## License

MIT
