package tallyvane.experience.application.usecase.correct

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.flow.ExperienceWorkplaceFiling
import tallyvane.experience.application.flow.WorkExperienceChangeAnnouncement
import tallyvane.experience.application.model.ExperienceCorrectionRequest
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.FactOverviewView
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.port.model.ExperienceFactExtractor
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.FactContext
import tallyvane.experience.domain.fact.FactQuoteVerificationPolicy
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import kotlin.uuid.Uuid

/**
 * Replaces a fact with what the person says it should be.
 */
public interface CorrectExperienceFactUseCase : UseCase {
    /**
     * Replaces the fact with one that quotes the new words, or refuses the correction with the reason.
     */
    public suspend fun correct(request: CorrectExperienceFactRequest): CorrectExperienceFactOutcome

    /**
     * Asks the model outside any transaction, then keeps the words and the replacement in one. The words are kept
     * whatever the model answered. The new fact goes to the workplace the words name, or stays where the old one was.
     */
    @Suppress("LongParameterList") // The use case needs each of these collaborators, and none can be grouped.
    public class CorrectExperienceFact(
        private val repositories: ExperienceRepositories,
        private val extractor: ExperienceFactExtractor,
        private val catalog: SkillCatalog,
        private val transactions: TransactionRunner,
        private val ids: IdGenerator,
        private val clock: Clock,
        events: EventPublisher,
    ) : CorrectExperienceFactUseCase {
        private val policy = FactQuoteVerificationPolicy()
        private val filing = ExperienceWorkplaceFiling(repositories.workplaces, ids)
        private val announcement = WorkExperienceChangeAnnouncement(repositories.facts, events, clock)

        override suspend fun correct(request: CorrectExperienceFactRequest): CorrectExperienceFactOutcome {
            val words = UntrustedText.of(request.words)
            return when {
                words != null -> corrected(request, words)
                request.words.length > UntrustedText.LIMIT -> CorrectExperienceFactOutcome.Failed.TooLongWords()
                else -> CorrectExperienceFactOutcome.Failed.EmptyWords()
            }
        }

        private suspend fun corrected(
            request: CorrectExperienceFactRequest,
            words: UntrustedText,
        ): CorrectExperienceFactOutcome {
            val old = transactions.inTransaction { Verdict.Rollback(liveFact(request)) }
                ?: return CorrectExperienceFactOutcome.Failed.UnknownFact()
            val said = ExperienceFactSnapshot.of(old)
            val channel = ExperienceEntryInputChannel.FactCorrection
            val entry = ExperienceEntry.recorded(ids.next(), request.account, words, channel, clock.now())
            val quote = said.quotes.first().fragment
            val extraction = extractor.extractCorrection(
                ExperienceCorrectionRequest(said.text, quote, words, request.account),
            )
            return transactions.inTransaction { Verdict.Commit(keep(request, entry, extraction)) }
        }

        private fun liveFact(request: CorrectExperienceFactRequest): ExperienceFact? =
            repositories.facts.find(request.factId)?.takeIf { it.isOf(request.account) && it.isLive() }

        private fun keep(
            request: CorrectExperienceFactRequest,
            entry: ExperienceEntry,
            extraction: ExperienceExtractionOutcome,
        ): CorrectExperienceFactOutcome = when (extraction) {
            is ExperienceExtractionOutcome.Extracted -> {
                repositories.entries.save(entry)
                replace(request, entry, extraction)
            }

            is ExperienceExtractionOutcome.Unavailable -> {
                repositories.entries.save(entry.notProcessed())
                CorrectExperienceFactOutcome.Failed.ModelUnavailable()
            }

            is ExperienceExtractionOutcome.OverBudget -> {
                repositories.entries.save(entry.notProcessed())
                CorrectExperienceFactOutcome.Failed.BudgetSpent()
            }
        }

        // The fact is read again: another request may have replaced it while the model was being asked.
        private fun replace(
            request: CorrectExperienceFactRequest,
            entry: ExperienceEntry,
            extraction: ExperienceExtractionOutcome.Extracted,
        ): CorrectExperienceFactOutcome {
            val old = liveFact(request)
            val replacement = old?.let { replacement(request.account, entry, extraction to it) }
            return when {
                old == null -> CorrectExperienceFactOutcome.Failed.UnknownFact()
                replacement == null -> CorrectExperienceFactOutcome.Failed.NothingToChange()
                else -> {
                    val replaced = old.replacedBy(ExperienceFactSnapshot.of(replacement).id)
                    repositories.facts.save(listOf(replacement, replaced))
                    announcement.announce(request.account)
                    CorrectExperienceFactOutcome.Corrected(FactOverviewView.of(replacement, entry))
                }
            }
        }

        // The first proposal that holds: those heard at a named place come before those with none.
        private fun replacement(
            account: Uuid,
            entry: ExperienceEntry,
            correction: Pair<ExperienceExtractionOutcome.Extracted, ExperienceFact>,
        ): ExperienceFact? {
            val (extraction, old) = correction
            val skills = catalog.skills().map { it.slug }.toSet()
            val oldWorkplaceId = ExperienceFactSnapshot.of(old).workplaceId
            val context = FactContext(ids.next(), oldWorkplaceId, skills)
            val proposals = extraction.workplaces.flatMap { place -> place.facts.map { it to place } } +
                extraction.factsWithoutWorkplace.map { it to null }
            return proposals.firstNotNullOfOrNull { (proposed, place) ->
                policy.accept(proposed, entry, context)?.let { fact -> placed(account, fact, place) }
            }
        }

        private fun placed(account: Uuid, fact: ExperienceFact, heard: HeardExperienceWorkplace?): ExperienceFact {
            if (heard == null || heard.company == null && heard.position == null) return fact
            val old = ExperienceFactSnapshot.of(fact).workplaceId
                ?.let { repositories.workplaces.find(it) }
                ?.takeIf { it.matches(heard.company, heard.position) }
            return fact.placedAt(filing.filed(account, heard, old).id())
        }

        override fun toString(): String = "CorrectExperienceFact"
    }
}
