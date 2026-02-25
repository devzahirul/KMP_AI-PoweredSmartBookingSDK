package co.smrtbooking.sdk.platform

import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.reminder.ReminderScheduler
import kotlinx.datetime.Instant

actual fun createReminderScheduler(): ReminderScheduler = LocalNotificationReminderSchedulerStub()

private class LocalNotificationReminderSchedulerStub : ReminderScheduler {
    override suspend fun scheduleReminder(appointment: Appointment, triggerAt: Instant): Result<Unit> =
        Result.success(Unit)
    override suspend fun cancelReminder(appointmentId: String): Result<Unit> = Result.success(Unit)
}
