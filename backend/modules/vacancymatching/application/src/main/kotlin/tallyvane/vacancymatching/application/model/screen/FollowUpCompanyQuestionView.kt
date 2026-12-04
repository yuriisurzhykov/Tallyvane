package tallyvane.vacancymatching.application.model.screen

import kotlin.uuid.Uuid

/**
 * A follow-up question asking which company a new fact was at. [detail] names the missing detail, [text] is the
 * question in English, and [entryId] is the entry the answer must be sent back for.
 */
public class FollowUpCompanyQuestionView(
    public val detail: String,
    public val text: String,
    public val entryId: Uuid,
) {
    override fun equals(other: Any?): Boolean = other is FollowUpCompanyQuestionView &&
        other.detail == detail &&
        other.text == text &&
        other.entryId == entryId

    override fun hashCode(): Int = listOf(detail, text, entryId).hashCode()

    override fun toString(): String = "FollowUpCompanyQuestionView($entryId)"
}
