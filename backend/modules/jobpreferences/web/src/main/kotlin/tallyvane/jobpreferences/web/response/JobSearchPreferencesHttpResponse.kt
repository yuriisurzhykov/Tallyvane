package tallyvane.jobpreferences.web.response

import kotlinx.serialization.Serializable

/**
 * The job preferences as the person sees them: the salary wanted in cents when there is one, and the regions and
 * the positions named.
 */
@Serializable
internal class JobSearchPreferencesHttpResponse(
    val salaryFromCents: Long? = null,
    val regions: List<String>,
    val positions: List<String>,
)
