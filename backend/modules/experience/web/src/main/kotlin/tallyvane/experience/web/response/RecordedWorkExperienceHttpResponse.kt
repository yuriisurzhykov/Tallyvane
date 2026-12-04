package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * The answer to `POST /experience-entries`: the facts that are new, and the question to ask, when there is one.
 */
@Serializable
internal class RecordedWorkExperienceHttpResponse(
    val facts: List<ExperienceFactHttpResponse>,
    val question: FollowUpQuestionHttpResponse? = null,
)
