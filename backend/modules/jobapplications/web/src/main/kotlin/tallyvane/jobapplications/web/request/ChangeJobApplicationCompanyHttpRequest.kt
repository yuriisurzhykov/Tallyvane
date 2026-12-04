package tallyvane.jobapplications.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /job-application-company/{id}`: the company the person typed. Blank removes it.
 */
@Serializable
internal class ChangeJobApplicationCompanyHttpRequest(val company: String)
