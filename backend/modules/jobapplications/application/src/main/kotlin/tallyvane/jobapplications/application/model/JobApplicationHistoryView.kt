package tallyvane.jobapplications.application.model

import tallyvane.jobapplications.domain.history.JobApplicationHistoryKind
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import kotlin.time.Instant

/**
 * One line of an application's history as a person reads it. The interview fields are set only for an interview that
 * was scheduled, and the status only for a change of status.
 */
@Suppress("LongParameterList") // A history line is these facts, and each one is named where it is given.
public class JobApplicationHistoryView(
    public val kind: JobApplicationHistoryKind,
    public val status: JobApplicationStatus?,
    public val at: Instant,
    public val interviewAt: Instant?,
    public val interviewZone: String?,
) {
    override fun equals(other: Any?): Boolean = other is JobApplicationHistoryView &&
        other.kind == kind &&
        other.status == status &&
        other.at == at &&
        other.interviewAt == interviewAt &&
        other.interviewZone == interviewZone

    override fun hashCode(): Int = listOf(kind, status, at, interviewAt, interviewZone).hashCode()

    override fun toString(): String = "JobApplicationHistoryView(${kind.key})"
}
