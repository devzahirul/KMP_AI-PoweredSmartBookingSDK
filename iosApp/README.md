# SmartBooking iOS Demo

iOS demo app that uses the **SmartBookingSDK** (Kotlin Multiplatform) and **Firebase** (Auth + Firestore).

## Requirements

- Xcode 15+
- macOS with Apple Silicon or Intel
- JDK 17+ (for building the framework via Gradle)

## Firebase setup (for real sign-in and Firestore)

1. In [Firebase Console](https://console.firebase.google.com/), use the **same project** as the Android app (or create one).
2. Add an **iOS app** with bundle ID: `co.smrtbooking.demo.ios`.
3. Download **GoogleService-Info.plist**.
4. In Xcode: drag `GoogleService-Info.plist` into the **SmartBookingDemo** group and check **Copy items if needed** and the **SmartBookingDemo** target.
5. In Firebase Console, enable **Authentication** > Sign-in method > **Email/Password**.
6. Create a **Firestore Database** (same as Android); the app writes to the `appointments` collection.

Without this plist, the app still runs: use **Skip (demo)** to try the parser and booking UI; Sign In/Up and Firestore save will only work after you add the plist.

## Build and run

1. **Open the project**
   - Open `iosApp/SmartBookingDemo.xcodeproj` in Xcode.

2. **Build the SDK framework**
   - The first Xcode build runs a script that builds the Kotlin framework (or run `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64` from the repo root).

3. **Select destination**
   - In Xcode, pick an iOS Simulator (e.g. **iPhone 16**). Or: `cd iosApp && ./run-simulator.sh -destination 'platform=iOS Simulator,name=iPhone 16,OS=18.4'`

4. **Run**
   - Press Run (⌘R). The app builds and launches.

## App behavior

- **Login**: **Sign In** / **Sign Up** use **Firebase Auth** (email/password). **Skip (demo)** continues without an account.
- **Parse**: Enter a phrase (e.g. “Book a haircut for tomorrow at 4 PM”) and tap **Parse with SDK** to see the parsed intent (service type, date/time, confidence).
- **Book**: **Book appointment** saves to **Firestore** in the `appointments` collection (same shape as the Android app: id, serviceType, startEpochMs, endEpochMs, title, userId, timezone, reminderMinutesBefore, metadata).

## Project layout

- `SmartBookingDemo/` – SwiftUI app (App, ContentView, LoginView, MainView); Firebase (Auth, Firestore) via Swift Package.
- Framework: `shared/build/bin/iosSimulatorArm64/debugFramework` (simulator) or `iosArm64/debugFramework` (device).

## SDK usage in Swift

- `import SmartBookingSDK`
- Parser: `SmartBookingSDK.companion.createDefault().parse(input: "Book a haircut for tomorrow at 4 PM")`
- Auth and persistence are handled in the app with Firebase (not the SDK’s iOS stub).

If Xcode reports missing symbols, rebuild the framework for the active destination and clean the build folder.
