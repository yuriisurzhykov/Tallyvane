package tallyvane.jobpreferences.web

import tallyvane.jobpreferences.application.JobSearchPreferencesRepositoryFake
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesUseCase
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesUseCase
import tallyvane.jobpreferences.web.factory.JobPreferencesRoutesFactory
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
 * The job preferences routes over the real use cases and an in-memory repository, behind the real edge.
 */
class JobPreferencesRoutesHarness {
    val repository = JobSearchPreferencesRepositoryFake()

    private val transactions = TransactionRunnerFake()

    private val routes = JobPreferencesRoutesFactory()

    private val show: ShowJobSearchPreferencesUseCase =
        ShowJobSearchPreferencesUseCase.ShowJobSearchPreferences(repository, transactions)

    private val save: SaveJobSearchPreferencesUseCase =
        SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(repository, transactions)

    /**
     * Both routes, which share one base path, as the composition root mounts them.
     */
    fun modules(): List<RouteModule> =
        listOf(routes.jobSearchPreferences(show), routes.savingJobSearchPreferences(save))

    fun api(callers: Callers): Api = Api(
        routes = modules(),
        failures = FailureTranslator.Chained(emptyList()),
        trace = TraceHeader(IdGeneratorFake()),
        ledger = LedgerFake(TransactionRunnerFake(), ClockFake(Instant.parse("2026-12-03T09:00:00Z"))),
        callers = callers,
        surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
    )

    override fun toString(): String = "JobPreferencesRoutesHarness"
}
