package co.smrtbooking.demo.calendar

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.api.services.calendar.CalendarScopes

object GoogleSignInHelper {

    private const val CALENDAR_SCOPE = "https://www.googleapis.com/auth/calendar"

    fun getSignInIntent(context: Context): Intent {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(com.google.android.gms.common.api.Scope(CALENDAR_SCOPE))
            .build()
        return GoogleSignIn.getClient(context, options).signInIntent
    }

    fun isCalendarConnected(context: Context): Boolean =
        GoogleSignIn.getLastSignedInAccount(context) != null
}
