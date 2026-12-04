package tallyvane.jobapplications.domain.grouping

import tallyvane.jobapplications.domain.tracking.JobApplicationStatus

/**
 * Which group a shown status belongs to, and the order applications are listed in. An interview or an offer is what
 * asks the person for something, so the groups that need action come first; inside that group the more advanced
 * statuses come first, and then the most recent change.
 */
public class JobApplicationGroupingPolicy {
    /**
     * The group an application with [shownStatus] belongs to.
     */
    public fun groupOf(shownStatus: JobApplicationStatus): JobApplicationActionGroup = when (shownStatus) {
        JobApplicationStatus.Interview,
        JobApplicationStatus.Offer,
        JobApplicationStatus.Silent,
        JobApplicationStatus.NotSent,
        -> JobApplicationActionGroup.NeedsAction
        JobApplicationStatus.Sent -> JobApplicationActionGroup.AwaitingReply
        JobApplicationStatus.Rejected -> JobApplicationActionGroup.Closed
    }

    /**
     * The applications in list order: inside "needs action" by status (interview, offer, silent, not sent), then by the
     * most recent change first; the other groups are ordered by the most recent change first. Ties go by identifier.
     */
    public fun ordered(applications: List<ShownJobApplication>): List<ShownJobApplication> = applications.sortedWith(
        compareBy<ShownJobApplication> { groupOf(it.shownStatus).ordinal }
            .thenBy { rank(it.shownStatus) }
            .thenByDescending { it.application.changedAt() }
            .thenBy { it.application.id() },
    )

    private fun rank(status: JobApplicationStatus): Int = RANKED.indexOf(status)

    override fun toString(): String = "JobApplicationGroupingPolicy"

    private companion object {
        // The order inside a group: the interview first, then the offer, the silence, and the rest.
        val RANKED = listOf(
            JobApplicationStatus.Interview,
            JobApplicationStatus.Offer,
            JobApplicationStatus.Silent,
            JobApplicationStatus.NotSent,
            JobApplicationStatus.Sent,
            JobApplicationStatus.Rejected,
        )
    }
}
