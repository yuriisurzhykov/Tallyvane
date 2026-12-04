package tallyvane.jobapplications.web.response

import kotlinx.serialization.Serializable

/**
 * One application with its history, newest line first: the fields of the summary, and then the history.
 */
@Serializable
internal class JobApplicationDetailsHttpResponse(
    val id: String,
    val vacancyId: String,
    val company: String? = null,
    val position: String? = null,
    val status: String,
    val interviewAt: String? = null,
    val interviewZone: String? = null,
    val hasResume: Boolean,
    val changedAt: String,
    val history: List<JobApplicationHistoryHttpResponse>,
)
