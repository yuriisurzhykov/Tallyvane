package tallyvane.resumecontacts.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.put
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsOutcome
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsRequest
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsUseCase
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import tallyvane.resumecontacts.web.problem.SaveResumeContactDetailsProblems
import tallyvane.resumecontacts.web.request.ResumeContactDetailsHttpRequest
import tallyvane.resumecontacts.web.response.ResumeContactDetailsHttpResponses

/**
 * `PUT /resume-contact-details`: replaces the contact details of the signed-in person. `422` names the fields that
 * are refused; a refusal keeps nothing.
 */
internal class ResumeContactDetailsSavingRoutes(
    private val save: SaveResumeContactDetailsUseCase,
    private val problems: SaveResumeContactDetailsProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-contact-details")

    override fun install(route: Route) {
        route.put {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<ResumeContactDetailsHttpRequest>()
            val request = SaveResumeContactDetailsRequest(
                Requester(call).account(),
                ResumeContactFields(
                    name = body.name,
                    email = body.email,
                    phone = body.phone,
                    city = body.city,
                    address = body.address,
                    github = body.github,
                    linkedin = body.linkedin,
                ),
            )
            when (val outcome = save.save(request)) {
                is SaveResumeContactDetailsOutcome.Saved ->
                    call.respond(ResumeContactDetailsHttpResponses().of(outcome.details))
                is SaveResumeContactDetailsOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeContactDetailsSavingRoutes"
}
