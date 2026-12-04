package tallyvane.experience.application.model

import kotlin.uuid.Uuid

/**
 * The one question asked after a recording: the detail it asks for, its text, the entry it is about and, when it is
 * about one place, that workplace.
 */
public class FollowUpQuestionView(
    public val detail: String,
    public val text: String,
    public val entryId: Uuid,
    public val workplaceId: Uuid?,
) {
    override fun equals(other: Any?): Boolean = other is FollowUpQuestionView &&
        other.detail == detail &&
        other.text == text &&
        other.entryId == entryId &&
        other.workplaceId == workplaceId

    override fun hashCode(): Int = listOf(detail, text, entryId, workplaceId).hashCode()

    override fun toString(): String = "FollowUpQuestionView($detail, $entryId, $workplaceId)"
}
