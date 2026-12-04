package tallyvane.jobapplications.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.put
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusOutcome
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusRequest
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusUseCase
import tallyvane.jobapplications.web.problem.ChangeJobApplicationStatusProblems
import tallyvane.jobapplications.web.request.ChangeJobApplicationStatusHttpRequest
import tallyvane.jobapplications.web.response.JobApplicationHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `PUT /job-application-status/{id}`: moves an application of the signed-in person to the status it names, and answers
 * with the application as it now stands.
 */
internal class JobApplicationStatusRoutes(
    private val change: ChangeJobApplicationStatusUseCase,
    private val problems: ChangeJobApplicationStatusProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/job-application-status")

    override fun install(route: Route) {
        route.put("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<ChangeJobApplicationStatusHttpRequest>()
            val id = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ChangeJobApplicationStatusRequest(Requester(call).account(), id, body.status)
            when (val outcome = change.change(request)) {
                is ChangeJobApplicationStatusOutcome.Changed ->
                    call.respond(JobApplicationHttpResponses().of(outcome.details))
                is ChangeJobApplicationStatusOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "JobApplicationStatusRoutes"
}
