package tallyvane.vacancymatching.application.published

import tallyvane.vacancymatching.application.model.naming.RequirementCoverageLevelNames
import tallyvane.vacancymatching.application.model.naming.RequirementCoveragePriorityNames
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository
import tallyvane.vacancymatching.contract.model.RequirementCoverageView
import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import tallyvane.vacancymatching.contract.query.VacancyComparisonQuery
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import kotlin.uuid.Uuid

/**
 * The comparisons of an account, for the modules that prepare an interview, plan the next step or build a résumé. It
 * reads inside the caller's transaction and opens none of its own.
 */
public class PublishedVacancyComparisonQuery(private val comparisons: VacancyExperienceComparisonRepository) :
    VacancyComparisonQuery {
    private val levelNames = RequirementCoverageLevelNames()
    private val priorityNames = RequirementCoveragePriorityNames()

    override fun comparisonOf(account: Uuid, vacancyId: Uuid): VacancyComparisonView? =
        comparisons.find(account, vacancyId)?.let { comparison ->
            val reading = VacancyExperienceComparisonReading.of(comparison)
            VacancyComparisonView(
                vacancyId,
                reading.coverages.map { viewOf(it) },
                comparison.openQuestionCount(),
                reading.outdated,
            )
        }

    override fun comparisonsWithOpenQuestionsOf(account: Uuid): List<VacancyComparisonSummaryView> =
        comparisons.ofAccount(account).mapNotNull { summaryOf(it) }

    private fun summaryOf(comparison: VacancyExperienceComparison): VacancyComparisonSummaryView? {
        val open = comparison.openQuestionCount()
        val reading = VacancyExperienceComparisonReading.of(comparison)
        return if (open > 0) VacancyComparisonSummaryView(reading.key.vacancyId, open, reading.stamp.at) else null
    }

    private fun viewOf(coverage: RequirementCoverage): RequirementCoverageView = RequirementCoverageView(
        coverage.requirementId,
        priorityNames.nameOf(coverage.priority),
        levelNames.nameOf(coverage.level),
        coverage.factIds,
        coverage.note,
    )

    override fun toString(): String = "PublishedVacancyComparisonQuery"
}
