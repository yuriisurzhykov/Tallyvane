package tallyvane.jobpreferences.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /job-search-preferences`: the salary wanted in cents, and the regions and the positions named.
 * The salary is optional; the lists are not, and may be empty.
 */
@Serializable
internal class JobSearchPreferencesHttpRequest(
    val salaryFromCents: Long? = null,
    val regions: List<String>,
    val positions: List<String>,
)
