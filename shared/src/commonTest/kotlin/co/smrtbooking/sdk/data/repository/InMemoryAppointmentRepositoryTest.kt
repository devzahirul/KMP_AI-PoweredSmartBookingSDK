package co.smrtbooking.sdk.data.repository

import co.smrtbooking.sdk.domain.entity.Appointment
import co.smrtbooking.sdk.domain.entity.ServiceType
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class InMemoryAppointmentRepositoryTest {

    @Test
    fun save_and_getById() = runTest {
        val repo = InMemoryAppointmentRepository()
        val apt = Appointment(
            id = "1",
            serviceType = ServiceType.HAIRCUT,
            start = Instant.fromEpochMilliseconds(1000),
            end = Instant.fromEpochMilliseconds(2000),
            title = "Haircut",
            userId = "u1",
            timezone = "UTC"
        )
        repo.save(apt)
        val got = repo.getById("1").getOrThrow()
        assertNotNull(got)
        assertEquals("1", got?.id)
    }

    @Test
    fun getByUserId_returnsOnlyThatUser() = runTest {
        val repo = InMemoryAppointmentRepository()
        val apt = Appointment(
            id = "1",
            serviceType = ServiceType.HAIRCUT,
            start = Instant.fromEpochMilliseconds(1000),
            end = Instant.fromEpochMilliseconds(2000),
            title = "Haircut",
            userId = "u1",
            timezone = "UTC"
        )
        repo.save(apt)
        val list = repo.getByUserId("u1").getOrThrow()
        assertEquals(1, list.size)
        assertEquals(0, repo.getByUserId("u2").getOrThrow().size)
    }

    @Test
    fun delete_removesAppointment() = runTest {
        val repo = InMemoryAppointmentRepository()
        val apt = Appointment(
            id = "1",
            serviceType = ServiceType.HAIRCUT,
            start = Instant.fromEpochMilliseconds(1000),
            end = Instant.fromEpochMilliseconds(2000),
            title = "Haircut",
            userId = "u1",
            timezone = "UTC"
        )
        repo.save(apt)
        repo.delete("1")
        assertNull(repo.getById("1").getOrThrow())
    }
}
