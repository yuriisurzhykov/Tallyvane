package tallyvane.jobapplications.application.usecase.list

import tallyvane.jobapplications.domain.grouping.JobApplicationActionGroup
import kotlin.uuid.Uuid

/**
 * A request for the list of the account's applications: an optional part of the company name, and how many of each
 * group to show. A group missing from [shownPerGroup] shows the default number.
 */
public class ListJobApplicationsByActionGroupRequest(
    public val account: Uuid,
    public val companyQuery: String?,
    public val shownPerGroup: Map<JobApplicationActionGroup, Int>,
) {
    override fun toString(): String = "ListJobApplicationsByActionGroupRequest"
}
