package tallyvane.vacancymatching.application.flow

import tallyvane.vacancymatching.domain.coverage.ExperiencePeriod
import java.time.YearMonth

/**
 * Reads the start and the end of a workplace into the period the years policy counts. A date is `YYYY-MM` or a bare
 * `YYYY` when the month is unknown. A bare year is counted cautiously so that seniority is never overstated: a start
 * year counts from December, an end year counts to January. When a bare year makes the end fall before the start,
 * only the start month is counted. Any other text is ignored like a missing date, and a missing end means the period
 * runs until the present month.
 */
public class WorkplaceDatePeriodParser {
    /**
     * The period from [started] to [ended], both as the workplace stores them, or null where a date is missing.
     */
    public fun periodOf(started: String?, ended: String?): ExperiencePeriod {
        val start = started?.let { statedOf(it, DECEMBER) }
        val end = ended?.let { statedOf(it, JANUARY) }
        return if (start != null && end != null && endsBeforeStartByYear(start, end)) {
            ExperiencePeriod(start.month, start.month)
        } else {
            ExperiencePeriod(start?.month, end?.month)
        }
    }

    // Only a bare year can make the end fall before the start on purpose; two whole months in reverse stay as they are.
    private fun endsBeforeStartByYear(start: Stated, end: Stated): Boolean =
        end.month < start.month && (start.bareYear || end.bareYear)

    private fun statedOf(text: String, bareYearMonth: Int): Stated? {
        val trimmed = text.trim()
        return when {
            MONTH.matches(trimmed) -> Stated(YearMonth.parse(trimmed), bareYear = false)
            YEAR.matches(trimmed) -> bareYearOf(trimmed, bareYearMonth)
            else -> null
        }
    }

    // A bare year outside 1900 to 2099 reads as no date at all, the same rule the experience module applies.
    private fun bareYearOf(text: String, month: Int): Stated? =
        text.toInt().takeIf { it in FIRST_YEAR..LAST_YEAR }?.let { Stated(YearMonth.of(it, month), bareYear = true) }

    override fun toString(): String = "WorkplaceDatePeriodParser"

    private class Stated(val month: YearMonth, val bareYear: Boolean)

    private companion object {
        private const val JANUARY = 1
        private const val DECEMBER = 12
        private const val FIRST_YEAR = 1900
        private const val LAST_YEAR = 2099
        private val MONTH = Regex("""\d{4}-(0[1-9]|1[0-2])""")
        private val YEAR = Regex("""\d{4}""")
    }
}
