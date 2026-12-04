package tallyvane.vacancymatching.application.model.reading

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage

/**
 * One requirement a person answers or declines, read together with the vacancy it belongs to, the experience of the
 * same account, the comparison stored for the vacancy, and the coverage of the requirement in that comparison.
 */
public class RequirementTargetReading(
    public val vacancy: VacancyView,
    public val experience: WorkExperienceView,
    public val comparison: VacancyExperienceComparison,
    public val requirement: VacancyRequirementView,
    public val coverage: RequirementCoverage,
) {
    override fun toString(): String = "RequirementTargetReading(${requirement.id})"
}
