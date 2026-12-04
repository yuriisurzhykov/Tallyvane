package tallyvane.experience.contract.model

import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

/**
 * What a neighbouring module asks to have recorded: whose words, the words, how they came in (`voice`, `typed`,
 * `document_import`, `requirement_answer`, `fact_correction` or `resume_line_edit`), if they answer one, the topic
 * they were asked about and, if the person had one open, that workplace.
 *
 * The workplace takes only the facts whose words name no place. An id that is not a workplace of the account is not
 * used.
 */
public class ExperienceRecordingRequestView(
    public val account: Uuid,
    public val words: UntrustedText,
    public val channel: String,
    public val topic: String?,
    public val workplaceId: Uuid?,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceRecordingRequestView &&
        other.account == account &&
        other.words == words &&
        other.channel == channel &&
        other.topic == topic &&
        other.workplaceId == workplaceId

    override fun hashCode(): Int = listOf(account, words, channel, topic, workplaceId).hashCode()

    override fun toString(): String = "ExperienceRecordingRequestView($account, $words)"
}
