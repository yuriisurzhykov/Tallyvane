package tallyvane.experience.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `write_follow_up_question@1` answers with. [status] is `question`, `nothing_to_ask` or `unsure`.
 */
@Serializable
internal class FollowUpQuestionModelAnswer(val status: String, val question: String? = null)
