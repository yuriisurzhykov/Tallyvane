package tallyvane.experience.application.usecase.record

import kotlin.uuid.Uuid

/**
 * Asks for the words [account] said about their work to be recorded.
 */
public class RecordWorkExperienceFromWordsRequest(
    public val account: Uuid,
    public val words: String,
    public val source: ExperienceWordsSource,
) {
    override fun toString(): String = "RecordWorkExperienceFromWordsRequest($account, ${words.length} characters)"
}
