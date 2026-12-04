package tallyvane.vacancymatching.web.response

import kotlinx.serialization.Serializable

/**
 * The question owed about a new fact that has no company. Its answer is sent to `POST /experience-entries` with the
 * `detail` as `answering_detail` and the `entry_id` as `answering_entry_id`.
 */
@Serializable
internal class FollowUpQuestionHttpResponse(val detail: String, val text: String, val entryId: String)
