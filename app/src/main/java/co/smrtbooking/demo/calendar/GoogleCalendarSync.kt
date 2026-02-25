package co.smrtbooking.demo.calendar

import android.content.Context
import co.smrtbooking.sdk.calendar.CalendarSync
import co.smrtbooking.sdk.domain.entity.Appointment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Placeholder for real Google Calendar API integration.
 * Replace with full implementation using GoogleAccountCredential + Calendar API when the
 * correct dependency (e.g. google-api-client-android with auth extensions) is added.
 */
class GoogleCalendarSync(private val context: Context) : CalendarSync {

    override suspend fun addEvent(appointment: Appointment): Result<Unit> = withContext(Dispatchers.IO) {
        Result.success(Unit)
    }

    override suspend fun updateEvent(appointment: Appointment): Result<Unit> = withContext(Dispatchers.IO) {
        Result.success(Unit)
    }

    override suspend fun deleteEvent(appointmentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        Result.success(Unit)
    }

    override suspend fun getEvents(fromEpochMs: Long, toEpochMs: Long): Result<List<Appointment>> = withContext(Dispatchers.IO) {
        Result.success(emptyList())
    }
}
