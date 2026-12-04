package tallyvane.jobapplications.contract.event

import tallyvane.platform.events.DomainEvent
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An application went back to "not sent" from any other status. Published in the transaction that makes the change,
 * so `resume` drops the frozen copy in the same commit.
 */
public class JobApplicationReturnedToNotSentEvent(
    private val account: Uuid,
    private val applicationId: Uuid,
    private val vacancyId: Uuid,
    override val occurredAt: Instant,
) : DomainEvent {
    /**
     * Tells [report] which account returned which application for which vacancy to "not sent".
     */
    public fun reportTo(report: Report) {
        report.returned(account, applicationId, vacancyId)
    }

    override fun equals(other: Any?): Boolean = other is JobApplicationReturnedToNotSentEvent &&
        other.account == account &&
        other.applicationId == applicationId &&
        other.vacancyId == vacancyId &&
        other.occurredAt == occurredAt

    override fun hashCode(): Int = listOf(account, applicationId, vacancyId, occurredAt).hashCode()

    override fun toString(): String = "JobApplicationReturnedToNotSentEvent($applicationId)"

    /**
     * Whoever answers the event, told which account returned which application for which vacancy.
     */
    public fun interface Report {
        public fun returned(account: Uuid, applicationId: Uuid, vacancyId: Uuid)
    }
}
