package co.smrtbooking.sdk.domain.entity

import kotlinx.datetime.Instant

/**
 * A confirmed or requested appointment.
 */
data class Appointment(
    val id: String,
    val serviceType: ServiceType,
    val start: Instant,
    val end: Instant,
    val title: String,
    val userId: String,
    val timezone: String,
    val reminderMinutesBefore: Int = 60,
    val metadata: Map<String, String> = emptyMap()
)
