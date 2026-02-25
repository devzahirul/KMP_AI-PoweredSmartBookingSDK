package co.smrtbooking.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import co.smrtbooking.demo.ui.LoginScreen
import co.smrtbooking.demo.ui.MainScreen
import co.smrtbooking.demo.ui.theme.SmartBookingTheme
import co.smrtbooking.sdk.platform.createAuthRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val authRepository by lazy { createAuthRepository() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartBookingTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val user = authRepository.currentUser()
                    if (user == null) {
                        LoginScreen(onLoggedIn = { recreate() })
                    } else {
                        MainScreen(
                            user = user,
                            onSignOut = {
                                lifecycleScope.launch {
                                    authRepository.signOut()
                                    recreate()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
