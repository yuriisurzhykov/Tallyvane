package tallyvane.experience.application.model

import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

/**
 * What the model is asked to read: the words, whose they are and, when they answer a question, that question.
 */
public class ExperienceExtractionRequest(
    public val words: UntrustedText,
    public val account: Uuid,
    public val topic: String?,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceExtractionRequest &&
        other.words == words &&
        other.account == account &&
        other.topic == topic

    override fun hashCode(): Int = listOf(words, account, topic).hashCode()

    override fun toString(): String = "ExperienceExtractionRequest($account, $words)"
}
