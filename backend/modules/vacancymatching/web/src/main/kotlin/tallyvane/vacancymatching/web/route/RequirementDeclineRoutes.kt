package tallyvane.vacancymatching.web.route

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
import tallyvane.vacancymatching.application.model.target.RequirementTarget
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionOutcome
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionRequest
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.web.problem.DeclineUncoveredRequirementQuestionProblems
import tallyvane.vacancymatching.web.request.RequirementDeclineHttpRequest
import tallyvane.vacancymatching.web.response.VacancyComparisonHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /requirement-declines/{requirement}`: declares that the person has no experience of a requirement, and answers
 * with the comparison as it stands. No model is asked.
 */
internal class RequirementDeclineRoutes(
    private val decline: DeclineUncoveredRequirementQuestionUseCase,
    private val problems: DeclineUncoveredRequirementQuestionProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/requirement-declines")

    override fun install(route: Route) {
        route.post("/{requirement}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<RequirementDeclineHttpRequest>()
            val target = RequirementTarget(identifier(body.vacancyId), identifier(call.parameters["requirement"]))
            val request = DeclineUncoveredRequirementQuestionRequest(Requester(call).account(), target)
            when (val outcome = decline.decline(request)) {
                is DeclineUncoveredRequirementQuestionOutcome.Declined ->
                    call.respond(VacancyComparisonHttpResponses().screen(outcome.screen))

                is DeclineUncoveredRequirementQuestionOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    private fun identifier(text: String?): Uuid = text?.let(Uuid::parseOrNull) ?: Uuid.NIL

    override fun toString(): String = "RequirementDeclineRoutes"
}
