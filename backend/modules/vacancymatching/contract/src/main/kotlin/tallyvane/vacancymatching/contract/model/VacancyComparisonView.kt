package tallyvane.vacancymatching.contract.model

import kotlin.uuid.Uuid

/**
 * A comparison as the other modules read it: the coverage of each requirement in the vacancy's order, how many required
 * questions are still open, and whether the experience has changed since it was made.
 */
public class VacancyComparisonView(
    public val vacancyId: Uuid,
    public val coverages: List<RequirementCoverageView>,
    public val openQuestions: Int,
    public val outdated: Boolean,
) {
    override fun equals(other: Any?): Boolean = other is VacancyComparisonView &&
        other.vacancyId == vacancyId &&
        other.coverages == coverages &&
        other.openQuestions == openQuestions &&
        other.outdated == outdated

    override fun hashCode(): Int = listOf(vacancyId, coverages, openQuestions, outdated).hashCode()

    override fun toString(): String = "VacancyComparisonView($vacancyId)"
}
