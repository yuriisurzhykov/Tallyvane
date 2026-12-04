package tallyvane.vacancies.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsOutcome
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsRequest
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsUseCase
import tallyvane.vacancies.web.problem.ShowVacancyWithRequirementsProblems
import tallyvane.vacancies.web.response.VacancyHttpResponses
import kotlin.uuid.Uuid

/**
 * `GET /vacancy/{id}`: one saved vacancy of the signed-in person, with its requirements, never cached.
 */
internal class VacancyRoutes(
    private val show: ShowVacancyWithRequirementsUseCase,
    private val problems: ShowVacancyWithRequirementsProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/vacancy")

    override fun install(route: Route) {
        route.get("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val id = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ShowVacancyWithRequirementsRequest(Requester(call).account(), id)
            when (val outcome = show.show(request)) {
                is ShowVacancyWithRequirementsOutcome.Shown -> call.respond(VacancyHttpResponses().of(outcome.vacancy))
                is ShowVacancyWithRequirementsOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "VacancyRoutes"
}
