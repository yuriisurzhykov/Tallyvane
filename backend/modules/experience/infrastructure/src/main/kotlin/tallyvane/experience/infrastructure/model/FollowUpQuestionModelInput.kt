package tallyvane.experience.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the spec `write_follow_up_question@1` takes: the words as data, and the detail they lack.
 */
@Serializable
internal class FollowUpQuestionModelInput(val words: String, val missing: String)
