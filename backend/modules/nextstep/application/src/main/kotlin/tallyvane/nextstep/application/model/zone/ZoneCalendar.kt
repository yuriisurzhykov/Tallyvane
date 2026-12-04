package tallyvane.nextstep.application.model.zone

import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/**
 * Time zones and days as a person counts them. Only zones the platform knows are accepted, and a day is the day in the
 * zone of the person, never in UTC.
 */
public class ZoneCalendar {
    /**
     * The zone the text names, or null when the text is missing or names no zone the platform knows.
     */
    public fun zoneOf(text: String?): ZoneId? =
        text?.takeIf { it in ZoneId.getAvailableZoneIds() }?.let { ZoneId.of(it) }

    /**
     * The day [moment] falls on in [zone].
     */
    public fun dayOf(moment: Instant, zone: ZoneId): LocalDate = moment.toJavaInstant().atZone(zone).toLocalDate()

    override fun toString(): String = "ZoneCalendar"
}
