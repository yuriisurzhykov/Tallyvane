package tallyvane.jobpreferences.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesOutcome
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesRequest
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesUseCase
import tallyvane.jobpreferences.web.response.JobSearchPreferencesHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule

/**
 * `GET /job-search-preferences`: the job preferences of the signed-in person, never cached.
 */
internal class JobSearchPreferencesRoutes(private val show: ShowJobSearchPreferencesUseCase) : RouteModule {
    override val basePath: BasePath = BasePath("/job-search-preferences")

    override fun install(route: Route) {
        route.get {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            when (val outcome = show.show(ShowJobSearchPreferencesRequest(Requester(call).account()))) {
                is ShowJobSearchPreferencesOutcome.Shown ->
                    call.respond(JobSearchPreferencesHttpResponses().of(outcome.preferences))
            }
        }
    }

    override fun toString(): String = "JobSearchPreferencesRoutes"
}
