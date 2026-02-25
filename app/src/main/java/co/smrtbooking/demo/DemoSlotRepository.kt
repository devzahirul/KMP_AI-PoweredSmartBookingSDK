package co.smrtbooking.demo

import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.entity.TimeSlot
import co.smrtbooking.sdk.domain.repository.SlotRepository
import kotlinx.datetime.Instant

/**
 * Demo implementation: treats any slot as available so booking always succeeds.
 */
class DemoSlotRepository : SlotRepository {
    override suspend fun getAvailableSlots(
        from: Instant,
        to: Instant,
        serviceType: ServiceType
    ) = Result.success(
        listOf(TimeSlot(start = from, end = to, available = true, slotId = "demo_slot"))
    )

    override suspend fun isSlotAvailable(slot: TimeSlot, serviceType: ServiceType) =
        Result.success(true)
}
