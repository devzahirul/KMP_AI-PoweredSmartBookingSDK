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
        return availabilityEngine.isSlotAvailable(slot, parsed.serviceType)
            .flatMap { available ->
                if (!available) Result.failure(IllegalStateException("Slot not available"))
                else appointmentRepository.getByUserId(userId).flatMap { existing ->
                    if (conflictResolver.hasConflict(slot, existing))
                        Result.failure(IllegalStateException("Double-booking conflict"))
                    else {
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
                        appointmentRepository.save(appointment).map { saved ->
                            calendarSync.addEvent(saved)
                            val triggerAt = Instant.fromEpochMilliseconds(
                                saved.start.toEpochMilliseconds() - 60 * 60 * 1000
                            )
                            reminderScheduler.scheduleReminder(saved, triggerAt)
                            saved
                        }
                    }
                }
            }
    }
}
