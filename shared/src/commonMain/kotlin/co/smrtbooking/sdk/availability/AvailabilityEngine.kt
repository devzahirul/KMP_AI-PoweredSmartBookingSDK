package co.smrtbooking.sdk.availability

import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import co.smrtbooking.sdk.domain.repository.SlotRepository
import kotlinx.datetime.Instant

/**
 * Logic layer to check slot availability against a local or remote data source.
 */
class AvailabilityEngine(
    private val slotRepository: SlotRepository
) {

    suspend fun checkAvailability(
        start: Instant,
        end: Instant,
        serviceType: ServiceType
    ): Result<List<TimeSlot>> =
        slotRepository.getAvailableSlots(start, end, serviceType)

    suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType): Result<Boolean> =
        slotRepository.isSlotAvailable(slot, serviceType)

    suspend fun findNextAvailableSlot(
        from: Instant,
        serviceType: ServiceType,
        windowHours: Long = 24
    ): Result<TimeSlot?> {
        val toEpochMs = from.toEpochMilliseconds() + windowHours * 3600 * 1000
        val to = Instant.fromEpochMilliseconds(toEpochMs)
        return slotRepository.getAvailableSlots(from, to, serviceType)
            .map { slots -> slots.firstOrNull { it.available } }
    }
}
