package co.smrtbooking.sdk.calendar

import co.smrtbooking.sdk.domain.entity.Appointment

/**
 * Expect/actual for two-way calendar sync: Apple EventKit (iOS) and Google Calendar (Android).
 */
interface CalendarSync {
    suspend fun addEvent(appointment: Appointment): Result<Unit>
    suspend fun updateEvent(appointment: Appointment): Result<Unit>
    suspend fun deleteEvent(appointmentId: String): Result<Unit>
    suspend fun getEvents(fromEpochMs: Long, toEpochMs: Long): Result<List<Appointment>>
}
