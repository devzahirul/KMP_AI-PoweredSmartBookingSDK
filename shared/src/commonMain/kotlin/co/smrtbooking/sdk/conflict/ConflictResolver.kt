package co.smrtbooking.sdk.conflict

import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.domain.entity.TimeSlot
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Prevents double-booking and handles timezone conversions for appointments.
 */
class ConflictResolver(private val defaultTimeZone: TimeZone = TimeZone.UTC) {

    /**
     * Returns true if the proposed slot overlaps with any existing appointment.
     */
    fun hasConflict(proposed: TimeSlot, existing: List<Appointment>): Boolean =
        existing.any { appointment ->
            overlaps(
                proposed.start.toEpochMilliseconds(),
                proposed.end.toEpochMilliseconds(),
                appointment.start.toEpochMilliseconds(),
                appointment.end.toEpochMilliseconds()
            )
        }

    /**
     * Converts instant to local date-time string in the given timezone.
     */
    fun toLocalDateTimeString(instant: Instant, timeZone: TimeZone = defaultTimeZone): String =
        instant.toLocalDateTime(timeZone).toString()

    /**
     * Filters existing appointments to those that overlap with the given slot.
     */
    fun findConflicting(proposed: TimeSlot, existing: List<Appointment>): List<Appointment> =
        existing.filter { appointment ->
            overlaps(
                proposed.start.toEpochMilliseconds(),
                proposed.end.toEpochMilliseconds(),
                appointment.start.toEpochMilliseconds(),
                appointment.end.toEpochMilliseconds()
            )
        }

    private fun overlaps(
        start1: Long,
        end1: Long,
        start2: Long,
        end2: Long
    ): Boolean = start1 < end2 && end1 > start2
}
