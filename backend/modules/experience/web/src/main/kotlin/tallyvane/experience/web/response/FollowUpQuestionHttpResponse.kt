package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * The one question to ask next. An answer to it sends back its detail, entry and workplace.
 */
@Serializable
internal class FollowUpQuestionHttpResponse(
    val detail: String,
    val text: String,
    val entryId: String,
    val workplaceId: String? = null,
)
