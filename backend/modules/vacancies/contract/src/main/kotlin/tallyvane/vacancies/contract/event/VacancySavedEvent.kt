package tallyvane.vacancies.contract.event

import tallyvane.platform.events.DomainEvent
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A person saved a vacancy, as text or as a link. Published in the transaction that saves it, so a listener answers
 * with the same commit.
 */
public class VacancySavedEvent(
    private val account: Uuid,
    private val vacancyId: Uuid,
    override val occurredAt: Instant,
) : DomainEvent {
    /**
     * Tells [report] which account saved which vacancy.
     */
    public fun reportTo(report: Report) {
        report.saved(account, vacancyId)
    }

    override fun equals(other: Any?): Boolean = other is VacancySavedEvent &&
        other.account == account &&
        other.vacancyId == vacancyId &&
        other.occurredAt == occurredAt

    override fun hashCode(): Int = listOf(account, vacancyId, occurredAt).hashCode()

    override fun toString(): String = "VacancySavedEvent($vacancyId)"

    /**
     * Whoever answers the event, told which account saved which vacancy.
     */
    public fun interface Report {
        public fun saved(account: Uuid, vacancyId: Uuid)
    }
}
