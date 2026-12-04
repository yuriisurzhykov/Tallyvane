package tallyvane.vacancymatching.domain.coverage

import java.time.YearMonth

/**
 * A span of work from the month it started to the month it ended. A period with no end lasts until the present month,
 * and a period with no start is not counted.
 */
public class ExperiencePeriod(public val startedMonth: YearMonth?, public val endedMonth: YearMonth?) {
    override fun equals(other: Any?): Boolean = other is ExperiencePeriod &&
        other.startedMonth == startedMonth &&
        other.endedMonth == endedMonth

    override fun hashCode(): Int = listOf(startedMonth, endedMonth).hashCode()

    override fun toString(): String = "ExperiencePeriod"
}
