package tallyvane.experience.application.model

import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

/**
 * What the model is asked to put as one question: the detail that is missing, and the words it is missing from.
 */
public class FollowUpQuestionRequest(
    public val missing: MissingExperienceDetailKind,
    public val words: UntrustedText,
    public val account: Uuid,
) {
    override fun equals(other: Any?): Boolean = other is FollowUpQuestionRequest &&
        other.missing == missing &&
        other.words == words &&
        other.account == account

    override fun hashCode(): Int = listOf(missing, words, account).hashCode()

    override fun toString(): String = "FollowUpQuestionRequest($account, $missing, $words)"
}
