package tallyvane.vacancymatching.application.flow

import tallyvane.platform.kernel.Clock
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.application.model.reading.RequirementTargetReading
import tallyvane.vacancymatching.application.model.target.RequirementTarget
import tallyvane.vacancymatching.domain.topic.MissingExperienceTopicPolicy
import kotlin.uuid.Uuid

/**
 * Reads the requirement a person answers or declines, with the vacancy, the experience and the comparison it belongs
 * to. Every read is for one account, so another account's vacancy is not found. Nothing is read when the vacancy, its
 * comparison or the requirement is missing.
 */
public class RequirementTargetFlow(private val sources: ComparisonSources, clock: Clock) {
    private val plan = ComparisonEvaluationFlow(clock)
    private val topics = MissingExperienceTopicPolicy()

    /**
     * The reading of [target] for [account], or null when there is no such vacancy, comparison or requirement.
     */
    public fun readingOf(account: Uuid, target: RequirementTarget): RequirementTargetReading? {
        val vacancy = sources.vacancies.vacancyOf(account, target.vacancyId)
        return if (vacancy == null) null else comparedWith(account, target, vacancy)
    }

    /**
     * The topic a "never had" answer about [requirement] is remembered under.
     */
    public fun topicOf(requirement: VacancyRequirementView): String = topics.topicOf(plan.requirementOf(requirement))

    private fun comparedWith(
        account: Uuid,
        target: RequirementTarget,
        vacancy: VacancyView,
    ): RequirementTargetReading? {
        val comparison = sources.comparisons.find(account, target.vacancyId)
        val requirement = vacancy.requirements.firstOrNull { it.id == target.requirementId }
        val coverage = requirement?.let { comparison?.coverageOf(it.id) }
        return if (comparison != null && requirement != null && coverage != null) {
            val experience = sources.experience.experienceOf(account)
            RequirementTargetReading(vacancy, experience, comparison, requirement, coverage)
        } else {
            null
        }
    }

    override fun toString(): String = "RequirementTargetFlow"
}
