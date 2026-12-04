package tallyvane.resumecontacts.web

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
import tallyvane.resumecontacts.application.PhoneNumberReaderFake
import tallyvane.resumecontacts.application.ResumeContactDetailsRepositoryFake
import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsUseCase
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsUseCase
import tallyvane.resumecontacts.web.factory.ResumeContactsRoutesFactory
import kotlin.time.Instant

/**
 * The contact details routes over the real use cases and an in-memory repository, behind the real edge.
 */
class ResumeContactDetailsRoutesHarness(phoneAnswers: Map<String, PhoneNumberReading> = emptyMap()) {
    val repository = ResumeContactDetailsRepositoryFake()

    private val transactions = TransactionRunnerFake()

    private val routes = ResumeContactsRoutesFactory()

    private val show: ShowResumeContactDetailsUseCase =
        ShowResumeContactDetailsUseCase.ShowResumeContactDetails(repository, transactions)

    private val save: SaveResumeContactDetailsUseCase =
        SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
            repository,
            transactions,
            PhoneNumberReaderFake(phoneAnswers),
        )

    /**
     * Both routes, which share one base path, as the composition root mounts them.
     */
    fun modules(): List<RouteModule> =
        listOf(routes.resumeContactDetails(show), routes.savingResumeContactDetails(save))

    fun api(callers: Callers): Api = Api(
        routes = modules(),
        failures = FailureTranslator.Chained(emptyList()),
        trace = TraceHeader(IdGeneratorFake()),
        ledger = LedgerFake(TransactionRunnerFake(), ClockFake(Instant.parse("2026-12-03T09:00:00Z"))),
        callers = callers,
        surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
    )

    override fun toString(): String = "ResumeContactDetailsRoutesHarness"
}
