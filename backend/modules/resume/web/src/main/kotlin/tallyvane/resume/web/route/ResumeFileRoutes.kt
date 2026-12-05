package tallyvane.resume.web.route

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.platform.http.download.FileAttachmentResponse
import tallyvane.resume.application.usecase.download.DownloadResumeFileOutcome
import tallyvane.resume.application.usecase.download.DownloadResumeFileRequest
import tallyvane.resume.application.usecase.download.DownloadResumeFileUseCase
import tallyvane.resume.web.problem.DownloadResumeFileProblems
import kotlin.uuid.Uuid

/**
 * `GET /resume-file/{vacancy}?format=pdf|word`: the resume of the signed-in person's vacancy as a file to
 * save. The file is sent as an attachment, which sets its own `no-store` header, so only a refusal sets it here.
 */
internal class ResumeFileRoutes(
    private val download: DownloadResumeFileUseCase,
    private val problems: DownloadResumeFileProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/resume-file")

    override fun install(route: Route) {
        route.get("/{vacancy}") {
            val vacancyId = call.parameters["vacancy"]?.let(Uuid::parseOrNull) ?: Uuid.NIL
            val format = call.request.queryParameters[FORMAT].orEmpty()
            val request = DownloadResumeFileRequest(Requester(call).account(), vacancyId, format)
            when (val outcome = download.download(request)) {
                is DownloadResumeFileOutcome.Ready -> FileAttachmentResponse(
                    outcome.fileName,
                    ContentType.parse(outcome.contentType),
                    outcome.bytes,
                ).sendTo(call)

                is DownloadResumeFileOutcome.Failed -> {
                    call.response.header(HttpHeaders.CacheControl, "no-store")
                    call.respond(Refused(outcome, problems))
                }
            }
        }
    }

    override fun toString(): String = "ResumeFileRoutes"

    private companion object {
        const val FORMAT = "format"
    }
}
