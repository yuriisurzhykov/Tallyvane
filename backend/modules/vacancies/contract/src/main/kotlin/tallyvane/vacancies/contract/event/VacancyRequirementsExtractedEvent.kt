package tallyvane.vacancies.contract.event

import tallyvane.platform.events.DomainEvent
import tallyvane.vacancies.contract.model.VacancyEmployerView
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The requirements of a vacancy were read and kept for the first time. Published in the transaction that keeps them.
 */
public class VacancyRequirementsExtractedEvent(
    private val vacancyId: Uuid,
    private val account: Uuid,
    private val employer: VacancyEmployerView,
    override val occurredAt: Instant,
) : DomainEvent {
    /**
     * Tells [report] which vacancy got its requirements, for which account, and the employer the text names.
     */
    public fun reportTo(report: Report) {
        report.extracted(vacancyId, account, employer)
    }

    override fun equals(other: Any?): Boolean = other is VacancyRequirementsExtractedEvent &&
        other.vacancyId == vacancyId &&
        other.account == account &&
        other.employer == employer &&
        other.occurredAt == occurredAt

    override fun hashCode(): Int = listOf(vacancyId, account, employer, occurredAt).hashCode()

    override fun toString(): String = "VacancyRequirementsExtractedEvent($vacancyId)"

    /**
     * Whoever answers the event, told what was extracted and for whom.
     */
    public fun interface Report {
        public fun extracted(vacancyId: Uuid, account: Uuid, employer: VacancyEmployerView)
    }
}
