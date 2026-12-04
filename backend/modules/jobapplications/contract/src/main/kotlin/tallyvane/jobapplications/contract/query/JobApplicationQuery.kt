package tallyvane.jobapplications.contract.query

import tallyvane.jobapplications.contract.model.JobApplicationView
import kotlin.uuid.Uuid

/**
 * The applications of an account, for the modules that prepare for an interview, plan the next step, or attach a
 * résumé. Each method reads inside the caller's transaction and opens none of its own.
 */
public interface JobApplicationQuery {
    /**
     * The application of [account] for [vacancyId], or null when there is none.
     */
    public fun applicationOfVacancy(account: Uuid, vacancyId: Uuid): JobApplicationView?

    /**
     * The application of [account] with [applicationId], or null when it is not theirs or does not exist.
     */
    public fun find(account: Uuid, applicationId: Uuid): JobApplicationView?

    /**
     * Every application of [account].
     */
    public fun applicationsOf(account: Uuid): List<JobApplicationView>
}
