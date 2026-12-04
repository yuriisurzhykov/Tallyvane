package tallyvane.resumecontacts.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsOutcome
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsRequest
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsUseCase
import tallyvane.resumecontacts.web.response.ResumeContactDetailsHttpResponses

/**
 * `GET /resume-contact-details`: the contact details of the signed-in person, never cached.
 */
internal class ResumeContactDetailsRoutes(private val show: ShowResumeContactDetailsUseCase) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-contact-details")

    override fun install(route: Route) {
        route.get {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            when (val outcome = show.show(ShowResumeContactDetailsRequest(Requester(call).account()))) {
                is ShowResumeContactDetailsOutcome.Shown ->
                    call.respond(ResumeContactDetailsHttpResponses().of(outcome.details))
            }
        }
    }

    override fun toString(): String = "ResumeContactDetailsRoutes"
}
