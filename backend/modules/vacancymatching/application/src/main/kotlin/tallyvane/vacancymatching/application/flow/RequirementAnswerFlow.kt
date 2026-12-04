package tallyvane.vacancymatching.application.flow

import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.kernel.Clock
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest
import tallyvane.vacancymatching.application.model.evaluation.RequirementAnswerEvaluation
import tallyvane.vacancymatching.application.model.reading.ComparisonBasis
import tallyvane.vacancymatching.application.model.reading.RequirementTargetReading
import tallyvane.vacancymatching.application.model.screen.FollowUpQuestionView
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.reevaluation.RequirementReevaluationSelection
import kotlin.uuid.Uuid

/**
 * Plans an answer to a requirement question and merges the model's answer into the comparison. The model is asked about
 * every requirement that is not closed, with the facts the person has and the facts the words just gave. The merge
 * keeps every other requirement and sets the answered one. A question about the company or the period of a new fact is
 * worked out here as well.
 */
public class RequirementAnswerFlow(private val clock: Clock) {
    private val plan = ComparisonEvaluationFlow(clock)

    /**
     * The outcome the model is not asked for, when the words could not be read by it: unavailable or over budget. Null
     * when the model may be asked.
     */
    public fun refusalOf(draft: ExperienceRecordingDraftView): CoverageEvaluationOutcome? = when (draft.modelStatus) {
        UNAVAILABLE -> CoverageEvaluationOutcome.Unavailable()
        OVER_BUDGET -> CoverageEvaluationOutcome.OverBudget()
        else -> null
    }

    /**
     * What the model evaluates for [reading] with the words of [draft]: every requirement of the vacancy that is not
     * closed, and every fact the person has plus the new facts of the words.
     */
    public fun selectionOf(
        reading: RequirementTargetReading,
        draft: ExperienceRecordingDraftView,
    ): RequirementReevaluationSelection {
        val open = reading.vacancy.requirements.filter { reading.comparison.coverageOf(it.id)?.isClosed() != true }
        val facts = basisOf(reading, draft).experience.facts.map { it.id }.toSet()
        return RequirementReevaluationSelection(open.map { it.id }, facts)
    }

    /**
     * The request for the model about [reading] and the words of [draft], made for [account].
     */
    public fun requestOf(
        account: Uuid,
        reading: RequirementTargetReading,
        draft: ExperienceRecordingDraftView,
    ): CoverageEvaluationRequest = plan.requestOf(account, basisOf(reading, draft), selectionOf(reading, draft))

    /**
     * The comparison after the answer in [evaluation], read from [before] the words were kept and [after] they were.
     * The evaluation is merged the way a comparison is, with the answered requirement marked answered. A stored
     * comparison that was outdated stays outdated with its old stamp. Null when the requirement was not asked about.
     */
    public fun answeredComparison(
        before: RequirementTargetReading,
        after: RequirementTargetReading,
        evaluation: RequirementAnswerEvaluation,
    ): VacancyExperienceComparison? {
        val proposed = (evaluation.outcome as? CoverageEvaluationOutcome.Evaluated)?.proposed.orEmpty()
        val basis = ComparisonBasis(after.vacancy, after.experience, before.comparison)
        val asked = plan.askedCoveragesOf(basis, evaluation.selection, proposed)
        val answered = asked.firstOrNull { it.requirementId == before.requirement.id }
        return answered?.let { coverage ->
            val stamp = ComparisonStamp(
                after.experience.revision,
                clock.now(),
                after.experience.facts.map { it.id }.toSet(),
            )
            val others = asked.filter { it.requirementId != coverage.requirementId } +
                plan.keptCoveragesOf(basis, asked)
            before.comparison.reassessing(others, stamp).answering(coverage, stamp)
        }
    }

    /**
     * The question to ask after the words of [draft] were kept, when one of their facts is new: about the company when
     * it has no workplace, otherwise about the period when its workplace has no start month. Null when nothing is owed.
     */
    public fun followUpOf(draft: ExperienceRecordingDraftView, experience: WorkExperienceView): FollowUpQuestionView? {
        val living = experience.facts.map { it.id }.toSet()
        val fresh = draft.facts.filter { it.id in living }
        return when {
            fresh.any { it.workplaceId == null } -> FollowUpQuestionView(COMPANY, COMPANY_TEXT, draft.entryId)
            fresh.any { startsWithoutMonth(experience, it.workplaceId) } ->
                FollowUpQuestionView(PERIOD, PERIOD_TEXT, draft.entryId)
            else -> null
        }
    }

    // The facts of the words count as known while the model is asked, although they are kept only after.
    private fun basisOf(reading: RequirementTargetReading, draft: ExperienceRecordingDraftView): ComparisonBasis {
        val experience = WorkExperienceView(
            reading.experience.workplaces + draft.workplaces,
            reading.experience.facts + draft.facts,
            reading.experience.missingTopics,
            reading.experience.revision,
        )
        return ComparisonBasis(reading.vacancy, experience, reading.comparison)
    }

    private fun startsWithoutMonth(experience: WorkExperienceView, workplaceId: Uuid?): Boolean =
        experience.workplaces.any { it.id == workplaceId && hasNoStartMonth(it.startedMonth) }

    private fun hasNoStartMonth(started: String?): Boolean = started == null || BARE_YEAR.matches(started.trim())

    override fun toString(): String = "RequirementAnswerFlow"

    private companion object {
        private const val UNAVAILABLE = "unavailable"
        private const val OVER_BUDGET = "over_budget"
        private const val COMPANY = "company"
        private const val PERIOD = "period"
        private const val COMPANY_TEXT = "Which company was this at?"
        private const val PERIOD_TEXT = "Which month and year did you start there, and when did you finish?"
        private val BARE_YEAR = Regex("""\d{4}""")
    }
}
