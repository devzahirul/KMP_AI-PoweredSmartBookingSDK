package co.smrtbooking.sdk.domain.entity

/**
 * Represents the type of service requested in a booking intent.
 */
enum class ServiceType {
    HAIRCUT,
    DENTAL,
    MASSAGE,
    CONSULTATION,
    FITNESS,
    BEAUTY,
    MEDICAL,
    APPOINTMENT,  // generic "book an appointment" (no specific service mentioned)
    OTHER;

    companion object {
        private val ALIASES = mapOf(
            "haircut" to HAIRCUT,
            "hair cut" to HAIRCUT,
            "hair" to HAIRCUT,
            "dentist" to DENTAL,
            "dental" to DENTAL,
            "teeth" to DENTAL,
            "massage" to MASSAGE,
            "spa" to MASSAGE,
            "consultation" to CONSULTATION,
            "consult" to CONSULTATION,
            "fitness" to FITNESS,
            "gym" to FITNESS,
            "workout" to FITNESS,
            "beauty" to BEAUTY,
            "medical" to MEDICAL,
            "doctor" to MEDICAL,
            "checkup" to MEDICAL,
            "appointment" to APPOINTMENT,
            "appointments" to APPOINTMENT,
            "booking" to APPOINTMENT,
            "meeting" to APPOINTMENT,
        )

        fun fromString(value: String): ServiceType =
            ALIASES[value.lowercase().trim()] ?: OTHER

        /** Detect service type from natural language phrase (longest match first). */
        fun detectFromPhrase(input: String): ServiceType {
            val lower = input.lowercase()
            return ALIASES.entries
                .filter { (alias, _) -> alias in lower }
                .maxByOrNull { it.key.length }
                ?.value ?: OTHER
        }
    }
}
