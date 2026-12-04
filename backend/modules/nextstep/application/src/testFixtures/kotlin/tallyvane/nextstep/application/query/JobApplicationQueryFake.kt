package tallyvane.nextstep.application.query

import tallyvane.jobapplications.contract.model.JobApplicationView
import tallyvane.jobapplications.contract.query.JobApplicationQuery
import kotlin.uuid.Uuid

/**
 * An in-memory [JobApplicationQuery] that answers with the applications it was given for each account.
 */
class JobApplicationQueryFake : JobApplicationQuery {
    private val kept = mutableMapOf<Uuid, List<JobApplicationView>>()

    /**
     * Keeps [applications] as the applications of [account], replacing what was kept before.
     */
    fun keep(account: Uuid, applications: List<JobApplicationView>) {
        kept[account] = applications
    }

    override fun applicationOfVacancy(account: Uuid, vacancyId: Uuid): JobApplicationView? =
        applicationsOf(account).firstOrNull { it.vacancyId == vacancyId }

    override fun find(account: Uuid, applicationId: Uuid): JobApplicationView? =
        applicationsOf(account).firstOrNull { it.id == applicationId }

    override fun applicationsOf(account: Uuid): List<JobApplicationView> = kept[account].orEmpty()

    override fun toString(): String = "JobApplicationQueryFake(${kept.size})"
}
