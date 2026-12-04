package tallyvane.jobapplications.contract.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An application as the other modules read it: the status it was saved with, the status a person sees, the interview
 * if one is set, and when the status last changed.
 */
@Suppress("LongParameterList") // An application view is these facts, and each one is named where it is given.
public class JobApplicationView(
    public val id: Uuid,
    public val vacancyId: Uuid,
    public val company: String?,
    public val position: String?,
    public val status: String,
    public val shownStatus: String,
    public val interviewAt: Instant?,
    public val interviewZone: String?,
    public val changedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = other is JobApplicationView &&
        other.id == id &&
        other.vacancyId == vacancyId &&
        other.company == company &&
        other.position == position &&
        other.status == status &&
        other.shownStatus == shownStatus &&
        other.interviewAt == interviewAt &&
        other.interviewZone == interviewZone &&
        other.changedAt == changedAt

    override fun hashCode(): Int = listOf(
        id,
        vacancyId,
        company,
        position,
        status,
        shownStatus,
        interviewAt,
        interviewZone,
        changedAt,
    ).hashCode()

    override fun toString(): String = "JobApplicationView($id)"
}
