package tallyvane.vacancymatching.infrastructure.factory

import tallyvane.platform.llm.core.Model
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository
import tallyvane.vacancymatching.infrastructure.model.LanguageModelRequirementCoverageEvaluator
import tallyvane.vacancymatching.infrastructure.persistence.PostgresVacancyExperienceComparisonRepository

/**
 * Hands out the adapters of `vacancymatching` as the ports its application layer speaks to.
 */
public class VacancyMatchingInfrastructureFactory {
    /**
     * Where the comparisons of vacancies with people's experience are kept.
     */
    public fun comparisons(): VacancyExperienceComparisonRepository = PostgresVacancyExperienceComparisonRepository()

    /**
     * Judges how a person's experience covers the requirements of a vacancy with [model].
     */
    public fun requirementCoverageEvaluator(model: Model): RequirementCoverageEvaluator =
        LanguageModelRequirementCoverageEvaluator(model)

    override fun toString(): String = "VacancyMatchingInfrastructureFactory(schema=vacancymatching)"
}
