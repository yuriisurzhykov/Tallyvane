package tallyvane.resume.application.usecase.edit

import kotlin.uuid.Uuid

/**
 * Asks for the line [lineId] of [account] to be changed to [text], as the person typed it.
 */
public class EditResumeLineTextRequest(public val account: Uuid, public val lineId: Uuid, public val text: String) {
    override fun equals(other: Any?): Boolean = other is EditResumeLineTextRequest &&
        other.account == account &&
        other.lineId == lineId &&
        other.text == text

    override fun hashCode(): Int = listOf(account, lineId, text).hashCode()

    override fun toString(): String = "EditResumeLineTextRequest($lineId, ${text.length} characters)"
}
