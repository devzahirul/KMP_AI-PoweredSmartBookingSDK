package co.smrtbooking.sdk.availability

import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import co.smrtbooking.sdk.domain.repository.SlotRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AvailabilityEngineTest {

    @Test
    fun checkAvailability_returnsSlotsFromRepository() = runTest {
        val start = Instant.fromEpochMilliseconds(1000)
        val end = Instant.fromEpochMilliseconds(2000)
        val expectedSlots = listOf(
            TimeSlot(start = start, end = end, available = true, slotId = "s1")
        )
        val repo = object : SlotRepository {
            override suspend fun getAvailableSlots(
                from: Instant,
                to: Instant,
                serviceType: ServiceType
            ) = Result.success(expectedSlots)
            override suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType) =
                Result.success(true)
        }
        val engine = AvailabilityEngine(repo)
        val result = engine.checkAvailability(start, end, ServiceType.HAIRCUT)
        assertTrue(result.isSuccess)
        assertEquals(expectedSlots, result.getOrThrow())
    }

    @Test
    fun isSlotAvailable_delegatesToRepository() = runTest {
        var called = false
        val repo = object : SlotRepository {
            override suspend fun getAvailableSlots(
                from: Instant,
                to: Instant,
                serviceType: ServiceType
            ) = Result.success(emptyList())
            override suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType): Result<Boolean> {
                called = true
                return Result.success(true)
            }
        }
        val engine = AvailabilityEngine(repo)
        val slot = TimeSlot(
            start = Instant.fromEpochMilliseconds(1000),
            end = Instant.fromEpochMilliseconds(2000)
        )
        engine.isSlotAvailable(slot, ServiceType.HAIRCUT)
        assertTrue(called)
    }

    @Test
    fun findNextAvailableSlot_returnsFirstAvailableInWindow() = runTest {
        val start = Instant.fromEpochMilliseconds(0)
        val slot = TimeSlot(start = start, end = Instant.fromEpochMilliseconds(3600000), available = true)
        val repo = object : SlotRepository {
            override suspend fun getAvailableSlots(
                from: Instant,
                to: Instant,
                serviceType: ServiceType
            ) = Result.success(listOf(slot))
            override suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType) =
                Result.success(true)
        }
        val engine = AvailabilityEngine(repo)
        val result = engine.findNextAvailableSlot(start, ServiceType.HAIRCUT, windowHours = 24)
        assertTrue(result.isSuccess)
        assertEquals(slot, result.getOrThrow())
    }
}
