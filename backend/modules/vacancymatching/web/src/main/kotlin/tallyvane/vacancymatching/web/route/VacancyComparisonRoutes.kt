package tallyvane.vacancymatching.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonOutcome
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonRequest
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonUseCase
import tallyvane.vacancymatching.web.problem.ShowVacancyComparisonProblems
import tallyvane.vacancymatching.web.response.VacancyComparisonHttpResponses
import kotlin.uuid.Uuid

/**
 * `GET /vacancy-comparison/{vacancy}`: the stored comparison of the signed-in person's vacancy. Only reads: it never
 * asks the model, and an outdated comparison is shown as outdated.
 */
internal class VacancyComparisonRoutes(
    private val show: ShowVacancyComparisonUseCase,
    private val problems: ShowVacancyComparisonProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/vacancy-comparison")

    override fun install(route: Route) {
        route.get("/{vacancy}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val vacancyId = call.parameters["vacancy"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ShowVacancyComparisonRequest(Requester(call).account(), vacancyId)
            when (val outcome = show.show(request)) {
                is ShowVacancyComparisonOutcome.Shown ->
                    call.respond(VacancyComparisonHttpResponses().screen(outcome.screen))

                is ShowVacancyComparisonOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "VacancyComparisonRoutes"
}
