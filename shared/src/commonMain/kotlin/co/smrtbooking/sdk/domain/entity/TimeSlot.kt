package co.smrtbooking.sdk.domain.entity

import kotlinx.datetime.Instant

/**
 * A bookable time slot.
 */
data class TimeSlot(
    val start: Instant,
    val end: Instant,
    val available: Boolean = true,
    val slotId: String? = null
)
