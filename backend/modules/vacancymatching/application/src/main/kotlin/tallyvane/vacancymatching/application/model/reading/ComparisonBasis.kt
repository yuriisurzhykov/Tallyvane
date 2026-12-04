package tallyvane.vacancymatching.application.model.reading

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison

/**
 * What a comparison is made from, read in one transaction: the vacancy, the work experience of the same account, and
 * the comparison stored before, when there is one. The three are read together so that they agree with each other.
 */
public class ComparisonBasis(
    public val vacancy: VacancyView,
    public val experience: WorkExperienceView,
    public val previous: VacancyExperienceComparison?,
) {
    override fun equals(other: Any?): Boolean = other is ComparisonBasis &&
        other.vacancy == vacancy &&
        other.experience == experience &&
        other.previous == previous

    override fun hashCode(): Int = listOf(vacancy, experience, previous).hashCode()

    override fun toString(): String = "ComparisonBasis(${vacancy.id})"
}
