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
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyOutcome
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyRequest
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyUseCase
import tallyvane.resume.web.problem.BuildResumeForVacancyProblems
import tallyvane.resume.web.request.TailoredResumeBuildHttpRequest
import tallyvane.resume.web.response.TailoredResumeHttpResponses
import kotlin.uuid.Uuid

/**
 * `POST /resumes`: builds the resume of the signed-in person's vacancy and keeps it. Answers with the resume screen, as
 * `GET /tailored-resume/{vacancy}` does; a refusal keeps nothing.
 */
internal class ResumeBuildingRoutes(
    private val build: BuildResumeForVacancyUseCase,
    private val problems: BuildResumeForVacancyProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resumes")

    override fun install(route: Route) {
        route.post {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<TailoredResumeBuildHttpRequest>()
            val vacancyId = body.vacancyId.let(Uuid::parseOrNull) ?: Uuid.NIL
            val request = BuildResumeForVacancyRequest(Requester(call).account(), vacancyId)
            when (val outcome = build.build(request)) {
                is BuildResumeForVacancyOutcome.Built ->
                    call.respond(TailoredResumeHttpResponses().of(outcome.screen))

                is BuildResumeForVacancyOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "ResumeBuildingRoutes"
}
