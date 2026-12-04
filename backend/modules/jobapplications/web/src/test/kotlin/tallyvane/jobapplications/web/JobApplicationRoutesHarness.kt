package tallyvane.jobapplications.web

import tallyvane.jobapplications.application.EventPublisherFake
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyUseCase
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupUseCase
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewUseCase
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsUseCase
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusUseCase
import tallyvane.jobapplications.domain.grouping.JobApplicationGroupingPolicy
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.jobapplications.web.factory.JobApplicationsRoutesFactory
import tallyvane.platform.http.APP_ORIGIN
import tallyvane.platform.http.Api
import tallyvane.platform.http.Callers
import tallyvane.platform.http.RouteModule
import tallyvane.platform.http.Surfaces
import tallyvane.platform.http.TraceHeader
import tallyvane.platform.http.problems.FailureTranslator
import tallyvane.platform.idempotency.LedgerFake
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Instant

/**
 * The application routes over the real use cases and in-memory fakes of every port, behind the real edge.
 */
class JobApplicationRoutesHarness {
    val applications = JobApplicationRepositoryFake()

    private val transactions = TransactionRunnerFake()
    private val events = EventPublisherFake()
    private val clock = ClockFake(AT)
    private val ids = IdGeneratorFake()
    private val policy = SilentEmployerPolicy()
    private val routes = JobApplicationsRoutesFactory()

    private val list: ListJobApplicationsByActionGroupUseCase =
        ListJobApplicationsByActionGroupUseCase.ListJobApplicationsByActionGroup(
            applications,
            transactions,
            clock,
            policy,
            JobApplicationGroupingPolicy(),
        )

    private val show: ShowJobApplicationDetailsUseCase =
        ShowJobApplicationDetailsUseCase.ShowJobApplicationDetails(applications, transactions, clock, policy)

    private val changeStatus: ChangeJobApplicationStatusUseCase =
        ChangeJobApplicationStatusUseCase.ChangeJobApplicationStatus(
            applications,
            transactions,
            clock,
            ids,
            events,
            policy,
        )

    private val schedule: ScheduleJobInterviewUseCase =
        ScheduleJobInterviewUseCase.ScheduleJobInterview(applications, transactions, clock, ids, policy)

    private val changeCompany: ChangeJobApplicationCompanyUseCase =
        ChangeJobApplicationCompanyUseCase.ChangeJobApplicationCompany(applications, transactions, clock, policy)

    /**
     * Every route of the module, as the composition root mounts them.
     */
    fun modules(): List<RouteModule> = listOf(
        routes.listing(list),
        routes.detail(show),
        routes.status(changeStatus),
        routes.interview(schedule),
        routes.company(changeCompany),
    )

    fun api(callers: Callers): Api = Api(
        routes = modules(),
        failures = FailureTranslator.Chained(emptyList()),
        trace = TraceHeader(IdGeneratorFake()),
        ledger = LedgerFake(TransactionRunnerFake(), ClockFake(AT)),
        callers = callers,
        surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
    )

    override fun toString(): String = "JobApplicationRoutesHarness"

    companion object {
        val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
    }
}
