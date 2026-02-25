package co.smrtbooking.sdk

import co.smrtbooking.sdk.domain.entity.ParsedIntent
import co.smrtbooking.sdk.parser.NaturalLanguageParser

/**
 * Public API for the AI-Powered Smart Booking SDK.
 * Parse natural language, check availability, resolve conflicts, sync calendar, schedule reminders.
 * Voice (speech-to-text): use [co.smrtbooking.sdk.platform.createVoiceInput] with platform context,
 * then pass the result to [parse].
 */
class SmartBookingSDK(
    private val parser: NaturalLanguageParser = NaturalLanguageParser()
) {

    /**
     * Parse raw input (e.g. "Book a haircut for tomorrow at 4 PM") into structured intent.
     */
    fun parse(input: String): ParsedIntent = parser.parse(input)

    companion object {
        /** Creates an SDK instance with default parser (for Swift/ObjC where default args are not exported). */
        fun createDefault(): SmartBookingSDK = SmartBookingSDK()
    }
}
