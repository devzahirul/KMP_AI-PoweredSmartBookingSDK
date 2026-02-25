package co.smrtbooking.demo.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import co.smrtbooking.demo.DemoSlotRepository
import co.smrtbooking.demo.calendar.GoogleCalendarSync
import co.smrtbooking.demo.calendar.GoogleSignInHelper
import co.smrtbooking.sdk.SmartBookingSDK
import co.smrtbooking.sdk.availability.AvailabilityEngine
import co.smrtbooking.sdk.conflict.ConflictResolver
import co.smrtbooking.sdk.data.repository.FirestoreAppointmentRepository
import co.smrtbooking.sdk.domain.repository.AppointmentRepository
import co.smrtbooking.sdk.domain.repository.AuthUser
import co.smrtbooking.sdk.domain.usecase.BookAppointmentUseCase
import co.smrtbooking.sdk.platform.createReminderScheduler
import co.smrtbooking.sdk.platform.createVoiceInput
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    user: AuthUser,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val applicationContext = context.applicationContext

    var input by remember { mutableStateOf("") }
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmrtBooking") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            
            // Welcome Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Welcome back,", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(user.email ?: "User", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            // Smart Assistant Card
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Smart Assistant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Describe your appointment in natural language. We'll handle the rest.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("e.g. Haircut tomorrow at 4 PM") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = {
                            IconButton(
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
                                }
                            ) {
                                val tint = if (voiceListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                Icon(Icons.Default.Mic, contentDescription = "Voice input", tint = tint)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        minLines = 2
                    )
                    
                    if (voiceListening) {
                        Text("Listening...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp, start = 8.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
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
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Analyze")
                        }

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
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !loading && input.isNotBlank()
                        ) {
                            if (loading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Text("Book Now")
                            }
                        }
                    }

                    if (bookingMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            color = if (bookingMessage!!.startsWith("Error") || bookingMessage!!.contains("No date")) 
                                MaterialTheme.colorScheme.errorContainer 
                            else 
                                MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = bookingMessage!!,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (bookingMessage!!.startsWith("Error") || bookingMessage!!.contains("No date")) 
                                    MaterialTheme.colorScheme.onErrorContainer 
                                else 
                                    MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Output Card (Parse Result)
            if (resultText.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                        Text("AI Interpretation", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = resultText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }
            }

            // Google Calendar Card
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Google Calendar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (GoogleSignInHelper.isCalendarConnected(context)) {
                        Text("Connected & Syncing", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF388E3C), fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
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
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (calendarLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Text("View Upcoming Events")
                            }
                        }
                    } else {
                        Text("Not connected. Link your account to sync bookings automatically.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                (context as? Activity)?.let { activity ->
                                    googleSignInLauncher.launch(GoogleSignInHelper.getSignInIntent(activity))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Connect Google Calendar")
                        }
                    }

                    if (calendarError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(calendarError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    if (calendarEvents.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Upcoming (7 days):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            calendarEvents.forEach { line ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.primary))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(line, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
