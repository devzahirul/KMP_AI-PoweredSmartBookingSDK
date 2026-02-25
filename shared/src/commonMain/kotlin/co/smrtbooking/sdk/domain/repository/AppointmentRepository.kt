package co.smrtbooking.sdk.domain.repository

import co.smrtbooking.sdk.domain.entity.Appointment

interface AppointmentRepository {
    suspend fun save(appointment: Appointment): Result<Appointment>
    suspend fun getByUserId(userId: String): Result<List<Appointment>>
    suspend fun getById(id: String): Result<Appointment?>
    suspend fun delete(id: String): Result<Unit>
}
