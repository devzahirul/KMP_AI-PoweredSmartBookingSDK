package co.smrtbooking.sdk.data.repository

import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.domain.entity.ServiceType
import co.smrtbooking.sdk.domain.repository.AppointmentRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.datetime.Instant

/**
 * Persists appointments to Firebase Firestore.
 */
class FirestoreAppointmentRepository(
    private val firestore: FirebaseFirestore,
    private val collectionName: String = "appointments"
) : AppointmentRepository {

    private val collection get() = firestore.collection(collectionName)

    override suspend fun save(appointment: Appointment): Result<Appointment> = runCatching {
        collection.document(appointment.id).set(appointment.toMap()).await()
        appointment
    }

    override suspend fun getByUserId(userId: String): Result<List<Appointment>> = runCatching {
        collection.whereEqualTo("userId", userId).get().await()
            .documents.mapNotNull { it.toAppointment() }
    }

    override suspend fun getById(id: String): Result<Appointment?> = runCatching {
        collection.document(id).get().await().toAppointment()
    }

    override suspend fun delete(id: String): Result<Unit> = runCatching {
        collection.document(id).delete().await()
    }

    private fun Appointment.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "serviceType" to serviceType.name,
        "startEpochMs" to start.toEpochMilliseconds(),
        "endEpochMs" to end.toEpochMilliseconds(),
        "title" to title,
        "userId" to userId,
        "timezone" to timezone,
        "reminderMinutesBefore" to reminderMinutesBefore,
        "metadata" to metadata
    )

    private fun com.google.firebase.firestore.DocumentSnapshot?.toAppointment(): Appointment? {
        if (this == null || !exists()) return null
        val data = data ?: return null
        return Appointment(
            id = data["id"] as? String ?: return null,
            serviceType = (data["serviceType"] as? String)?.let { ServiceType.valueOf(it) } ?: return null,
            start = Instant.fromEpochMilliseconds((data["startEpochMs"] as? Number)?.toLong() ?: return null),
            end = Instant.fromEpochMilliseconds((data["endEpochMs"] as? Number)?.toLong() ?: return null),
            title = data["title"] as? String ?: return null,
            userId = data["userId"] as? String ?: return null,
            timezone = data["timezone"] as? String ?: return null,
            reminderMinutesBefore = (data["reminderMinutesBefore"] as? Number)?.toInt() ?: 60,
            metadata = (data["metadata"] as? Map<String, String>) ?: emptyMap()
        )
    }
}
