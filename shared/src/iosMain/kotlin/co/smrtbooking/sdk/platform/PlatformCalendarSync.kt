package co.smrtbooking.sdk.platform

import co.smrtbooking.sdk.calendar.CalendarSync
import co.smrtbooking.sdk.domain.entity.Appointment

actual fun createCalendarSync(): CalendarSync = EventKitCalendarSyncStub()

private class EventKitCalendarSyncStub : CalendarSync {
    override suspend fun addEvent(appointment: Appointment): Result<Unit> = Result.success(Unit)
    override suspend fun updateEvent(appointment: Appointment): Result<Unit> = Result.success(Unit)
    override suspend fun deleteEvent(appointmentId: String): Result<Unit> = Result.success(Unit)
    override suspend fun getEvents(fromEpochMs: Long, toEpochMs: Long): Result<List<Appointment>> =
        Result.success(emptyList())
}
