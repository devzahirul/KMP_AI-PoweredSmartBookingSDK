package co.smrtbooking.sdk.data.repository

import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InMemorySlotRepositoryTest {

    @Test
    fun getAvailableSlots_returnsSlotsInRange() = runTest {
        val start = Instant.fromEpochMilliseconds(1000)
        val end = Instant.fromEpochMilliseconds(2000)
        val slot = TimeSlot(start = start, end = end, available = true)
        val repo = InMemorySlotRepository(mapOf(ServiceType.HAIRCUT to listOf(slot)))
        val result = repo.getAvailableSlots(start, end, ServiceType.HAIRCUT)
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrThrow().size)
    }

    @Test
    fun getAvailableSlots_filtersByServiceType() = runTest {
        val start = Instant.fromEpochMilliseconds(1000)
        val end = Instant.fromEpochMilliseconds(2000)
        val repo = InMemorySlotRepository(
            mapOf(ServiceType.HAIRCUT to listOf(TimeSlot(start, end, true)))
        )
        val result = repo.getAvailableSlots(start, end, ServiceType.DENTAL)
        assertTrue(result.isSuccess)
        assertEquals(0, result.getOrThrow().size)
    }

    @Test
    fun isSlotAvailable_whenSlotInStore_returnsTrue() = runTest {
        val start = Instant.fromEpochMilliseconds(1000)
        val end = Instant.fromEpochMilliseconds(2000)
        val slot = TimeSlot(start, end, true)
        val repo = InMemorySlotRepository(mapOf(ServiceType.HAIRCUT to listOf(slot)))
        val r = repo.isSlotAvailable(slot, ServiceType.HAIRCUT)
        assertTrue(r.isSuccess && r.getOrThrow())
    }
}
