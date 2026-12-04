package tallyvane.jobapplications.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.put
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewOutcome
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewRequest
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewUseCase
import tallyvane.jobapplications.web.problem.ScheduleJobInterviewProblems
import tallyvane.jobapplications.web.request.ScheduleJobInterviewHttpRequest
import tallyvane.jobapplications.web.response.JobApplicationHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `PUT /job-application-interview/{id}`: sets the interview of an application of the signed-in person, and answers
 * with the application as it now stands.
 */
internal class JobInterviewRoutes(
    private val schedule: ScheduleJobInterviewUseCase,
    private val problems: ScheduleJobInterviewProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/job-application-interview")

    override fun install(route: Route) {
        route.put("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<ScheduleJobInterviewHttpRequest>()
            val id = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ScheduleJobInterviewRequest(Requester(call).account(), id, body.at, body.zone)
            when (val outcome = schedule.schedule(request)) {
                is ScheduleJobInterviewOutcome.Scheduled ->
                    call.respond(JobApplicationHttpResponses().of(outcome.details))
                is ScheduleJobInterviewOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "JobInterviewRoutes"
}
