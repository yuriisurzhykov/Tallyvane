package tallyvane.vacancymatching.application.flow

import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.application.model.naming.RequirementColumnGroupNames
import tallyvane.vacancymatching.application.model.naming.RequirementCoverageLevelNames
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.model.screen.ComparisonCountView
import tallyvane.vacancymatching.application.model.screen.ComparisonRowView
import tallyvane.vacancymatching.application.model.screen.RequirementQuestionView
import tallyvane.vacancymatching.application.model.screen.VacancyComparisonScreenView
import tallyvane.vacancymatching.domain.comparison.RequirementColumnGroupPolicy
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.question.NextRequirementQuestionPolicy
import kotlin.uuid.Uuid

/**
 * Builds the comparison screen a person sees: the count, a row per requirement in the vacancy's order, the next
 * question and whether the comparison is outdated. The evidence of a row is the first quote of the first fact that
 * still exists; the note the model wrote is never shown.
 */
public class ComparisonScreenFlow {
    private val questions = NextRequirementQuestionPolicy()
    private val columns = RequirementColumnGroupPolicy()
    private val levelNames = RequirementCoverageLevelNames()
    private val columnNames = RequirementColumnGroupNames()

    /**
     * The screen of [vacancy] as [comparison] stands against [experience]. A requirement the comparison has no coverage
     * for gets no row.
     */
    public fun assemble(
        vacancy: VacancyView,
        comparison: VacancyExperienceComparison,
        experience: WorkExperienceView,
    ): VacancyComparisonScreenView {
        val coverages = VacancyExperienceComparisonReading.of(comparison).coverages.associateBy { it.requirementId }
        val facts = experience.facts.associateBy { it.id }
        val rows = vacancy.requirements.mapNotNull { requirement ->
            coverages[requirement.id]?.let { rowOf(requirement, it, facts) }
        }
        return VacancyComparisonScreenView(
            countOf(vacancy, comparison),
            rows,
            nextQuestionOf(vacancy, comparison),
            comparison.isOutdated(),
        )
    }

    private fun rowOf(
        requirement: VacancyRequirementView,
        coverage: RequirementCoverage,
        facts: Map<Uuid, ExperienceFactView>,
    ): ComparisonRowView = ComparisonRowView(
        requirement.id,
        columnNames.nameOf(columns.groupOf(coverage)),
        requirement.summary,
        levelNames.nameOf(coverage.level),
        coverage.factIds.firstNotNullOfOrNull { facts[it] }?.quotes?.firstOrNull(),
        requirement.start,
        requirement.end,
    )

    private fun countOf(vacancy: VacancyView, comparison: VacancyExperienceComparison): ComparisonCountView =
        ComparisonCountView(
            vacancy.company,
            vacancy.position,
            comparison.requiredClosed(),
            comparison.requiredTotal(),
            comparison.openQuestionCount(),
        )

    private fun nextQuestionOf(
        vacancy: VacancyView,
        comparison: VacancyExperienceComparison,
    ): RequirementQuestionView? = questions.next(comparison)?.let { position ->
        vacancy.requirements.firstOrNull { it.id == position.requirementId }?.let { requirement ->
            RequirementQuestionView(position.requirementId, requirement.phrase, position.number, position.total)
        }
    }

    override fun toString(): String = "ComparisonScreenFlow"
}
