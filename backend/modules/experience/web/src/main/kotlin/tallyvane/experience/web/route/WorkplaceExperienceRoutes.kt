package tallyvane.experience.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesOutcome
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesRequest
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesUseCase
import tallyvane.experience.web.problem.ShowWorkplaceExperienceEntriesProblems
import tallyvane.experience.web.response.ExperienceHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `GET /workplace-experience/{id}`: the signed-in person's own words behind one workplace, never cached.
 */
internal class WorkplaceExperienceRoutes(
    private val show: ShowWorkplaceExperienceEntriesUseCase,
    private val problems: ShowWorkplaceExperienceEntriesProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/workplace-experience")

    override fun install(route: Route) {
        route.get("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val id = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ShowWorkplaceExperienceEntriesRequest(Requester(call).account(), id)
            when (val outcome = show.show(request)) {
                is ShowWorkplaceExperienceEntriesOutcome.Shown ->
                    call.respond(ExperienceHttpResponses().entries(outcome.entries))

                is ShowWorkplaceExperienceEntriesOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "WorkplaceExperienceRoutes"
}
