package tallyvane.experience.application.published

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.application.flow.ExperienceFactAcceptance
import tallyvane.experience.application.flow.ExperienceRecordingFlow
import tallyvane.experience.application.model.ExperienceEntrySnapshot
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.ExperienceRecordingPlacement
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.model.PreparedExperienceRecording
import tallyvane.experience.contract.command.WorkExperienceRecordingCommand
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.experience.domain.workplace.WorkMonthText
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import kotlin.uuid.Uuid

/**
 * Records for a neighbouring module what a person said about their work: the draft first, outside any transaction,
 * then the keeping of it inside the caller's.
 *
 * The ids of the entry and of the facts in a draft are the ones they are kept under. A fact already kept is dropped
 * when the draft is kept, so the caller reads the experience again to see which stayed. The ids of the draft's
 * workplaces only tie its facts to them: which workplace is which is decided at keeping.
 */
public class PublishedWorkExperienceRecordingCommand(
    private val flow: ExperienceRecordingFlow,
    catalog: SkillCatalog,
    private val ids: IdGenerator,
    clock: Clock,
) : WorkExperienceRecordingCommand {
    private val acceptance = ExperienceFactAcceptance(catalog, ids)
    private val restoration = ExperienceRecordingDraftRestoration(clock)
    private val views = ExperienceFactViews()
    private val months = WorkMonthText()

    override suspend fun prepareRecording(request: ExperienceRecordingRequestView): ExperienceRecordingDraftView {
        val prepared = flow.prepare(request)
        return when (val extraction = prepared.extraction) {
            is ExperienceExtractionOutcome.Extracted -> heard(request, prepared, extraction)
            is ExperienceExtractionOutcome.Unavailable ->
                unread(request, prepared, ExperienceRecordingModelStatus.Unavailable)

            is ExperienceExtractionOutcome.OverBudget ->
                unread(request, prepared, ExperienceRecordingModelStatus.OverBudget)
        }
    }

    override fun keepRecording(draft: ExperienceRecordingDraftView) {
        val placement = ExperienceRecordingPlacement(draft.request.workplaceId, null, null)
        flow.keep(restoration.prepared(draft), placement)
    }

    private fun heard(
        request: ExperienceRecordingRequestView,
        prepared: PreparedExperienceRecording,
        extraction: ExperienceExtractionOutcome.Extracted,
    ): ExperienceRecordingDraftView {
        val (named, unnamed) = extraction.workplaces.partition { it.company != null || it.position != null }
        val places = named.map { ids.next() to it }
        val placed = places.flatMap { (id, place) -> place.facts.map { it to id } }
        // The open workplace counts when repeats are looked for, as it will at keeping.
        val unplaced = (extraction.factsWithoutWorkplace + unnamed.flatMap { it.facts })
            .map { it to request.workplaceId }
        val saidAt = ExperienceEntrySnapshot.of(prepared.entry).saidAt
        val placeIds = places.map { it.first }.toSet()
        val facts = acceptance.accepted(prepared, emptyList(), placed + unplaced).map { fact ->
            val said = ExperienceFactSnapshot.of(fact)
            views.of(said, said.workplaceId?.takeIf { it in placeIds }, saidAt)
        }
        return ExperienceRecordingDraftView(
            request,
            prepared.entry.id(),
            facts,
            places.map { (id, place) -> viewOf(id, place) },
            ExperienceRecordingModelStatus.Heard.contractName,
        )
    }

    private fun unread(
        request: ExperienceRecordingRequestView,
        prepared: PreparedExperienceRecording,
        status: ExperienceRecordingModelStatus,
    ): ExperienceRecordingDraftView =
        ExperienceRecordingDraftView(request, prepared.entry.id(), emptyList(), emptyList(), status.contractName)

    private fun viewOf(id: Uuid, place: HeardExperienceWorkplace): WorkplaceView = WorkplaceView(
        id,
        place.company,
        place.position,
        place.period.startedMonth?.let(months::write),
        place.period.endedMonth?.let(months::write),
    )

    override fun toString(): String = "PublishedWorkExperienceRecordingCommand"
}
