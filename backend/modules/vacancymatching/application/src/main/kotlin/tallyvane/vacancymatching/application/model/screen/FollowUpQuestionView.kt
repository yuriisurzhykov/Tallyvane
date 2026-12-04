package tallyvane.vacancymatching.application.model.screen

import kotlin.uuid.Uuid

/**
 * A follow-up question about a new fact: [detail] names the missing detail (`company` or `period`), [text] is the
 * question in English, and [entryId] is the entry the answer must be sent back for.
 */
public class FollowUpQuestionView(public val detail: String, public val text: String, public val entryId: Uuid) {
    override fun equals(other: Any?): Boolean = other is FollowUpQuestionView &&
        other.detail == detail &&
        other.text == text &&
        other.entryId == entryId

    override fun hashCode(): Int = listOf(detail, text, entryId).hashCode()

    override fun toString(): String = "FollowUpQuestionView($entryId)"
}
