package tallyvane.experience.application.usecase.record

import tallyvane.experience.application.flow.ExperienceRecordingFlow
import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.flow.FollowUpDetailSelection
import tallyvane.experience.application.model.ExperienceEntryInputChannelNames
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceRecordingPlacement
import tallyvane.experience.application.model.FactOverviewView
import tallyvane.experience.application.model.FollowUpQuestionOutcome
import tallyvane.experience.application.model.FollowUpQuestionRequest
import tallyvane.experience.application.model.FollowUpQuestionView
import tallyvane.experience.application.model.KeptExperienceRecording
import tallyvane.experience.application.model.MissingExperienceDetailKindNames
import tallyvane.experience.application.port.model.FollowUpQuestionWriter
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict

/**
 * Records what a person says about their work, and asks the one question their account still needs.
 */
public interface RecordWorkExperienceFromWordsUseCase : UseCase {
    /**
     * Keeps the words with the facts that hold in them, or refuses them with the reason.
     */
    public suspend fun record(request: RecordWorkExperienceFromWordsRequest): RecordWorkExperienceFromWordsOutcome

    /**
     * Asks the model outside any transaction, keeps the words and the facts in one, and only then, with everything
     * kept, asks the model for the question. A model that fails is answered with a refusal, the words already kept.
     */
    public class RecordWorkExperienceFromWords(
        private val flow: ExperienceRecordingFlow,
        private val repositories: ExperienceRepositories,
        private val questions: FollowUpQuestionWriter,
        private val transactions: TransactionRunner,
    ) : RecordWorkExperienceFromWordsUseCase {
        private val channels = ExperienceEntryInputChannelNames()
        private val details = MissingExperienceDetailKindNames()
        private val selection = FollowUpDetailSelection()

        override suspend fun record(
            request: RecordWorkExperienceFromWordsRequest,
        ): RecordWorkExperienceFromWordsOutcome {
            val words = UntrustedText.of(request.words)
            val refusal = refusalOfInput(request) ?: refusalOfTargets(request)
            return when {
                refusal != null -> refusal
                words == null -> RecordWorkExperienceFromWordsOutcome.Failed.EmptyWords()
                else -> recorded(request, words)
            }
        }

        private fun refusalOfInput(
            request: RecordWorkExperienceFromWordsRequest,
        ): RecordWorkExperienceFromWordsOutcome.Failed? {
            val source = request.source
            val unread = UntrustedText.of(request.words) == null
            return when {
                unread && request.words.length > UntrustedText.LIMIT ->
                    RecordWorkExperienceFromWordsOutcome.Failed.TooLongWords()
                unread -> RecordWorkExperienceFromWordsOutcome.Failed.EmptyWords()
                channels.channelNamed(source.channel) == null ->
                    RecordWorkExperienceFromWordsOutcome.Failed.UnknownChannel()
                source.answeringDetail != null && details.detailNamed(source.answeringDetail) == null ->
                    RecordWorkExperienceFromWordsOutcome.Failed.UnknownDetail()
                else -> null
            }
        }

        private suspend fun refusalOfTargets(
            request: RecordWorkExperienceFromWordsRequest,
        ): RecordWorkExperienceFromWordsOutcome.Failed? = transactions.inTransaction {
            val workplaceId = request.source.workplaceId
            val entryId = request.source.answeringEntryId
            val strangeWorkplace = workplaceId != null &&
                repositories.workplaces.find(workplaceId)?.isOf(request.account) != true
            val strangeEntry = entryId != null &&
                repositories.entries.find(entryId)?.isOf(request.account) != true
            Verdict.Rollback(
                when {
                    strangeWorkplace -> RecordWorkExperienceFromWordsOutcome.Failed.UnknownWorkplace()
                    strangeEntry -> RecordWorkExperienceFromWordsOutcome.Failed.UnknownEntry()
                    else -> null
                },
            )
        }

        private suspend fun recorded(
            request: RecordWorkExperienceFromWordsRequest,
            words: UntrustedText,
        ): RecordWorkExperienceFromWordsOutcome {
            val source = request.source
            val answered = source.answeringDetail?.let { details.detailNamed(it) }
            val topic = answered?.let(::preparedText)
            val prepared = flow.prepare(
                ExperienceRecordingRequestView(request.account, words, source.channel, topic, source.workplaceId),
            )
            val placement = ExperienceRecordingPlacement(source.workplaceId, source.answeringEntryId, answered)
            val kept = transactions.inTransaction { Verdict.Commit(flow.keep(prepared, placement)) }
            return when (prepared.extraction) {
                is ExperienceExtractionOutcome.Unavailable ->
                    RecordWorkExperienceFromWordsOutcome.Failed.ModelUnavailable()
                is ExperienceExtractionOutcome.OverBudget -> RecordWorkExperienceFromWordsOutcome.Failed.BudgetSpent()
                is ExperienceExtractionOutcome.Extracted -> RecordWorkExperienceFromWordsOutcome.Recorded(
                    kept.addedFacts.map { FactOverviewView.of(it, kept.entry) },
                    followUp(request, kept, answered),
                )
            }
        }

        private suspend fun followUp(
            request: RecordWorkExperienceFromWordsRequest,
            kept: KeptExperienceRecording,
            answered: MissingExperienceDetailKind?,
        ): FollowUpQuestionView? {
            val (missing, workplaceId) = selection.first(kept, answered) ?: return null
            val words = checkNotNull(UntrustedText.of(request.words)) { "Recorded words were read a moment ago." }
            val text = when (val written = questions.write(FollowUpQuestionRequest(missing, words, request.account))) {
                is FollowUpQuestionOutcome.Question -> written.text
                is FollowUpQuestionOutcome.NothingToAsk -> null
                is FollowUpQuestionOutcome.Undecided -> preparedText(missing)
            }
            return text?.let { FollowUpQuestionView(details.nameOf(missing), it, kept.entry.id(), workplaceId) }
        }

        // The questions the owner approved: shown when the model has none of its own, and told to it as the topic
        // of an answer.
        private fun preparedText(detail: MissingExperienceDetailKind): String = when (detail) {
            MissingExperienceDetailKind.Company -> "Which company was this at?"
            MissingExperienceDetailKind.Period -> "Which month and year did you start there, and when did you finish?"
            MissingExperienceDetailKind.PersonalContribution -> "What did you do yourself there?"
            MissingExperienceDetailKind.MeasurableOutcome -> "What changed as a result? Give numbers if you can."
        }

        override fun toString(): String = "RecordWorkExperienceFromWords"
    }
}
