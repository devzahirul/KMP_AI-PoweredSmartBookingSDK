package co.smrtbooking.sdk.domain.repository

import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import kotlinx.datetime.Instant

/**
 * Abstraction for checking and persisting slot availability (local or remote).
 */
interface SlotRepository {
    suspend fun getAvailableSlots(
        from: Instant,
        to: Instant,
        serviceType: ServiceType
    ): Result<List<TimeSlot>>

    suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType): Result<Boolean>
}
