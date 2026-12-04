package tallyvane.vacancymatching.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceOutcome
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceRequest
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceUseCase
import tallyvane.vacancymatching.web.problem.CompareVacancyWithExperienceProblems
import tallyvane.vacancymatching.web.response.VacancyComparisonHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /vacancy-comparisons/{vacancy}`: opens the comparison of the vacancy with what the signed-in person has told.
 * The model is asked only when something changed since the stored comparison; otherwise the stored one is counted.
 * An identifier that is not one is answered like one that names nothing.
 */
internal class VacancyComparisonStartRoutes(
    private val compare: CompareVacancyWithExperienceUseCase,
    private val problems: CompareVacancyWithExperienceProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/vacancy-comparisons")

    override fun install(route: Route) {
        route.post("/{vacancy}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val vacancyId = call.parameters["vacancy"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = CompareVacancyWithExperienceRequest(Requester(call).account(), vacancyId)
            when (val outcome = compare.compare(request)) {
                is CompareVacancyWithExperienceOutcome.Compared ->
                    call.respond(VacancyComparisonHttpResponses().count(outcome.count))

                is CompareVacancyWithExperienceOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "VacancyComparisonStartRoutes"
}
