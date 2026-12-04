package tallyvane.interviewpreparation.domain.briefing

import kotlin.uuid.Uuid

/**
 * One sentence of the briefing, with the facts and the requirements it rests on.
 * The text comes from the model, so it is never shown in [toString]; only the number of references is.
 * Whether a point is allowed to stand is decided by [InterviewBriefingGroundingPolicy], not here.
 */
public class InterviewBriefingPoint(
    public val text: String,
    public val factIds: List<Uuid>,
    public val requirementIds: List<Uuid>,
) {
    override fun equals(other: Any?): Boolean = other is InterviewBriefingPoint &&
        other.text == text &&
        other.factIds == factIds &&
        other.requirementIds == requirementIds

    override fun hashCode(): Int = listOf(text, factIds, requirementIds).hashCode()

    override fun toString(): String =
        "InterviewBriefingPoint(${factIds.size} facts, ${requirementIds.size} requirements)"
}
