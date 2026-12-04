package tallyvane.experience.contract.model

import kotlin.uuid.Uuid

/**
 * A recording read but not yet kept: the request, the id the entry will have, the facts and the workplaces heard
 * in the words, and how the model answered (`heard`, `unavailable` or `over_budget`).
 */
public class ExperienceRecordingDraftView(
    public val request: ExperienceRecordingRequestView,
    public val entryId: Uuid,
    public val facts: List<ExperienceFactView>,
    public val workplaces: List<WorkplaceView>,
    public val modelStatus: String,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceRecordingDraftView &&
        other.request == request &&
        other.entryId == entryId &&
        other.facts == facts &&
        other.workplaces == workplaces &&
        other.modelStatus == modelStatus

    override fun hashCode(): Int = listOf(request, entryId, facts, workplaces, modelStatus).hashCode()

    override fun toString(): String = "ExperienceRecordingDraftView($entryId, facts=${facts.size}, $modelStatus)"
}
