package tallyvane.jobapplications.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /job-application-interview/{id}`: the moment as ISO 8601, and the zone as its IANA name.
 */
@Serializable
internal class ScheduleJobInterviewHttpRequest(val at: String, val zone: String)
