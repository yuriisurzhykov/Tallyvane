package tallyvane.experience.application.published

import tallyvane.experience.application.model.ExperienceEntryInputChannelNames
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.model.IssuedExperienceFactIds
import tallyvane.experience.application.model.PreparedExperienceRecording
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.WorkMonthText
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.platform.kernel.Clock

/**
 * Turns a draft back into what the recording flow keeps: the entry under the draft's id, and the draft's facts as
 * proposals, to be verified again, each with its id promised.
 */
internal class ExperienceRecordingDraftRestoration(private val clock: Clock) {
    private val months = WorkMonthText()

    fun prepared(draft: ExperienceRecordingDraftView): PreparedExperienceRecording {
        val status = ExperienceRecordingModelStatus.entries.first { it.contractName == draft.modelStatus }
        return when (status) {
            ExperienceRecordingModelStatus.Heard -> heard(draft)
            ExperienceRecordingModelStatus.Unavailable ->
                PreparedExperienceRecording(entryOf(draft).notProcessed(), ExperienceExtractionOutcome.Unavailable())

            ExperienceRecordingModelStatus.OverBudget ->
                PreparedExperienceRecording(entryOf(draft).notProcessed(), ExperienceExtractionOutcome.OverBudget())
        }
    }

    // A draft carries the time of its entry only on its facts: without facts the entry takes the time of keeping.
    private fun entryOf(draft: ExperienceRecordingDraftView): ExperienceEntry {
        val request = draft.request
        val channel = checkNotNull(ExperienceEntryInputChannelNames().channelNamed(request.channel)) {
            "There is no input channel of that name."
        }
        val saidAt = draft.facts.firstOrNull()?.saidAt ?: clock.now()
        return ExperienceEntry.recorded(draft.entryId, request.account, request.words, channel, saidAt)
    }

    private fun heard(draft: ExperienceRecordingDraftView): PreparedExperienceRecording {
        val proposals = draft.facts.map { it to proposalOf(it) }
        val places = draft.workplaces.map { place ->
            HeardExperienceWorkplace(
                place.company,
                place.position,
                WorkPeriod(months.read(place.startedMonth), months.read(place.endedMonth)),
                proposals.filter { it.first.workplaceId == place.id }.map { it.second },
            )
        }
        val placeIds = draft.workplaces.map { it.id }.toSet()
        val unplaced = proposals.filter { it.first.workplaceId !in placeIds }.map { it.second }
        return PreparedExperienceRecording(
            entryOf(draft),
            ExperienceExtractionOutcome.Extracted(places, unplaced),
            IssuedExperienceFactIds(proposals.map { (view, proposed) -> proposed to view.id }),
        )
    }

    private fun proposalOf(fact: ExperienceFactView): ProposedExperienceFact = ProposedExperienceFact(
        ExperienceFactCategory.entries.first { it.name.lowercase() == fact.category },
        fact.text,
        fact.quotes,
        fact.figures,
        fact.technologies,
        fact.skills,
    )

    override fun toString(): String = "ExperienceRecordingDraftRestoration"
}
