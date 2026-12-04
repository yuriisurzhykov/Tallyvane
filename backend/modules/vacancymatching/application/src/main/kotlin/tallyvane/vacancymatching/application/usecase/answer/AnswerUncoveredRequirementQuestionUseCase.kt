package tallyvane.vacancymatching.application.usecase.answer

import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancymatching.application.flow.ComparisonExperienceCommands
import tallyvane.vacancymatching.application.flow.ComparisonScreenFlow
import tallyvane.vacancymatching.application.flow.ComparisonSources
import tallyvane.vacancymatching.application.flow.RequirementAnswerFlow
import tallyvane.vacancymatching.application.flow.RequirementTargetFlow
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.RequirementAnswerEvaluation
import tallyvane.vacancymatching.application.model.naming.RequirementAnswerChannelNames
import tallyvane.vacancymatching.application.model.reading.RequirementTargetReading
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Answered
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Failed
import kotlin.uuid.Uuid

/**
 * Answers the question about a requirement the comparison does not cover yet, with words the person says or types.
 */
public interface AnswerUncoveredRequirementQuestionUseCase : UseCase {
    /**
     * Keeps the words, weighs them against the requirements that are not closed, and returns the screen. Words that
     * hold no fact are kept and the question stays open. A model that fails leaves the words kept and the requirement
     * open, and the failure is returned.
     */
    public suspend fun answer(
        request: AnswerUncoveredRequirementQuestionRequest,
    ): AnswerUncoveredRequirementQuestionOutcome

    /**
     * Reads the requirement, asks the model outside any transaction, and writes in one transaction that reads the
     * comparison before the words are kept, keeps them, and merges the answer into the comparison. A requirement that
     * is closed already is answered with the screen and nothing is written. A vacancy that is gone when the write
     * happens rolls the write back, so no words are kept.
     */
    public class AnswerUncoveredRequirementQuestion(
        private val sources: ComparisonSources,
        private val evaluator: RequirementCoverageEvaluator,
        private val commands: ComparisonExperienceCommands,
        private val transactions: TransactionRunner,
        private val clock: Clock,
    ) : AnswerUncoveredRequirementQuestionUseCase {
        private val targets = RequirementTargetFlow(sources, clock)
        private val answers = RequirementAnswerFlow(clock)
        private val screen = ComparisonScreenFlow()
        private val channels = RequirementAnswerChannelNames()

        override suspend fun answer(
            request: AnswerUncoveredRequirementQuestionRequest,
        ): AnswerUncoveredRequirementQuestionOutcome = when {
            request.words.length > UntrustedText.LIMIT -> Failed.TooLongWords()
            else -> answerOf(request)
        }

        private suspend fun answerOf(
            request: AnswerUncoveredRequirementQuestionRequest,
        ): AnswerUncoveredRequirementQuestionOutcome {
            val words = UntrustedText.of(request.words)
            val channel = channels.resolve(request.channel)
            return when {
                words == null -> Failed.EmptyWords()
                channel == null -> Failed.UnknownChannel()
                else -> readAndAnswer(request)
            }
        }

        // A closed requirement is shown as it is: nothing is asked and nothing is written.
        private suspend fun readAndAnswer(
            request: AnswerUncoveredRequirementQuestionRequest,
        ): AnswerUncoveredRequirementQuestionOutcome {
            val reading = transactions.inTransaction {
                Verdict.Rollback(targets.readingOf(request.account, request.target))
            }
            return when {
                reading == null -> Failed.UnknownRequirement()
                reading.coverage.isClosed() -> Answered(
                    screen.assemble(reading.vacancy, reading.comparison, reading.experience),
                    null,
                )
                else -> answeredWith(request, reading)
            }
        }

        private suspend fun answeredWith(
            request: AnswerUncoveredRequirementQuestionRequest,
            reading: RequirementTargetReading,
        ): AnswerUncoveredRequirementQuestionOutcome {
            val words = checkNotNull(UntrustedText.of(request.words)) { "The words were read a moment ago." }
            val channel = checkNotNull(channels.resolve(request.channel)) { "The channel was resolved a moment ago." }
            val recording = ExperienceRecordingRequestView(
                request.account,
                words,
                channel,
                reading.requirement.summary,
                null,
            )
            val draft = commands.recording.prepareRecording(recording)
            val evaluation = RequirementAnswerEvaluation(
                draft,
                answers.selectionOf(reading, draft),
                outcomeOf(request.account, reading, draft),
            )
            return transactions.inTransaction {
                val outcome = writtenWith(request, evaluation)
                if (outcome is Failed.UnknownRequirement) Verdict.Rollback(outcome) else Verdict.Commit(outcome)
            }
        }

        // The model is asked only when the words hold a fact and the draft does not already say it is unavailable.
        private suspend fun outcomeOf(
            account: Uuid,
            reading: RequirementTargetReading,
            draft: ExperienceRecordingDraftView,
        ): CoverageEvaluationOutcome? {
            val refused = answers.refusalOf(draft)
            return when {
                refused != null -> refused
                draft.facts.isEmpty() -> null
                else -> evaluator.evaluate(answers.requestOf(account, reading, draft))
            }
        }

        // The comparison is read before the words are kept, to know whether it was outdated before this answer.
        private fun writtenWith(
            request: AnswerUncoveredRequirementQuestionRequest,
            evaluation: RequirementAnswerEvaluation,
        ): AnswerUncoveredRequirementQuestionOutcome {
            val before = targets.readingOf(request.account, request.target)
            return when (before) {
                null -> Failed.UnknownRequirement()
                else -> keptAndSettled(request, before, evaluation)
            }
        }

        // Words are kept even when the model failed, so nothing the person said is lost. The comparison is read again
        // after they are kept, since keeping them marks the comparison outdated in the same transaction.
        private fun keptAndSettled(
            request: AnswerUncoveredRequirementQuestionRequest,
            before: RequirementTargetReading,
            evaluation: RequirementAnswerEvaluation,
        ): AnswerUncoveredRequirementQuestionOutcome {
            commands.recording.keepRecording(evaluation.draft)
            return when (val after = targets.readingOf(request.account, request.target)) {
                null -> Failed.UnknownRequirement()
                else -> settled(before, after, evaluation)
            }
        }

        private fun settled(
            before: RequirementTargetReading,
            after: RequirementTargetReading,
            evaluation: RequirementAnswerEvaluation,
        ): AnswerUncoveredRequirementQuestionOutcome = when (evaluation.outcome) {
            null -> Answered(screen.assemble(after.vacancy, after.comparison, after.experience), null)
            is CoverageEvaluationOutcome.Evaluated -> answeredBy(before, after, evaluation)
            is CoverageEvaluationOutcome.Unavailable -> Failed.ModelUnavailable()
            is CoverageEvaluationOutcome.OverBudget -> Failed.BudgetSpent()
        }

        private fun answeredBy(
            before: RequirementTargetReading,
            after: RequirementTargetReading,
            evaluation: RequirementAnswerEvaluation,
        ): AnswerUncoveredRequirementQuestionOutcome = answers.answeredComparison(before, after, evaluation)?.let {
            sources.comparisons.save(it)
            Answered(
                screen.assemble(after.vacancy, it, after.experience),
                answers.followUpOf(evaluation.draft, after.experience),
            )
        } ?: Failed.UnknownRequirement()

        override fun toString(): String = "AnswerUncoveredRequirementQuestion"
    }
}
