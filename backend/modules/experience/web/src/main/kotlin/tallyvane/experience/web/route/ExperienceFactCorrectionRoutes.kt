package tallyvane.experience.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactOutcome
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactRequest
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactUseCase
import tallyvane.experience.web.problem.CorrectExperienceFactProblems
import tallyvane.experience.web.request.CorrectExperienceFactHttpRequest
import tallyvane.experience.web.response.ExperienceHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `POST /experience-fact-corrections`: replaces a fact of the signed-in person with what they say it should be.
 */
internal class ExperienceFactCorrectionRoutes(
    private val correct: CorrectExperienceFactUseCase,
    private val problems: CorrectExperienceFactProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/experience-fact-corrections")

    override fun install(route: Route) {
        route.post {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<CorrectExperienceFactHttpRequest>()
            val factId = Uuid.parseOrNull(body.factId) ?: Uuid.NIL
            val request = CorrectExperienceFactRequest(Requester(call).account(), factId, body.words)
            when (val outcome = correct.correct(request)) {
                is CorrectExperienceFactOutcome.Corrected -> call.respond(ExperienceHttpResponses().fact(outcome.fact))
                is CorrectExperienceFactOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ExperienceFactCorrectionRoutes"
}
