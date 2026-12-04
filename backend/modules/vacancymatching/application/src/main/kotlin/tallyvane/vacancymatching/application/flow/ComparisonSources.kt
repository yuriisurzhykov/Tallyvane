package tallyvane.vacancymatching.application.flow

import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.vacancies.contract.query.VacancyQuery
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository

/**
 * The readings a comparison use case needs: the vacancies, the work experience and the stored comparisons. Grouped so a
 * use case takes one collaborator for all three.
 */
public class ComparisonSources(
    public val vacancies: VacancyQuery,
    public val experience: WorkExperienceQuery,
    public val comparisons: VacancyExperienceComparisonRepository,
) {
    override fun toString(): String = "ComparisonSources"
}
