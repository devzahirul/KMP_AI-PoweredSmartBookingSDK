package co.smrtbooking.sdk

import co.smrtbooking.sdk.domain.entity.ServiceType
import kotlin.test.Test
import kotlin.test.assertEquals

class SmartBookingSDKTest {

    @Test
    fun parse_returnsParsedIntent() {
        val sdk = SmartBookingSDK()
        val result = sdk.parse("Book a haircut for tomorrow at 4 PM")
        assertEquals(ServiceType.HAIRCUT, result.serviceType)
        assertEquals("Book a haircut for tomorrow at 4 PM", result.rawInput)
    }
}
