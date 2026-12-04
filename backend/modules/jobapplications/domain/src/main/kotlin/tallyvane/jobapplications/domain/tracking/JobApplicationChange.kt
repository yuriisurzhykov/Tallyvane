package tallyvane.jobapplications.domain.tracking

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One change to an application: when it happened, and the identifier of the history record it is written as.
 */
public class JobApplicationChange(public val at: Instant, public val recordId: Uuid) {
    override fun equals(other: Any?): Boolean = other is JobApplicationChange &&
        other.at == at &&
        other.recordId == recordId

    override fun hashCode(): Int = listOf(at, recordId).hashCode()

    override fun toString(): String = "JobApplicationChange($recordId)"
}
