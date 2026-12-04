package tallyvane.server

import tallyvane.jobapplications.application.published.PublishedJobApplicationQuery
import tallyvane.jobapplications.application.published.PublishedResumeBuiltHistoryCommand
import tallyvane.jobapplications.application.subscriber.CopyEmployerOnVacancyRequirementsExtractedSubscriber
import tallyvane.jobapplications.application.subscriber.CreateJobApplicationOnVacancySavedSubscriber
import tallyvane.jobapplications.application.subscriber.EraseJobApplicationsOnAccountDeletedSubscriber
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyUseCase
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupUseCase
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewUseCase
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsUseCase
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusUseCase
import tallyvane.jobapplications.contract.command.ResumeBuiltHistoryCommand
import tallyvane.jobapplications.contract.query.JobApplicationQuery
import tallyvane.jobapplications.domain.grouping.JobApplicationGroupingPolicy
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.jobapplications.infrastructure.factory.JobApplicationsInfrastructureFactory
import tallyvane.jobapplications.web.factory.JobApplicationsRoutesFactory
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.http.RouteModule
import tallyvane.platform.kernel.Clock

/**
 * `jobapplications`: the application a person has for each saved vacancy, its status, its interview and its history.
 * Nothing here touches a database until a request or an event asks for it; each adapter runs inside the transaction of
 * whoever asks.
 *
 * [events] is handed over lazily: the event bus is built from this module's own subscribers, so the publisher cannot be
 * asked for while this wiring is being built.
 */
public class JobApplicationsWiring(private val platform: PlatformWiring, events: () -> EventPublisher) {
    private val storage = JobApplicationsInfrastructureFactory()
    private val clock = Clock.Wall()
    private val policy = SilentEmployerPolicy()
    private val grouping = JobApplicationGroupingPolicy()
    private val publisher: EventPublisher by lazy(events)
    private val repository by lazy { storage.applications() }
    private val transactions get() = platform.persistence.transactions

    private val list by lazy {
        ListJobApplicationsByActionGroupUseCase.ListJobApplicationsByActionGroup(
            repository,
            transactions,
            clock,
            policy,
            grouping,
        )
    }

    private val show by lazy {
        ShowJobApplicationDetailsUseCase.ShowJobApplicationDetails(repository, transactions, clock, policy)
    }

    private val changeStatus by lazy {
        ChangeJobApplicationStatusUseCase.ChangeJobApplicationStatus(
            repository,
            transactions,
            clock,
            platform.ids,
            publisher,
            policy,
        )
    }

    private val schedule by lazy {
        ScheduleJobInterviewUseCase.ScheduleJobInterview(repository, transactions, clock, platform.ids, policy)
    }

    private val changeCompany by lazy {
        ChangeJobApplicationCompanyUseCase.ChangeJobApplicationCompany(repository, transactions, clock, policy)
    }

    /**
     * The applications of an account, for the modules that prepare for an interview, plan the next step, or attach a
     * résumé.
     */
    public val query: JobApplicationQuery by lazy { PublishedJobApplicationQuery(repository, clock, policy) }

    /**
     * Where `resume` writes that a résumé was built for the application of a vacancy.
     */
    public val resumeBuiltHistory: ResumeBuiltHistoryCommand by lazy {
        PublishedResumeBuiltHistoryCommand(repository, platform.ids)
    }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = JobApplicationsRoutesFactory()
        listOf(
            factory.listing(list),
            factory.detail(show),
            factory.status(changeStatus),
            factory.interview(schedule),
            factory.company(changeCompany),
        )
    }

    /**
     * What this module answers when other modules say something happened: a saved vacancy opens its application, the
     * requirements of a vacancy copy its employer, and a deleted account is forgotten.
     */
    public val subscribers: List<EventSubscriber<*>> by lazy {
        listOf(
            CreateJobApplicationOnVacancySavedSubscriber(repository, platform.ids),
            CopyEmployerOnVacancyRequirementsExtractedSubscriber(repository),
            EraseJobApplicationsOnAccountDeletedSubscriber(repository),
        )
    }

    override fun toString(): String = "JobApplicationsWiring"
}
