package tallyvane.jobapplications.application.subscriber

import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.platform.events.EventSubscriber
import tallyvane.vacancies.contract.event.VacancyRequirementsExtractedEvent
import kotlin.reflect.KClass

/**
 * Copies the company and the position a vacancy names onto its application, in the transaction that keeps the
 * requirements. A company the person typed is never overwritten, because the typed one is kept apart.
 */
public class CopyEmployerOnVacancyRequirementsExtractedSubscriber(private val applications: JobApplicationRepository) :
    EventSubscriber<VacancyRequirementsExtractedEvent> {
    override val eventType: KClass<VacancyRequirementsExtractedEvent> = VacancyRequirementsExtractedEvent::class

    override fun on(event: VacancyRequirementsExtractedEvent) {
        event.reportTo { vacancyId, account, employer ->
            applications.findByVacancy(account, vacancyId)?.let {
                applications.save(it.employerKnown(employer.company, employer.position))
            }
        }
    }

    override fun toString(): String = "CopyEmployerOnVacancyRequirementsExtractedSubscriber($applications)"
}
