package tallyvane.jobapplications.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /job-application-status/{id}`: the status the application moves to, spelled as the API spells it.
 */
@Serializable
internal class ChangeJobApplicationStatusHttpRequest(val status: String)
