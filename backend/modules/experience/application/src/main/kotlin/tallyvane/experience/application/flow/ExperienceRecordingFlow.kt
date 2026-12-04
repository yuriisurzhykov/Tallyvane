package tallyvane.experience.application.flow

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.application.model.ExperienceEntryInputChannelNames
import tallyvane.experience.application.model.ExperienceEntrySnapshot
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceExtractionRequest
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.ExperienceRecordingPlacement
import tallyvane.experience.application.model.KeptExperienceRecording
import tallyvane.experience.application.model.PreparedExperienceRecording
import tallyvane.experience.application.port.model.ExperienceFactExtractor
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import kotlin.uuid.Uuid

/**
 * Records a person's words in two steps: the model reads them outside any transaction, then the words and what holds
 * of the reading are kept together inside the transaction of whoever asks.
 */
@Suppress("LongParameterList") // The flow needs each of these collaborators, and the repositories are already grouped.
public class ExperienceRecordingFlow(
    private val repositories: ExperienceRepositories,
    private val extractor: ExperienceFactExtractor,
    catalog: SkillCatalog,
    private val ids: IdGenerator,
    private val clock: Clock,
    events: EventPublisher,
) {
    private val acceptance = ExperienceFactAcceptance(catalog, ids)
    private val filing = ExperienceWorkplaceFiling(repositories.workplaces, ids)
    private val announcement = WorkExperienceChangeAnnouncement(repositories.facts, events, clock)

    /**
     * Asks the model about the words of [request] and keeps nothing. Opens no transaction.
     */
    public suspend fun prepare(request: ExperienceRecordingRequestView): PreparedExperienceRecording {
        val channel = checkNotNull(ExperienceEntryInputChannelNames().channelNamed(request.channel)) {
            "There is no input channel of that name."
        }
        val entry = ExperienceEntry.recorded(ids.next(), request.account, request.words, channel, clock.now())
        val extraction = extractor.extract(ExperienceExtractionRequest(request.words, request.account, request.topic))
        val read = extraction is ExperienceExtractionOutcome.Extracted
        return PreparedExperienceRecording(if (read) entry else entry.notProcessed(), extraction)
    }

    /**
     * Keeps [prepared] inside the transaction of the caller: the words always, and the facts that hold when the model
     * read them. A change to the experience raises its revision and is announced.
     */
    public fun keep(
        prepared: PreparedExperienceRecording,
        placement: ExperienceRecordingPlacement,
    ): KeptExperienceRecording {
        repositories.entries.save(prepared.entry)
        return when (val extraction = prepared.extraction) {
            is ExperienceExtractionOutcome.Extracted -> keepHeard(prepared, extraction, placement)
            is ExperienceExtractionOutcome.Unavailable, is ExperienceExtractionOutcome.OverBudget ->
                KeptExperienceRecording(prepared.entry, emptyList(), emptyList(), emptyList())
        }
    }

    private fun keepHeard(
        prepared: PreparedExperienceRecording,
        extraction: ExperienceExtractionOutcome.Extracted,
        placement: ExperienceRecordingPlacement,
    ): KeptExperienceRecording {
        val account = ExperienceEntrySnapshot.of(prepared.entry).account
        val filed = filing.filedRecording(account, extraction, placement)
        // Moved before the new facts are accepted, so a fact said again at its place is seen to be a repeat.
        val moved = moveUnplaced(account, filed.namedIds.singleOrNull(), placement.answeringEntryId)
        val added = acceptance.accepted(prepared, repositories.facts.liveOfAccount(account), filed.proposals)
        repositories.facts.save(added)
        if (added.isNotEmpty() || moved.isNotEmpty() || filed.changedWorkplaces) {
            announcement.announce(account)
        }
        return KeptExperienceRecording(prepared.entry, added, moved, filed.mentioned)
    }

    // The facts the answered entry proves and nobody had placed go to the one workplace the answer names.
    private fun moveUnplaced(account: Uuid, destination: Uuid?, answeringEntryId: Uuid?): List<ExperienceFact> {
        if (destination == null || answeringEntryId == null) return emptyList()
        val moved = repositories.facts.liveOfAccount(account)
            .filter { fact ->
                val said = ExperienceFactSnapshot.of(fact)
                said.workplaceId == null && said.quotes.any { it.entryId == answeringEntryId }
            }
            .map { it.placedAt(destination) }
        repositories.facts.save(moved)
        return moved
    }

    override fun toString(): String = "ExperienceRecordingFlow"
}
