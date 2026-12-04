package tallyvane.jobapplications.domain.tracking

import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/**
 * An interview set for an application: the moment it starts and the zone the person named for it. Days are read in
 * that zone, so an interview at 00:30 in Kyiv is still the day it is in Kyiv.
 */
public class JobInterviewAppointment(public val at: Instant, public val zone: ZoneId) {
    /**
     * Whether the interview falls on the same calendar day in its zone as [now].
     */
    public fun isOnTheDayOf(now: Instant): Boolean = dayOf(at) == dayOf(now)

    private fun dayOf(moment: Instant): LocalDate = moment.toJavaInstant().atZone(zone).toLocalDate()

    override fun equals(other: Any?): Boolean = other is JobInterviewAppointment &&
        other.at == at &&
        other.zone == zone

    override fun hashCode(): Int = listOf(at, zone).hashCode()

    override fun toString(): String = "JobInterviewAppointment($zone)"
}
