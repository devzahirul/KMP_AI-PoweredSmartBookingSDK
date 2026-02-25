package co.smrtbooking.sdk.conflict

import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConflictResolverTest {

    private val resolver = ConflictResolver(TimeZone.UTC)

    @Test
    fun hasConflict_whenOverlapping_returnsTrue() {
        val proposed = TimeSlot(
            start = Instant.fromEpochMilliseconds(1000),
            end = Instant.fromEpochMilliseconds(2000)
        )
        val existing = listOf(
            Appointment(
                id = "1",
                serviceType = ServiceType.HAIRCUT,
                start = Instant.fromEpochMilliseconds(1500),
                end = Instant.fromEpochMilliseconds(2500),
                title = "Haircut",
                userId = "u1",
                timezone = "UTC"
            )
        )
        assertTrue(resolver.hasConflict(proposed, existing))
    }

    @Test
    fun hasConflict_whenNotOverlapping_returnsFalse() {
        val proposed = TimeSlot(
            start = Instant.fromEpochMilliseconds(3000),
            end = Instant.fromEpochMilliseconds(4000)
        )
        val existing = listOf(
            Appointment(
                id = "1",
                serviceType = ServiceType.HAIRCUT,
                start = Instant.fromEpochMilliseconds(1000),
                end = Instant.fromEpochMilliseconds(2000),
                title = "Haircut",
                userId = "u1",
                timezone = "UTC"
            )
        )
        assertFalse(resolver.hasConflict(proposed, existing))
    }

    @Test
    fun findConflicting_returnsOnlyOverlapping() {
        val proposed = TimeSlot(
            start = Instant.fromEpochMilliseconds(1000),
            end = Instant.fromEpochMilliseconds(2000)
        )
        val apt1 = Appointment(
            id = "1",
            serviceType = ServiceType.HAIRCUT,
            start = Instant.fromEpochMilliseconds(1500),
            end = Instant.fromEpochMilliseconds(2500),
            title = "Haircut",
            userId = "u1",
            timezone = "UTC"
        )
        val apt2 = Appointment(
            id = "2",
            serviceType = ServiceType.DENTAL,
            start = Instant.fromEpochMilliseconds(3000),
            end = Instant.fromEpochMilliseconds(4000),
            title = "Dental",
            userId = "u1",
            timezone = "UTC"
        )
        val conflicting = resolver.findConflicting(proposed, listOf(apt1, apt2))
        assertTrue(conflicting.size == 1 && conflicting[0].id == "1")
    }

    @Test
    fun toLocalDateTimeString_returnsIsoLikeString() {
        val instant = Instant.fromEpochMilliseconds(0)
        val s = resolver.toLocalDateTimeString(instant)
        assertTrue(s.contains("1970") && s.contains("00"))
    }
}
