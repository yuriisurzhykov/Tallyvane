package tallyvane.vacancymatching.application.flow

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.platform.kernel.Clock
import tallyvane.vacancymatching.domain.coverage.ExperiencePeriod
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageVerificationPolicy
import tallyvane.vacancymatching.domain.coverage.RequirementToCover
import tallyvane.vacancymatching.domain.coverage.YearsOfExperiencePolicy
import tallyvane.vacancymatching.domain.topic.MissingExperienceTopicPolicy
import java.time.YearMonth
import java.time.ZoneOffset
import kotlin.time.toJavaInstant

/**
 * Turns what the model proposed into the coverages a person sees, in three steps. The proposal is checked against the
 * facts that exist. The years a requirement asks for are counted by code from the workplaces, not taken from the model.
 * A requirement still missing that a remembered "never had" topic covers becomes never had, answered, with no evidence.
 * Only this flow turns a proposal into coverages.
 */
public class RequirementCoverageAssessmentFlow(private val clock: Clock) {
    private val verification = RequirementCoverageVerificationPolicy()
    private val years = YearsOfExperiencePolicy()
    private val topics = MissingExperienceTopicPolicy()
    private val periods = WorkplaceDatePeriodParser()

    /**
     * The coverage of each of [requirements], in their order, from the [proposed] ones checked against [experience].
     */
    public fun assess(
        requirements: List<RequirementToCover>,
        proposed: List<ProposedRequirementCoverage>,
        experience: WorkExperienceView,
    ): List<RequirementCoverage> {
        val now = currentMonth()
        val factIds = experience.facts.map { it.id }.toSet()
        val checked = verification.accept(requirements, proposed, factIds)
        return requirements.zip(checked) { requirement, coverage -> countedOf(requirement, coverage, experience, now) }
    }

    /**
     * The coverages of the [requirements] the model is not asked about. Each keeps its coverage from [previous], so an
     * answer and a never-had stay, but its years are counted again from the workplaces and a remembered topic applies,
     * as [assess] does. A requirement with no previous coverage gets none.
     */
    public fun retained(
        requirements: List<RequirementToCover>,
        previous: List<RequirementCoverage>,
        experience: WorkExperienceView,
    ): List<RequirementCoverage> {
        val now = currentMonth()
        val byRequirement = previous.associateBy { it.requirementId }
        return requirements.mapNotNull { requirement ->
            byRequirement[requirement.id]?.let { countedOf(requirement, it, experience, now) }
        }
    }

    private fun currentMonth(): YearMonth = YearMonth.from(clock.now().toJavaInstant().atZone(ZoneOffset.UTC))

    private fun countedOf(
        requirement: RequirementToCover,
        coverage: RequirementCoverage,
        experience: WorkExperienceView,
        now: YearMonth,
    ): RequirementCoverage {
        val counted = yearsLevelOf(requirement, experience, now)?.let { withLevel(coverage, it) } ?: coverage
        val unknown = counted.level == RequirementCoverageLevel.Missing &&
            topics.covers(requirement, experience.missingTopics)
        return if (unknown) counted.declined() else counted
    }

    private fun yearsLevelOf(
        requirement: RequirementToCover,
        experience: WorkExperienceView,
        now: YearMonth,
    ): RequirementCoverageLevel? = years.requiredYears(requirement.summary)?.let { required ->
        years.level(years.months(periodsOf(requirement, experience), now), required)
    }

    // A requirement that names skills counts only the workplaces with a fact of one of them; otherwise all count.
    private fun periodsOf(requirement: RequirementToCover, experience: WorkExperienceView): List<ExperiencePeriod> {
        val named = requirement.skills.map { normalized(it) }.toSet()
        val withNamedSkill = experience.facts
            .filter { fact -> fact.skills.any { normalized(it) in named } }
            .mapNotNull { it.workplaceId }
            .toSet()
        val counted: List<WorkplaceView> = if (named.isEmpty()) {
            experience.workplaces
        } else {
            experience.workplaces.filter { it.id in withNamedSkill }
        }
        return counted.map { periods.periodOf(it.startedMonth, it.endedMonth) }
    }

    // A level without facts keeps no fact ids; the note stays either way.
    private fun withLevel(coverage: RequirementCoverage, level: RequirementCoverageLevel): RequirementCoverage {
        val kept = if (level == RequirementCoverageLevel.Missing) emptyList() else coverage.factIds
        return RequirementCoverage(
            coverage.requirementId,
            coverage.priority,
            level,
            kept,
            coverage.note,
            coverage.answered,
        )
    }

    private fun normalized(text: String): String = text.trim().lowercase()

    override fun toString(): String = "RequirementCoverageAssessmentFlow"
}
