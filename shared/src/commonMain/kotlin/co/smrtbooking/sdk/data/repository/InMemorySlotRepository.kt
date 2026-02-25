package co.smrtbooking.sdk.data.repository

import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import co.smrtbooking.sdk.domain.repository.SlotRepository
import kotlinx.datetime.Instant
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * In-memory slot store for tests and local use.
 */
class InMemorySlotRepository(
    private val initialSlots: Map<ServiceType, List<TimeSlot>> = emptyMap()
) : SlotRepository {

    private val mutex = Mutex()
    private val slots = initialSlots.toMutableMap()

    override suspend fun getAvailableSlots(
        from: Instant,
        to: Instant,
        serviceType: ServiceType
    ): Result<List<TimeSlot>> = mutex.withLock {
        val list = slots[serviceType].orEmpty().filter { slot ->
            slot.available &&
                slot.start.toEpochMilliseconds() >= from.toEpochMilliseconds() &&
                slot.end.toEpochMilliseconds() <= to.toEpochMilliseconds()
        }
        Result.success(list)
    }

    override suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType): Result<Boolean> =
        getAvailableSlots(slot.start, slot.end, serviceType).map { list ->
            list.any { it.start == slot.start && it.end == slot.end }
        }
}
