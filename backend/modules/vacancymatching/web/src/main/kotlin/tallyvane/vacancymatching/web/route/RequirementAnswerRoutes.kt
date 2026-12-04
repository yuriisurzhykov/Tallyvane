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
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionRequest
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.web.problem.AnswerUncoveredRequirementQuestionProblems
import tallyvane.vacancymatching.web.request.RequirementAnswerHttpRequest
import tallyvane.vacancymatching.web.response.VacancyComparisonHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /requirement-answers/{requirement}`: keeps what the person says about a requirement that is still open, and
 * answers with the comparison as it stands and the follow-up question about a new fact, when one is owed.
 */
internal class RequirementAnswerRoutes(
    private val answer: AnswerUncoveredRequirementQuestionUseCase,
    private val problems: AnswerUncoveredRequirementQuestionProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/requirement-answers")

    override fun install(route: Route) {
        route.post("/{requirement}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<RequirementAnswerHttpRequest>()
            val target = RequirementTarget(identifier(body.vacancyId), identifier(call.parameters["requirement"]))
            val request = AnswerUncoveredRequirementQuestionRequest(
                Requester(call).account(),
                target,
                body.words,
                body.channel,
            )
            when (val outcome = answer.answer(request)) {
                is AnswerUncoveredRequirementQuestionOutcome.Answered -> call.respond(
                    VacancyComparisonHttpResponses().screen(outcome.screen, outcome.followUp),
                )

                is AnswerUncoveredRequirementQuestionOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    private fun identifier(text: String?): Uuid = text?.let(Uuid::parseOrNull) ?: Uuid.NIL

    override fun toString(): String = "RequirementAnswerRoutes"
}
