package tallyvane.vacancymatching.contract.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One comparison in a list of the comparisons that still have open questions: the vacancy, how many questions are
 * open, and when the comparison was made.
 */
public class VacancyComparisonSummaryView(
    public val vacancyId: Uuid,
    public val openQuestions: Int,
    public val comparedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = other is VacancyComparisonSummaryView &&
        other.vacancyId == vacancyId &&
        other.openQuestions == openQuestions &&
        other.comparedAt == comparedAt

    override fun hashCode(): Int = listOf(vacancyId, openQuestions, comparedAt).hashCode()

    override fun toString(): String = "VacancyComparisonSummaryView($vacancyId)"
}
