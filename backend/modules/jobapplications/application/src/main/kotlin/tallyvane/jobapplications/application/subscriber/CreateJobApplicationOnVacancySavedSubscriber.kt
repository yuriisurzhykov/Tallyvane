package tallyvane.jobapplications.application.subscriber

import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.kernel.IdGenerator
import tallyvane.vacancies.contract.event.VacancySavedEvent
import kotlin.reflect.KClass

/**
 * Opens the application of a saved vacancy, in the transaction that saved it. A vacancy that already has an application
 * keeps the one it has.
 */
public class CreateJobApplicationOnVacancySavedSubscriber(
    private val applications: JobApplicationRepository,
    private val ids: IdGenerator,
) : EventSubscriber<VacancySavedEvent> {
    override val eventType: KClass<VacancySavedEvent> = VacancySavedEvent::class

    override fun on(event: VacancySavedEvent) {
        event.reportTo { account, vacancyId ->
            if (applications.findByVacancy(account, vacancyId) == null) {
                val identity = JobApplicationIdentity(ids.next(), account, vacancyId)
                applications.save(JobApplication.opened(identity, JobApplicationChange(event.occurredAt, ids.next())))
            }
        }
    }

    override fun toString(): String = "CreateJobApplicationOnVacancySavedSubscriber($applications)"
}
