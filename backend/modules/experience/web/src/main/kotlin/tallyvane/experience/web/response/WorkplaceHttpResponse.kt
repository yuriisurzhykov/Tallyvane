package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * One workplace with its facts; whatever the person did not say is left out.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class WorkplaceHttpResponse(
    val id: String,
    val company: String? = null,
    val position: String? = null,
    val startedMonth: String? = null,
    val endedMonth: String? = null,
    val facts: List<ExperienceFactHttpResponse>,
)
