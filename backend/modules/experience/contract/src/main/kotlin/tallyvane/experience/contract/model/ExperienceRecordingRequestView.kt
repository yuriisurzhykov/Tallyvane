package tallyvane.experience.contract.model

import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

/**
 * What a neighbouring module asks to have recorded: whose words, the words, how they came in (`voice`, `typed`,
 * `document_import`, `requirement_answer`, `fact_correction` or `resume_line_edit`) and, if they answer one, the
 * topic they were asked about.
 */
public class ExperienceRecordingRequestView(
    public val account: Uuid,
    public val words: UntrustedText,
    public val channel: String,
    public val topic: String?,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceRecordingRequestView &&
        other.account == account &&
        other.words == words &&
        other.channel == channel &&
        other.topic == topic

    override fun hashCode(): Int = listOf(account, words, channel, topic).hashCode()

    override fun toString(): String = "ExperienceRecordingRequestView($account, $words)"
}
