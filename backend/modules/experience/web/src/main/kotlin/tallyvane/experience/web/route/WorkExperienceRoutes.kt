package tallyvane.experience.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewOutcome
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewRequest
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewUseCase
import tallyvane.experience.web.response.ExperienceHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule

/**
 * `GET /work-experience`: everything the signed-in person has told about their work, never cached.
 */
internal class WorkExperienceRoutes(private val show: ShowWorkExperienceOverviewUseCase) : RouteModule {
    override val basePath: BasePath = BasePath("/work-experience")

    override fun install(route: Route) {
        route.get {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val request = ShowWorkExperienceOverviewRequest(Requester(call).account())
            when (val outcome = show.show(request)) {
                is ShowWorkExperienceOverviewOutcome.Shown ->
                    call.respond(ExperienceHttpResponses().overview(outcome.overview))
            }
        }
    }

    override fun toString(): String = "WorkExperienceRoutes"
}
