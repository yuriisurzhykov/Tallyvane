package tallyvane.experience.domain.workplace

import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * From which month to which a person worked somewhere; either end may be unknown, or known only by its year.
 */
public class WorkPeriod(public val startedMonth: WorkMonth?, public val endedMonth: WorkMonth?) {
    /**
     * This period with its unknown ends taken from [other]. A bare year is replaced by a month of that same year, and
     * what is known otherwise is never overwritten.
     */
    public fun filledFrom(other: WorkPeriod): WorkPeriod =
        WorkPeriod(merged(startedMonth, other.startedMonth), merged(endedMonth, other.endedMonth))

    /**
     * The first month the start covers, a bare year counting from its January; null when the start is unknown.
     */
    public fun startSortKey(): YearMonth? = startedMonth?.firstMonth()

    /**
     * How many months the period covers, its first and last both counted, a period without an end running to [now].
     * A start given only by its year counts from its December, an end given only by its year counts to its January, so
     * time at a place is never overstated. When such a date makes the end fall before the start, the result is 1.
     * Null when the start is unknown, and never below zero.
     */
    public fun monthsUntil(now: YearMonth): Int? = startedMonth?.let { started ->
        val begin = started.latestStart()
        when (val ended = endedMonth) {
            null -> monthsFrom(begin, now).coerceAtLeast(0)
            else -> endedSpan(begin, ended, bareYear = started.month == null || ended.month == null)
        }
    }

    private fun endedSpan(begin: YearMonth, ended: WorkMonth, bareYear: Boolean): Int {
        val end = ended.firstMonth()
        return when {
            end.isBefore(begin) -> if (bareYear) 1 else 0
            else -> monthsFrom(begin, end)
        }
    }

    private fun monthsFrom(begin: YearMonth, end: YearMonth): Int = ChronoUnit.MONTHS.between(begin, end).toInt() + 1

    private fun merged(known: WorkMonth?, told: WorkMonth?): WorkMonth? = known?.refinedBy(told) ?: told

    override fun equals(other: Any?): Boolean =
        other is WorkPeriod && other.startedMonth == startedMonth && other.endedMonth == endedMonth

    override fun hashCode(): Int = listOf(startedMonth, endedMonth).hashCode()

    override fun toString(): String = "WorkPeriod(known=${listOfNotNull(startedMonth, endedMonth).size})"
}
