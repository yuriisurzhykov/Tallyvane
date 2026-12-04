package tallyvane.jobapplications.application.model

import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One application as a list shows it: the company it is known by, the status a person sees, the interview if one is
 * set, whether a résumé was built, and when the status last changed.
 */
@Suppress("LongParameterList") // A summary is these facts, and each one is named where it is given.
public class JobApplicationSummaryView(
    public val id: Uuid,
    public val vacancyId: Uuid,
    public val company: String?,
    public val position: String?,
    public val status: JobApplicationStatus,
    public val interviewAt: Instant?,
    public val interviewZone: String?,
    public val hasResume: Boolean,
    public val changedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = other is JobApplicationSummaryView &&
        other.id == id &&
        other.vacancyId == vacancyId &&
        other.company == company &&
        other.position == position &&
        other.status == status &&
        other.interviewAt == interviewAt &&
        other.interviewZone == interviewZone &&
        other.hasResume == hasResume &&
        other.changedAt == changedAt

    override fun hashCode(): Int = listOf(
        id,
        vacancyId,
        company,
        position,
        status,
        interviewAt,
        interviewZone,
        hasResume,
        changedAt,
    ).hashCode()

    override fun toString(): String = "JobApplicationSummaryView($id)"
}
