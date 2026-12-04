package tallyvane.jobapplications.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupOutcome
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupRequest
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupUseCase
import tallyvane.jobapplications.domain.grouping.JobApplicationActionGroup
import tallyvane.jobapplications.web.response.JobApplicationHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule

/**
 * `GET /job-applications`: the applications of the signed-in person in three groups. `needsAction`, `awaiting` and
 * `closed` say how many of each group to show; a missing or unreadable number leaves the default in place.
 */
internal class JobApplicationListRoutes(private val list: ListJobApplicationsByActionGroupUseCase) : RouteModule {
    override val basePath: BasePath = BasePath("/job-applications")

    override fun install(route: Route) {
        route.get {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val query = call.request.queryParameters
            val shown = listOfNotNull(
                countOf(query["needsAction"])?.let { JobApplicationActionGroup.NeedsAction to it },
                countOf(query["awaiting"])?.let { JobApplicationActionGroup.AwaitingReply to it },
                countOf(query["closed"])?.let { JobApplicationActionGroup.Closed to it },
            ).toMap()
            val request = ListJobApplicationsByActionGroupRequest(
                Requester(call).account(),
                query["company"],
                shown,
            )
            when (val outcome = list.list(request)) {
                is ListJobApplicationsByActionGroupOutcome.Listed ->
                    call.respond(JobApplicationHttpResponses().ofList(outcome.list))
            }
        }
    }

    /**
     * The number of applications a group shows, when the query names a number of at least one.
     */
    private fun countOf(raw: String?): Int? = raw?.toIntOrNull()?.takeIf { it >= 1 }

    override fun toString(): String = "JobApplicationListRoutes"
}
