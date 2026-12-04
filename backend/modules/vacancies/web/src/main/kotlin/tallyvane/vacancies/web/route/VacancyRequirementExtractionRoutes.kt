package tallyvane.vacancies.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsOutcome
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsRequest
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsUseCase
import tallyvane.vacancies.web.problem.ExtractVacancyRequirementsProblems
import tallyvane.vacancies.web.response.VacancyHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /vacancy-requirement-extractions/{vacancy}`: reads the requirements of a saved vacancy, once.
 */
internal class VacancyRequirementExtractionRoutes(
    private val extract: ExtractVacancyRequirementsUseCase,
    private val problems: ExtractVacancyRequirementsProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/vacancy-requirement-extractions")

    override fun install(route: Route) {
        route.post("/{vacancy}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val vacancy = call.parameters["vacancy"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ExtractVacancyRequirementsRequest(Requester(call).account(), vacancy)
            when (val outcome = extract.extract(request)) {
                is ExtractVacancyRequirementsOutcome.Extracted ->
                    call.respond(VacancyHttpResponses().of(outcome.vacancy))
                is ExtractVacancyRequirementsOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "VacancyRequirementExtractionRoutes"
}
