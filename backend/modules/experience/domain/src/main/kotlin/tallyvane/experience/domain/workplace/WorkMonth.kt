package tallyvane.experience.domain.workplace

import java.time.YearMonth

/**
 * A month of a year a person worked from or to, or only the year when they did not say the month. A day is never kept,
 * and a month is never guessed from a bare year.
 */
public class WorkMonth private constructor(public val year: Int, public val month: Int?) {
    /**
     * This date, or [other] when this one is a bare year and [other] names a month of that same year. The more precise
     * date replaces the bare year; a bare year never replaces a known month.
     */
    public fun refinedBy(other: WorkMonth?): WorkMonth = if (other != null && isBareYearOfMonth(other)) other else this

    private fun isBareYearOfMonth(other: WorkMonth): Boolean =
        month == null && other.month != null && other.year == year

    /**
     * The first month this date covers: a bare year counts from its January. Used to order workplaces by their start,
     * and as the earliest an end given by a bare year can fall.
     */
    public fun firstMonth(): YearMonth = YearMonth.of(year, month ?: FIRST_MONTH)

    /**
     * The latest month a start given by this date can fall: a bare year counts from its December, so that time at a
     * place is never overstated.
     */
    public fun latestStart(): YearMonth = YearMonth.of(year, month ?: LAST_MONTH)

    override fun equals(other: Any?): Boolean = other is WorkMonth && other.year == year && other.month == month

    override fun hashCode(): Int = listOf(year, month).hashCode()

    override fun toString(): String = "WorkMonth"

    public companion object {
        private const val FIRST_MONTH = 1
        private const val LAST_MONTH = 12

        /**
         * The month [month] of [year], with [month] from 1 to 12.
         */
        public fun ofMonth(year: Int, month: Int): WorkMonth {
            require(month in FIRST_MONTH..LAST_MONTH) { "A month is from 1 to 12." }
            return WorkMonth(year, month)
        }

        /**
         * A bare year, the month left unsaid.
         */
        public fun ofYear(year: Int): WorkMonth = WorkMonth(year, null)
    }
}
