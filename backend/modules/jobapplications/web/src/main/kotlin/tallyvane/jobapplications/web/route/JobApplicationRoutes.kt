package tallyvane.jobapplications.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsOutcome
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsRequest
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsUseCase
import tallyvane.jobapplications.web.problem.ShowJobApplicationDetailsProblems
import tallyvane.jobapplications.web.response.JobApplicationHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `GET /job-application/{id}`: one application of the signed-in person with its history, never cached.
 */
internal class JobApplicationRoutes(
    private val show: ShowJobApplicationDetailsUseCase,
    private val problems: ShowJobApplicationDetailsProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/job-application")

    override fun install(route: Route) {
        route.get("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val id = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ShowJobApplicationDetailsRequest(Requester(call).account(), id)
            when (val outcome = show.show(request)) {
                is ShowJobApplicationDetailsOutcome.Shown ->
                    call.respond(JobApplicationHttpResponses().of(outcome.details))
                is ShowJobApplicationDetailsOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "JobApplicationRoutes"
}
