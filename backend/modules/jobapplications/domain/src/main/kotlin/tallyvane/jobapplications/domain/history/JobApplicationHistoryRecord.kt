package tallyvane.jobapplications.domain.history

import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.JobInterviewAppointment
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One line of an application's history: what kind of change it is, the status it moved to when that is the kind, and
 * the interview it set when that is the kind. Lines are only added, never changed.
 */
public class JobApplicationHistoryRecord(
    public val id: Uuid,
    public val kind: JobApplicationHistoryKind,
    public val status: JobApplicationStatus?,
    public val at: Instant,
    public val interview: JobInterviewAppointment?,
) {
    override fun equals(other: Any?): Boolean = other is JobApplicationHistoryRecord &&
        other.id == id &&
        other.kind == kind &&
        other.status == status &&
        other.at == at &&
        other.interview == interview

    override fun hashCode(): Int = listOf(id, kind, status, at, interview).hashCode()

    override fun toString(): String = "JobApplicationHistoryRecord($id, ${kind.key})"
}
