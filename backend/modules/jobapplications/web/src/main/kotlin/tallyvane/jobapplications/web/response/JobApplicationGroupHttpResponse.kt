package tallyvane.jobapplications.web.response

import kotlinx.serialization.Serializable

/**
 * One group of the list: its key, the number of applications in it, and the first of them.
 */
@Serializable
internal class JobApplicationGroupHttpResponse(
    val group: String,
    val total: Int,
    val items: List<JobApplicationSummaryHttpResponse>,
)
