package tallyvane.resume.web.route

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
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome
import tallyvane.resume.application.usecase.edit.EditResumeLineTextRequest
import tallyvane.resume.application.usecase.edit.EditResumeLineTextUseCase
import tallyvane.resume.web.problem.EditResumeLineTextProblems
import tallyvane.resume.web.request.TailoredResumeLineTextHttpRequest
import tallyvane.resume.web.response.TailoredResumeHttpResponses
import kotlin.uuid.Uuid

/**
 * `PUT /resume-line/{id}`: replaces the text of one line of the signed-in person's resume. Answers `saved: false` with
 * the numbers and names to confirm when the text says something no fact gives; nothing is kept then.
 */
internal class ResumeLineEditingRoutes(
    private val edit: EditResumeLineTextUseCase,
    private val problems: EditResumeLineTextProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-line")

    override fun install(route: Route) {
        route.put("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<TailoredResumeLineTextHttpRequest>()
            val lineId = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = EditResumeLineTextRequest(Requester(call).account(), lineId, body.text)
            when (val outcome = edit.edit(request)) {
                is EditResumeLineTextOutcome.Saved ->
                    call.respond(TailoredResumeHttpResponses().saved(outcome.line))

                is EditResumeLineTextOutcome.NeedsConfirmation ->
                    call.respond(TailoredResumeHttpResponses().needsConfirmation(outcome.unconfirmed))

                is EditResumeLineTextOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeLineEditingRoutes"
}
