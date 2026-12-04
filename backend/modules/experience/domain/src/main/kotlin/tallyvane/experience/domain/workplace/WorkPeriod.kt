package tallyvane.experience.domain.workplace

import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * From which month to which a person worked somewhere; either end may be unknown.
 */
public class WorkPeriod(public val startedMonth: YearMonth?, public val endedMonth: YearMonth?) {
    /**
     * This period with its unknown ends taken from [other]. What is already known is never overwritten.
     */
    public fun filledFrom(other: WorkPeriod): WorkPeriod =
        WorkPeriod(startedMonth ?: other.startedMonth, endedMonth ?: other.endedMonth)

    /**
     * How many months the period covers, its first and last both counted, a period without an end running to [now].
     * Null when the start is unknown, and never below zero.
     */
    public fun monthsUntil(now: YearMonth): Int? = startedMonth?.let { started ->
        (ChronoUnit.MONTHS.between(started, endedMonth ?: now).toInt() + 1).coerceAtLeast(0)
    }

    override fun equals(other: Any?): Boolean =
        other is WorkPeriod && other.startedMonth == startedMonth && other.endedMonth == endedMonth

    override fun hashCode(): Int = listOf(startedMonth, endedMonth).hashCode()

    override fun toString(): String = "WorkPeriod(known=${listOfNotNull(startedMonth, endedMonth).size})"
}
