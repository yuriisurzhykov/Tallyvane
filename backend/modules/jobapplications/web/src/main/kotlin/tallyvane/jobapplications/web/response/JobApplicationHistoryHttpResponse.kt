package tallyvane.jobapplications.web.response

import kotlinx.serialization.Serializable

/**
 * One line of an application's history.
 */
@Serializable
internal class JobApplicationHistoryHttpResponse(
    val kind: String,
    val status: String? = null,
    val at: String,
    val interviewAt: String? = null,
    val interviewZone: String? = null,
)
