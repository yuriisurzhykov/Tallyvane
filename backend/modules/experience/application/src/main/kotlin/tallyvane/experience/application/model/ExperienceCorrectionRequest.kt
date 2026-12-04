package tallyvane.experience.application.model

import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

/**
 * What the model is asked to correct: a fact and the quote that proved it, and the words that correct it.
 */
public class ExperienceCorrectionRequest(
    public val oldText: String,
    public val oldQuote: String,
    public val words: UntrustedText,
    public val account: Uuid,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceCorrectionRequest &&
        other.oldText == oldText &&
        other.oldQuote == oldQuote &&
        other.words == words &&
        other.account == account

    override fun hashCode(): Int = listOf(oldText, oldQuote, words, account).hashCode()

    override fun toString(): String = "ExperienceCorrectionRequest($account, $words)"
}
