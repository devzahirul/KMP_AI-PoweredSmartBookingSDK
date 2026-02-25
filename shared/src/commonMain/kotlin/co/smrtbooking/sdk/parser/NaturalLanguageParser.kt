package co.smrtbooking.sdk.parser

import co.smrtbooking.sdk.domain.entity.ParsedIntent
import co.smrtbooking.sdk.domain.entity.ServiceType
import kotlinx.datetime.Clock
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * Extracts date, time, and service_type from raw natural language input.
 * Example: "Book a haircut for tomorrow at 4 PM" -> ParsedIntent(HAIRCUT, tomorrow 4pm, ...)
 */
class NaturalLanguageParser(
    private val clock: Clock = Clock.System,
    private val defaultZone: TimeZone = TimeZone.UTC
) {

    fun parse(input: String): ParsedIntent {
        val normalized = input.trim().lowercase()
        val serviceType = extractServiceType(normalized)
        val (localDateTime, instant) = extractDateTime(normalized)
        return ParsedIntent(
            serviceType = serviceType,
            dateTime = localDateTime,
            instant = instant,
            rawInput = input,
            confidence = computeConfidence(normalized, serviceType, localDateTime != null),
            timezone = defaultZone.id
        )
    }

    internal fun extractServiceType(input: String): ServiceType =
        ServiceType.detectFromPhrase(input)

    internal fun extractDateTime(input: String): Pair<kotlinx.datetime.LocalDateTime?, Instant?> {
        val nowInstant = clock.now()
        val now = nowInstant.toLocalDateTime(defaultZone)
        var targetDate = now.date
        var hour: Int? = null
        var minute: Int = 0

        // Relative date patterns (use instant + ms to get target date)
        when {
            input.contains("today") -> targetDate = now.date
            input.contains("tomorrow") -> targetDate = Instant.fromEpochMilliseconds(nowInstant.toEpochMilliseconds() + 24L * 3600 * 1000).toLocalDateTime(defaultZone).date
            input.contains("next week") -> targetDate = Instant.fromEpochMilliseconds(nowInstant.toEpochMilliseconds() + 7L * 24 * 3600 * 1000).toLocalDateTime(defaultZone).date
            input.contains("next monday") -> targetDate = nextWeekday(now, DayOfWeek.MONDAY)
            input.contains("next tuesday") -> targetDate = nextWeekday(now, DayOfWeek.TUESDAY)
            input.contains("next wednesday") -> targetDate = nextWeekday(now, DayOfWeek.WEDNESDAY)
            input.contains("next thursday") -> targetDate = nextWeekday(now, DayOfWeek.THURSDAY)
            input.contains("next friday") -> targetDate = nextWeekday(now, DayOfWeek.FRIDAY)
            input.contains("next saturday") -> targetDate = nextWeekday(now, DayOfWeek.SATURDAY)
            input.contains("next sunday") -> targetDate = nextWeekday(now, DayOfWeek.SUNDAY)
        }

        // Time patterns: "4 pm", "4:00 pm", "16:00", "at 3", "3:30"
        val timePatterns = listOf(
            Regex("(\\d{1,2})\\s*(?:am|pm|a\\.m\\.|p\\.m\\.)") to { m: MatchResult ->
                val num = m.groupValues[1].toInt()
                when {
                    input.substring(m.range.first).contains("pm") && num in 1..11 -> num + 12
                    input.substring(m.range.first).contains("pm") && num == 12 -> 12
                    input.substring(m.range.first).contains("am") && num == 12 -> 0
                    else -> num
                }
            },
            Regex("(\\d{1,2}):(\\d{2})\\s*(?:am|pm|a\\.m\\.|p\\.m\\.)?") to { m: MatchResult ->
                val h = m.groupValues[1].toInt()
                minute = m.groupValues[2].toInt().coerceIn(0, 59)
                when {
                    input.substring(m.range.first).contains("pm") && h in 1..11 -> h + 12
                    input.substring(m.range.first).contains("pm") && h == 12 -> 12
                    input.substring(m.range.first).contains("am") && h == 12 -> 0
                    else -> h
                }
            },
            Regex("at\\s+(\\d{1,2})(?::(\\d{2}))?") to { m: MatchResult ->
                minute = m.groupValues.getOrNull(2)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
                m.groupValues[1].toInt().coerceIn(0, 23)
            },
            Regex("(\\d{1,2}):(\\d{2})") to { m: MatchResult ->
                val h = m.groupValues[1].toInt()
                minute = m.groupValues[2].toInt().coerceIn(0, 59)
                if (h in 0..23) h else null
            }
        )
        for ((pattern, resolver) in timePatterns) {
            val match = pattern.find(input) ?: continue
            val h = resolver(match)
            if (h != null && h in 0..23) {
                hour = h
                break
            }
        }

        if (hour == null) return null to null
        val localDateTime = kotlinx.datetime.LocalDateTime(
            targetDate,
            kotlinx.datetime.LocalTime(hour!!, minute, 0, 0)
        )
        val instant = localDateTime.toInstant(defaultZone)
        return localDateTime to instant
    }

    private fun nextWeekday(now: kotlinx.datetime.LocalDateTime, day: DayOfWeek): kotlinx.datetime.LocalDate {
        val currentOrdinal = now.date.dayOfWeek.ordinal
        val targetOrdinal = day.ordinal
        var daysToAdd = (targetOrdinal - currentOrdinal + 7) % 7
        if (daysToAdd == 0) daysToAdd = 7
        val targetInstant = Instant.fromEpochMilliseconds(clock.now().toEpochMilliseconds() + daysToAdd * 24L * 3600 * 1000)
        return targetInstant.toLocalDateTime(defaultZone).date
    }

    private fun computeConfidence(input: String, serviceType: ServiceType, hasDateTime: Boolean): Float {
        var c = 0.5f
        if (serviceType != ServiceType.OTHER) c += 0.25f
        if (hasDateTime) c += 0.25f
        if (input.contains("book") || input.contains("schedule") || input.contains("appointment")) c += 0.1f
        return c.coerceIn(0f, 1f)
    }
}
