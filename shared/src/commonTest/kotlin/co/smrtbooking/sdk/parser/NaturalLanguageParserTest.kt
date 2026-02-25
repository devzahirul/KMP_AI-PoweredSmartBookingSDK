package co.smrtbooking.sdk.parser

import co.smrtbooking.sdk.domain.entity.ServiceType
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NaturalLanguageParserTest {

    private val utc = TimeZone.UTC
    private val parser = NaturalLanguageParser(Clock.System, utc)

    @Test
    fun parseBookHaircutTomorrow4PM_extractsServiceAndDateTime() {
        val result = parser.parse("Book a haircut for tomorrow at 4 PM")
        assertEquals(ServiceType.HAIRCUT, result.serviceType)
        assertNotNull(result.instant)
        assertNotNull(result.dateTime)
        assertEquals(16, result.dateTime!!.hour)
        assertEquals(0, result.dateTime!!.minute)
        assertTrue(result.confidence > 0.5f)
    }

    @Test
    fun parseDentalNextMonday_extractsServiceType() {
        val result = parser.parse("Schedule a dental appointment for next Monday at 10 am")
        assertEquals(ServiceType.DENTAL, result.serviceType)
        assertTrue(result.rawInput.isNotEmpty())
    }

    @Test
    fun parseMassage_extractsServiceType() {
        val result = parser.parse("I need a massage at 3:30 pm tomorrow")
        assertEquals(ServiceType.MASSAGE, result.serviceType)
    }

    @Test
    fun parseBookAppointment_extractsAppointmentService() {
        val result = parser.parse("Book an appointment for tomorrow at 4 PM")
        assertEquals(ServiceType.APPOINTMENT, result.serviceType)
        assertNotNull(result.instant)
    }

    @Test
    fun parseUnknownService_returnsOther() {
        val result = parser.parse("Book something random for today at 5 pm")
        assertEquals(ServiceType.OTHER, result.serviceType)
    }

    @Test
    fun parseTime4PM_setsHour16() {
        val result = parser.parse("Haircut tomorrow at 4 PM")
        assertNotNull(result.dateTime)
        assertEquals(16, result.dateTime!!.hour)
    }

    @Test
    fun parseTime10AM_setsHour10() {
        val result = parser.parse("Dental today at 10 am")
        assertNotNull(result.dateTime)
        assertEquals(10, result.dateTime!!.hour)
    }

    @Test
    fun parseTimeWithColon_extractsMinutes() {
        val result = parser.parse("Consultation at 2:30 pm")
        assertNotNull(result.dateTime)
        assertEquals(14, result.dateTime!!.hour)
        assertEquals(30, result.dateTime!!.minute)
    }

    @Test
    fun extractServiceType_haircut() {
        assertEquals(ServiceType.HAIRCUT, parser.extractServiceType("book a haircut"))
    }

    @Test
    fun extractServiceType_dental() {
        assertEquals(ServiceType.DENTAL, parser.extractServiceType("dentist appointment"))
    }

    @Test
    fun extractServiceType_detectFromPhrase_longestMatch() {
        assertEquals(ServiceType.HAIRCUT, ServiceType.detectFromPhrase("hair cut for tomorrow"))
    }

    @Test
    fun fromString_knownAlias() {
        assertEquals(ServiceType.HAIRCUT, ServiceType.fromString("haircut"))
        assertEquals(ServiceType.MEDICAL, ServiceType.fromString("doctor"))
    }

    @Test
    fun fromString_unknown_returnsOther() {
        assertEquals(ServiceType.OTHER, ServiceType.fromString("unknown"))
    }
}
