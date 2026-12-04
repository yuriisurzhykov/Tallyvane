package tallyvane.jobapplications.application.usecase.schedule

import kotlin.uuid.Uuid

/**
 * A request to set an interview for one application of the account. [at] is the moment as the person wrote it, in ISO
 * 8601, and [zone] is the IANA name of the zone the person named.
 */
public class ScheduleJobInterviewRequest(
    public val account: Uuid,
    public val applicationId: Uuid,
    public val at: String,
    public val zone: String,
) {
    override fun toString(): String = "ScheduleJobInterviewRequest($applicationId)"
}
