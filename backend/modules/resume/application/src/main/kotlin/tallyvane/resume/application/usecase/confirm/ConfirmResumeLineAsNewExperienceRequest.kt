package tallyvane.resume.application.usecase.confirm

import kotlin.uuid.Uuid

/**
 * Asks for the new text of the line [lineId] of [account] to be confirmed as new experience. The text is what the
 * person wrote for the line, and the words it came from are kept as experience.
 */
public class ConfirmResumeLineAsNewExperienceRequest(
    public val account: Uuid,
    public val lineId: Uuid,
    public val text: String,
) {
    override fun equals(other: Any?): Boolean = other is ConfirmResumeLineAsNewExperienceRequest &&
        other.account == account &&
        other.lineId == lineId &&
        other.text == text

    override fun hashCode(): Int = listOf(account, lineId, text).hashCode()

    override fun toString(): String = "ConfirmResumeLineAsNewExperienceRequest($lineId, ${text.length} characters)"
}
