package co.smrtbooking.demo.ui

import android.app.Activity
import android.content.pm.PackageManager
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import co.smrtbooking.sdk.SmartBookingSDK
import co.smrtbooking.sdk.availability.AvailabilityEngine
import co.smrtbooking.sdk.conflict.ConflictResolver
import co.smrtbooking.sdk.data.repository.FirestoreAppointmentRepository
import co.smrtbooking.sdk.domain.repository.AppointmentRepository
import co.smrtbooking.sdk.domain.repository.AuthUser
import co.smrtbooking.sdk.domain.usecase.BookAppointmentUseCase
import co.smrtbooking.sdk.platform.createReminderScheduler
import co.smrtbooking.sdk.platform.createVoiceInput
import co.smrtbooking.demo.DemoSlotRepository
import co.smrtbooking.demo.calendar.GoogleCalendarSync
import co.smrtbooking.demo.calendar.GoogleSignInHelper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MainScreen(
    user: AuthUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val applicationContext = context.applicationContext

    var input by remember { mutableStateOf("Book a haircut for tomorrow at 4 PM") }
    var resultText by remember { mutableStateOf("") }
    var bookingMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var calendarEvents by remember { mutableStateOf<List<String>>(emptyList()) }
    var calendarLoading by remember { mutableStateOf(false) }
    var calendarError by remember { mutableStateOf<String?>(null) }
    var voiceListening by remember { mutableStateOf(false) }

    val sdk = remember { SmartBookingSDK() }
    val voiceInput = remember { createVoiceInput(context) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceListening = true
            voiceInput.startListening { result ->
                voiceListening = false
                result.onSuccess { text -> input = text }
                result.onFailure { e -> bookingMessage = "Voice: ${e.message}" }
            }
        } else {
            bookingMessage = "Microphone permission needed for voice"
        }
    }
    val calendarSync = remember { GoogleCalendarSync(applicationContext) }
    val bookUseCase = remember {
        val slotRepo = DemoSlotRepository()
        val appointmentRepo: AppointmentRepository = FirestoreAppointmentRepository(FirebaseFirestore.getInstance())
        val availabilityEngine = AvailabilityEngine(slotRepo)
        BookAppointmentUseCase(
            availabilityEngine = availabilityEngine,
            appointmentRepository = appointmentRepo,
            conflictResolver = ConflictResolver(),
            calendarSync = calendarSync,
            reminderScheduler = createReminderScheduler()
        )
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            calendarError = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Signed in as ${user.email ?: user.uid}", style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("Sign Out")
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Google Calendar section
        Text("Google Calendar", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (GoogleSignInHelper.isCalendarConnected(context)) {
            Text("Calendar connected. Booked events will sync to your Google Calendar.", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = {
                    calendarLoading = true
                    calendarError = null
                    calendarEvents = emptyList()
                    CoroutineScope(Dispatchers.Main).launch {
                        val from = System.currentTimeMillis()
                        val to = from + 7 * 24 * 60 * 60 * 1000L
                        val res = withContext(Dispatchers.IO) { calendarSync.getEvents(from, to) }
                        calendarLoading = false
                        res.fold(
                            onSuccess = { list ->
                                calendarEvents = list.map { "${it.title} — ${it.start}" }
                            },
                            onFailure = { e -> calendarError = e.message }
                        )
                    }
                }
            ) {
                Text("Load events from Google Calendar")
            }
        } else {
            Text("Connect to sync bookings with Google Calendar.", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    (context as? Activity)?.let { activity ->
                        googleSignInLauncher.launch(GoogleSignInHelper.getSignInIntent(activity))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Connect Google Calendar")
            }
        }
        if (calendarLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
        }
        calendarError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (calendarEvents.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Upcoming (next 7 days):", style = MaterialTheme.typography.labelMedium)
                    calendarEvents.forEach { line ->
                        Text(line, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("e.g. Book a haircut for tomorrow at 4 PM") },
                modifier = Modifier.weight(1f),
                minLines = 2
            )
            FilledIconButton(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        voiceListening = true
                        voiceInput.startListening { result ->
                            voiceListening = false
                            result.onSuccess { text -> input = text }
                            result.onFailure { e -> bookingMessage = "Voice: ${e.message}" }
                        }
                    }
                },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice input")
            }
        }
        if (voiceListening) {
            Text("Listening...", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val parsed = sdk.parse(input)
                resultText = buildString {
                    appendLine("Service: ${parsed.serviceType}")
                    appendLine("Date/Time: ${parsed.dateTime ?: "—"}")
                    appendLine("Instant: ${parsed.instant ?: "—"}")
                    appendLine("Confidence: ${parsed.confidence}")
                    appendLine("Timezone: ${parsed.timezone ?: "—"}")
                }
                bookingMessage = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Parse with SDK")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                val parsed = sdk.parse(input)
                if (parsed.instant == null) {
                    bookingMessage = "No date/time in the phrase. Try e.g. 'tomorrow at 4 PM'."
                    return@Button
                }
                loading = true
                bookingMessage = null
                CoroutineScope(Dispatchers.Main).launch {
                    val res = withContext(Dispatchers.IO) {
                        bookUseCase.execute(parsed, user.uid, parsed.timezone ?: "UTC")
                    }
                    loading = false
                    res.fold(
                        onSuccess = {
                            bookingMessage = "Booked! Saved to Firestore and Google Calendar."
                        },
                        onFailure = { e -> bookingMessage = "Error: ${e.message}" }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text("Book appointment")
        }
        if (loading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        bookingMessage?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(msg, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Parsed result:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = resultText.ifEmpty { "—" },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
