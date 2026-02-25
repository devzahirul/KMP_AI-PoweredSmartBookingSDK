package co.smrtbooking.sdk.domain.usecase

import co.smrtbooking.sdk.availability.AvailabilityEngine
import co.smrtbooking.sdk.calendar.CalendarSync
import co.smrtbooking.sdk.conflict.ConflictResolver
import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.domain.entity.ParsedIntent
import co.smrtbooking.sdk.domain.entity.TimeSlot
import co.smrtbooking.sdk.domain.repository.AppointmentRepository
import co.smrtbooking.sdk.reminder.ReminderScheduler
import kotlinx.datetime.Instant

/**
 * Orchestrates: parse intent -> check availability -> resolve conflicts -> book -> calendar + reminder.
 */
class BookAppointmentUseCase(
    private val availabilityEngine: AvailabilityEngine,
    private val appointmentRepository: AppointmentRepository,
    private val conflictResolver: ConflictResolver,
    private val calendarSync: CalendarSync,
    private val reminderScheduler: ReminderScheduler
) {

    suspend fun execute(
        parsed: ParsedIntent,
        userId: String,
        timezone: String
    ): Result<Appointment> {
        val instant = parsed.instant ?: return Result.failure(IllegalArgumentException("No date/time in parsed intent"))
        val slot = TimeSlot(
            start = instant,
            end = Instant.fromEpochMilliseconds(instant.toEpochMilliseconds() + 3600 * 1000)
        )
        val availableResult = availabilityEngine.isSlotAvailable(slot, parsed.serviceType)
        val available = availableResult.getOrElse { return Result.failure(it) }
        if (!available) return Result.failure(IllegalStateException("Slot not available"))
        val existingResult = appointmentRepository.getByUserId(userId)
        val existing = existingResult.getOrElse { return Result.failure(it) }
        if (conflictResolver.hasConflict(slot, existing)) return Result.failure(IllegalStateException("Double-booking conflict"))
        val appointment = Appointment(
            id = "apt_${instant.toEpochMilliseconds()}",
            serviceType = parsed.serviceType,
            start = slot.start,
            end = slot.end,
            title = "${parsed.serviceType.name} appointment",
            userId = userId,
            timezone = timezone,
            reminderMinutesBefore = 60
        )
        val saveResult = appointmentRepository.save(appointment)
        val saved = saveResult.getOrElse { return Result.failure(it) }
        calendarSync.addEvent(saved)
        val triggerAt = Instant.fromEpochMilliseconds(saved.start.toEpochMilliseconds() - 60 * 60 * 1000)
        reminderScheduler.scheduleReminder(saved, triggerAt)
        return Result.success(saved)
    }
}
