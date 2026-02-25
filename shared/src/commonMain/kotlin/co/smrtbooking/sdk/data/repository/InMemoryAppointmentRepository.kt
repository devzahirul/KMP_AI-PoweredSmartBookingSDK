package co.smrtbooking.sdk.data.repository

import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.domain.repository.AppointmentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class InMemoryAppointmentRepository : AppointmentRepository {

    private val mutex = Mutex()
    private val store = mutableMapOf<String, Appointment>()

    override suspend fun save(appointment: Appointment): Result<Appointment> = mutex.withLock {
        store[appointment.id] = appointment
        Result.success(appointment)
    }

    override suspend fun getByUserId(userId: String): Result<List<Appointment>> = mutex.withLock {
        Result.success(store.values.filter { it.userId == userId })
    }

    override suspend fun getById(id: String): Result<Appointment?> = mutex.withLock {
        Result.success(store[id])
    }

    override suspend fun delete(id: String): Result<Unit> = mutex.withLock {
        store.remove(id)
        Result.success(Unit)
    }
}
