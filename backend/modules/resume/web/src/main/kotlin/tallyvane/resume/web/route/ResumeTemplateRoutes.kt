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
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateOutcome
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateRequest
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateUseCase
import tallyvane.resume.web.problem.ChooseResumeTemplateProblems
import tallyvane.resume.web.request.TailoredResumeTemplateHttpRequest
import tallyvane.resume.web.response.TailoredResumeHttpResponses
import kotlin.uuid.Uuid

/**
 * `PUT /resume-template/{vacancy}`: chooses the layout of the signed-in person's resume. Answers with the key of the
 * chosen template; a frozen resume keeps the layout it had.
 */
internal class ResumeTemplateRoutes(
    private val choose: ChooseResumeTemplateUseCase,
    private val problems: ChooseResumeTemplateProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-template")

    override fun install(route: Route) {
        route.put("/{vacancy}") {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<TailoredResumeTemplateHttpRequest>()
            val vacancyId = call.parameters["vacancy"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = ChooseResumeTemplateRequest(Requester(call).account(), vacancyId, body.template)
            when (val outcome = choose.choose(request)) {
                is ChooseResumeTemplateOutcome.Chosen ->
                    call.respond(TailoredResumeHttpResponses().chosen(outcome.template.key))

                is ChooseResumeTemplateOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeTemplateRoutes"
}
