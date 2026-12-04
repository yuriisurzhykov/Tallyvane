package tallyvane.experience.application.model

import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import kotlin.uuid.Uuid

/**
 * Where the person was when they said the words: the workplace they had open, and, when the words answer a question,
 * the entry the question was about and the detail it asked for.
 */
public class ExperienceRecordingPlacement(
    public val openWorkplaceId: Uuid?,
    public val answeringEntryId: Uuid?,
    public val answeringDetail: MissingExperienceDetailKind?,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceRecordingPlacement &&
        other.openWorkplaceId == openWorkplaceId &&
        other.answeringEntryId == answeringEntryId &&
        other.answeringDetail == answeringDetail

    override fun hashCode(): Int = listOf(openWorkplaceId, answeringEntryId, answeringDetail).hashCode()

    override fun toString(): String =
        "ExperienceRecordingPlacement($openWorkplaceId, $answeringEntryId, $answeringDetail)"
}
