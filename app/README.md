# Smart Booking Demo (Android)

**Package name:** `co.smrtbooking.demo`

This app uses the SmartBooking SDK (`:shared`). Replace `app/google-services.json` with your Firebase project file from the Firebase Console.

## Run

1. Put your `google-services.json` in the `app/` folder (same level as `build.gradle.kts`).
2. Sync Gradle and run the `app` configuration on a device or emulator.

## Google Calendar (read + write)

The app can **read events from** and **write events to** your Google Calendar.

1. **Enable the API:** In [Google Cloud Console](https://console.cloud.google.com) → your project (same as Firebase) → **APIs & Services** → **Enable APIs** → enable **Google Calendar API**.
2. **OAuth client:** Use your existing Android OAuth 2.0 Client ID (from Firebase). Ensure the SHA-1 of your debug/release keystore is added in Firebase Project settings → Your apps → Android app → Add fingerprint.
3. In the app, tap **Connect Google Calendar**, sign in with Google, and grant calendar access. After that, **Book appointment** will add events to your primary calendar, and **Load events from Google Calendar** will show the next 7 days.
