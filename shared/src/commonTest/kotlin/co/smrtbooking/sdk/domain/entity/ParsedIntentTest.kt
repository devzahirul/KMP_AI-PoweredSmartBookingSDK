package co.smrtbooking.sdk.domain.entity

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ParsedIntentTest {

    @Test
    fun hasDateTime_whenDateTimeSet_returnsTrue() {
        val intent = ParsedIntent(
            serviceType = ServiceType.HAIRCUT,
            dateTime = kotlinx.datetime.LocalDateTime(2025, 1, 1, 12, 0, 0, 0),
            instant = kotlinx.datetime.Instant.fromEpochMilliseconds(0),
            rawInput = "test"
        )
        assertTrue(intent.hasDateTime)
    }

    @Test
    fun hasDateTime_whenBothNull_returnsFalse() {
        val intent = ParsedIntent(
            serviceType = ServiceType.OTHER,
            dateTime = null,
            instant = null,
            rawInput = "test"
        )
        assertFalse(intent.hasDateTime)
    }
}
