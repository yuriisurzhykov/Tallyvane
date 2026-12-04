package tallyvane.jobapplications.contract.event

import tallyvane.platform.events.DomainEvent
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An application left "not sent" for a sent state, or left "rejected" for one of them. Published in the transaction
 * that makes the change, so `resume` freezes the copy of the résumé in the same commit.
 */
public class JobApplicationSentEvent(
    private val account: Uuid,
    private val applicationId: Uuid,
    private val vacancyId: Uuid,
    override val occurredAt: Instant,
) : DomainEvent {
    /**
     * Tells [report] which account sent which application for which vacancy.
     */
    public fun reportTo(report: Report) {
        report.sent(account, applicationId, vacancyId)
    }

    override fun equals(other: Any?): Boolean = other is JobApplicationSentEvent &&
        other.account == account &&
        other.applicationId == applicationId &&
        other.vacancyId == vacancyId &&
        other.occurredAt == occurredAt

    override fun hashCode(): Int = listOf(account, applicationId, vacancyId, occurredAt).hashCode()

    override fun toString(): String = "JobApplicationSentEvent($applicationId)"

    /**
     * Whoever answers the event, told which account sent which application for which vacancy.
     */
    public fun interface Report {
        public fun sent(account: Uuid, applicationId: Uuid, vacancyId: Uuid)
    }
}
