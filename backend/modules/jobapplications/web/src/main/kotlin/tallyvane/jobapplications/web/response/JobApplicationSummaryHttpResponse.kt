package tallyvane.jobapplications.web.response

import kotlinx.serialization.Serializable

/**
 * One application as a list shows it. `status` is the status the person sees, which is `silent` for a sent application
 * that has waited two weeks.
 */
@Serializable
internal class JobApplicationSummaryHttpResponse(
    val id: String,
    val vacancyId: String,
    val company: String? = null,
    val position: String? = null,
    val status: String,
    val interviewAt: String? = null,
    val interviewZone: String? = null,
    val hasResume: Boolean,
    val changedAt: String,
)
