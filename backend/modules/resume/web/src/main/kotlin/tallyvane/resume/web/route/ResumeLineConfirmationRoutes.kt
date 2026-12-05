package tallyvane.resume.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceOutcome
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceRequest
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceUseCase
import tallyvane.resume.web.problem.ConfirmResumeLineAsNewExperienceProblems
import tallyvane.resume.web.request.TailoredResumeLineTextHttpRequest
import tallyvane.resume.web.response.TailoredResumeHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /resume-line-confirmations/{id}`: keeps the words of the person as new experience and saves the line with the
 * facts they gave. A refusal keeps the line as it was, and the words are kept as not yet read when the model fails.
 */
internal class ResumeLineConfirmationRoutes(
    private val confirm: ConfirmResumeLineAsNewExperienceUseCase,
    private val problems: ConfirmResumeLineAsNewExperienceProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-line-confirmations")

    override fun install(route: Route) {
        route.post("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<TailoredResumeLineTextHttpRequest>()
            val lineId = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ConfirmResumeLineAsNewExperienceRequest(Requester(call).account(), lineId, body.text)
            when (val outcome = confirm.confirm(request)) {
                is ConfirmResumeLineAsNewExperienceOutcome.Saved ->
                    call.respond(TailoredResumeHttpResponses().saved(outcome.line))

                is ConfirmResumeLineAsNewExperienceOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeLineConfirmationRoutes"
}
