package co.smrtbooking.sdk.domain.entity

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime

/**
 * Result of parsing natural language booking input.
 */
data class ParsedIntent(
    val serviceType: ServiceType,
    val dateTime: LocalDateTime?,
    val instant: Instant?,
    val rawInput: String,
    val confidence: Float = 1f,
    val timezone: String? = null
) {
    val hasDateTime: Boolean get() = dateTime != null || instant != null
}
