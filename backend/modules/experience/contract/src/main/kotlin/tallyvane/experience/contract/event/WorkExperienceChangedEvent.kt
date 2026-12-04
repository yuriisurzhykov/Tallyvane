package tallyvane.experience.contract.event

import tallyvane.platform.events.DomainEvent
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The experience of an account changed, and so whatever was worked out from the earlier revision is out of date.
 *
 * Published in the transaction that makes the change.
 */
public class WorkExperienceChangedEvent(
    private val account: Uuid,
    private val revision: Long,
    override val occurredAt: Instant,
) : DomainEvent {
    /**
     * Tells [report] whose experience changed and the revision it has now.
     */
    public fun reportTo(report: Report) {
        report.changed(account, revision)
    }

    override fun equals(other: Any?): Boolean = other is WorkExperienceChangedEvent &&
        other.account == account &&
        other.revision == revision &&
        other.occurredAt == occurredAt

    override fun hashCode(): Int = listOf(account, revision, occurredAt).hashCode()

    override fun toString(): String = "WorkExperienceChangedEvent($account, revision=$revision)"

    /**
     * Whoever answers the event, told which account changed and to what revision.
     */
    public fun interface Report {
        public fun changed(account: Uuid, revision: Long)
    }
}
