package tallyvane.resume.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyOutcome
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyRequest
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyUseCase
import tallyvane.resume.web.problem.ShowResumeForVacancyProblems
import tallyvane.resume.web.response.TailoredResumeHttpResponses
import kotlin.uuid.Uuid

/**
 * `GET /tailored-resume/{vacancy}`: the resume of the signed-in person's vacancy as it is kept. Only reads; it never
 * asks the model.
 */
internal class ResumeRoutes(
    private val show: ShowResumeForVacancyUseCase,
    private val problems: ShowResumeForVacancyProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/tailored-resume")

    override fun install(route: Route) {
        route.get("/{vacancy}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val vacancyId = call.parameters["vacancy"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ShowResumeForVacancyRequest(Requester(call).account(), vacancyId)
            when (val outcome = show.show(request)) {
                is ShowResumeForVacancyOutcome.Shown ->
                    call.respond(TailoredResumeHttpResponses().of(outcome.screen))

                is ShowResumeForVacancyOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeRoutes"
}
