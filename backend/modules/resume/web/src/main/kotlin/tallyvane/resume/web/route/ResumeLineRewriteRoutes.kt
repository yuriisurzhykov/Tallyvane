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
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionRequest
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionUseCase
import tallyvane.resume.web.problem.RewriteResumeLineByInstructionProblems
import tallyvane.resume.web.request.TailoredResumeLineInstructionHttpRequest
import tallyvane.resume.web.response.TailoredResumeHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /resume-line-rewrites/{id}`: rewrites one line of the signed-in person's resume by the instruction given.
 * Answers like the edit of a line: kept, or refused until the numbers and names it adds are confirmed.
 */
internal class ResumeLineRewriteRoutes(
    private val rewrite: RewriteResumeLineByInstructionUseCase,
    private val problems: RewriteResumeLineByInstructionProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-line-rewrites")

    override fun install(route: Route) {
        route.post("/{id}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<TailoredResumeLineInstructionHttpRequest>()
            val lineId = call.parameters["id"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = RewriteResumeLineByInstructionRequest(Requester(call).account(), lineId, body.instruction)
            when (val outcome = rewrite.rewrite(request)) {
                is RewriteResumeLineByInstructionOutcome.Saved ->
                    call.respond(TailoredResumeHttpResponses().saved(outcome.line))

                is RewriteResumeLineByInstructionOutcome.NeedsConfirmation ->
                    call.respond(TailoredResumeHttpResponses().needsConfirmation(outcome.unconfirmed))

                is RewriteResumeLineByInstructionOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeLineRewriteRoutes"
}
