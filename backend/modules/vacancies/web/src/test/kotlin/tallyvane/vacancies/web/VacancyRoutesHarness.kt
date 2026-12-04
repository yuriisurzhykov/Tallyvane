package tallyvane.vacancies.web

import tallyvane.catalog.contract.RoleTrack
import tallyvane.catalog.contract.SkillCatalog
import tallyvane.catalog.contract.SkillName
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
import tallyvane.vacancies.application.EventPublisherFake
import tallyvane.vacancies.application.VacancyPageFetcherFake
import tallyvane.vacancies.application.VacancyRepositoryFake
import tallyvane.vacancies.application.VacancyRequirementExtractorFake
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsUseCase
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkUseCase
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsUseCase
import tallyvane.vacancies.web.factory.VacanciesRoutesFactory
import kotlin.time.Instant

/**
 * The vacancy routes over the real use cases and in-memory fakes of every port, behind the real edge.
 */
class VacancyRoutesHarness(
    val pages: VacancyPageFetcherFake = VacancyPageFetcherFake(VacancyPageOutcome.Unreadable()),
    val extractor: VacancyRequirementExtractorFake =
        VacancyRequirementExtractorFake(VacancyExtractionOutcome.Unavailable()),
) {
    val vacancies = VacancyRepositoryFake()

    private val transactions = TransactionRunnerFake()
    private val ids = IdGeneratorFake()
    private val clock = ClockFake(AT)
    private val events = EventPublisherFake()
    private val routes = VacanciesRoutesFactory()

    private val save: SaveVacancyFromTextOrLinkUseCase =
        SaveVacancyFromTextOrLinkUseCase.SaveVacancyFromTextOrLink(vacancies, pages, transactions, ids, clock, events)

    private val extract: ExtractVacancyRequirementsUseCase =
        ExtractVacancyRequirementsUseCase.ExtractVacancyRequirements(
            vacancies,
            extractor,
            HarnessCatalog,
            transactions,
            ids,
            clock,
            events,
        )

    private val show: ShowVacancyWithRequirementsUseCase =
        ShowVacancyWithRequirementsUseCase.ShowVacancyWithRequirements(vacancies, transactions)

    /**
     * Every route of the module, as the composition root mounts them.
     */
    fun modules(): List<RouteModule> = listOf(
        routes.savingVacancy(save),
        routes.requirementExtraction(extract),
        routes.vacancy(show),
    )

    fun api(callers: Callers): Api = Api(
        routes = modules(),
        failures = FailureTranslator.Chained(emptyList()),
        trace = TraceHeader(IdGeneratorFake()),
        ledger = LedgerFake(TransactionRunnerFake(), ClockFake(AT)),
        callers = callers,
        surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
    )

    override fun toString(): String = "VacancyRoutesHarness"

    private companion object {
        val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

        // One skill is enough for the routes: the requirement tests only need `kotlin` to be credited.
        val HarnessCatalog = object : SkillCatalog {
            override fun skills(): List<SkillName> = listOf(SkillName("kotlin", "Kotlin"))

            override fun roles(): List<RoleTrack> = emptyList()

            override fun role(slug: String): RoleTrack? = null
        }
    }
}
