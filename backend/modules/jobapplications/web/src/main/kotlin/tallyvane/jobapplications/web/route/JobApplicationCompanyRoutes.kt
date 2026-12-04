package tallyvane.jobapplications.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.put
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyOutcome
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyRequest
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyUseCase
import tallyvane.jobapplications.web.problem.ChangeJobApplicationCompanyProblems
import tallyvane.jobapplications.web.request.ChangeJobApplicationCompanyHttpRequest
import tallyvane.jobapplications.web.response.JobApplicationHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `PUT /job-application-company/{id}`: sets the company the person types for an application of the signed-in person,
 * and answers with the application as it now stands.
 */
internal class JobApplicationCompanyRoutes(
    private val change: ChangeJobApplicationCompanyUseCase,
    private val problems: ChangeJobApplicationCompanyProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/job-application-company")

    override fun install(route: Route) {
        route.put("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<ChangeJobApplicationCompanyHttpRequest>()
            val id = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ChangeJobApplicationCompanyRequest(Requester(call).account(), id, body.company)
            when (val outcome = change.change(request)) {
                is ChangeJobApplicationCompanyOutcome.Changed ->
                    call.respond(JobApplicationHttpResponses().of(outcome.details))
                is ChangeJobApplicationCompanyOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "JobApplicationCompanyRoutes"
}
