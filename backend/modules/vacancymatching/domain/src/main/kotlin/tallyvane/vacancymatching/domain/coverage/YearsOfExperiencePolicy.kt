package tallyvane.vacancymatching.domain.coverage

import java.time.YearMonth

/**
 * Counts the months of work a person has and the years a vacancy asks for, and says how far the person meets the ask.
 * Months are counted inclusively: January to January is one month. Which workplaces count is decided before this policy
 * is asked.
 */
public class YearsOfExperiencePolicy {
    /**
     * The months covered by [periods], with overlapping and adjacent periods counted once, as of the month [now].
     */
    public fun months(periods: List<ExperiencePeriod>, now: YearMonth): Int {
        val spans = periods.mapNotNull { spanOf(it, now) }.sortedBy { it.first }
        val merged = mutableListOf<IntRange>()
        for (span in spans) {
            val last = merged.lastOrNull()
            if (last != null && span.first <= last.last + 1) {
                merged[merged.lastIndex] = last.first..maxOf(last.last, span.last)
            } else {
                merged += span
            }
        }
        return merged.sumOf { it.last - it.first + 1 }
    }

    /**
     * The years the first `N+ years`, `N years`, `N-M years` or `N+ лет` in [summary] asks for, taking N for a range.
     * Only one or two digits count, so a long number in a summary cannot overflow; zero or no figure gives null.
     */
    public fun requiredYears(summary: String): Int? =
        YEARS.find(summary)?.let { it.groupValues[1].toInt() }?.takeIf { it > 0 }

    /**
     * How far [months] meet [requiredYears]: present when they reach it, partial when there are some, and missing
     * otherwise.
     */
    public fun level(months: Int, requiredYears: Int): RequirementCoverageLevel = when {
        months >= requiredYears * MONTHS_IN_YEAR -> RequirementCoverageLevel.Present
        months > 0 -> RequirementCoverageLevel.Partial
        else -> RequirementCoverageLevel.Missing
    }

    private fun spanOf(period: ExperiencePeriod, now: YearMonth): IntRange? {
        val start = period.startedMonth ?: return null
        val end = period.endedMonth ?: now
        val first = monthIndex(start)
        val last = monthIndex(end)
        return if (last < first) null else first..last
    }

    private fun monthIndex(month: YearMonth): Int = month.year * MONTHS_IN_YEAR + month.monthValue - 1

    override fun toString(): String = "YearsOfExperiencePolicy"

    private companion object {
        private const val MONTHS_IN_YEAR = 12
        private val YEARS = Regex(
            """(?<![\d.,])(\d{1,2})\+?(?:\s*[-–]\s*\d{1,2})?\+?\s+(?:years|лет)(?!\p{L})""",
            RegexOption.IGNORE_CASE,
        )
    }
}
