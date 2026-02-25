package co.smrtbooking.sdk.reminder

import co.smrtbooking.sdk.domain.entity.Appointment
import kotlinx.datetime.Instant

/**
 * Expect/actual for local notifications (e.g. 1 hour before appointment).
 */
interface ReminderScheduler {
    suspend fun scheduleReminder(
        appointment: Appointment,
        triggerAt: Instant
    ): Result<Unit>

    suspend fun cancelReminder(appointmentId: String): Result<Unit>
}
