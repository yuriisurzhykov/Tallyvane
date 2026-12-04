package tallyvane.jobapplications.web.response

import kotlinx.serialization.Serializable

/**
 * The list of applications in its three groups.
 */
@Serializable
internal class JobApplicationListHttpResponse(val groups: List<JobApplicationGroupHttpResponse>)
