package tallyvane.jobpreferences.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.put
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesOutcome
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesRequest
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesUseCase
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.web.problem.SaveJobSearchPreferencesProblems
import tallyvane.jobpreferences.web.request.JobSearchPreferencesHttpRequest
import tallyvane.jobpreferences.web.response.JobSearchPreferencesHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule

/**
 * `PUT /job-search-preferences`: replaces the job preferences of the signed-in person. `422` names the fields that
 * are refused; a refusal keeps nothing.
 */
internal class JobSearchPreferencesSavingRoutes(
    private val save: SaveJobSearchPreferencesUseCase,
    private val problems: SaveJobSearchPreferencesProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/job-search-preferences")

    override fun install(route: Route) {
        route.put {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<JobSearchPreferencesHttpRequest>()
            val request = SaveJobSearchPreferencesRequest(
                Requester(call).account(),
                body.salaryFromCents,
                JobSearchPreferenceLists(body.regions, body.positions),
            )
            when (val outcome = save.save(request)) {
                is SaveJobSearchPreferencesOutcome.Saved ->
                    call.respond(JobSearchPreferencesHttpResponses().of(outcome.preferences))
                is SaveJobSearchPreferencesOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "JobSearchPreferencesSavingRoutes"
}
