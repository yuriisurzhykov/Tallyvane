package tallyvane.experience.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import tallyvane.experience.application.usecase.record.ExperienceWordsSource
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsOutcome
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsRequest
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsUseCase
import tallyvane.experience.web.problem.RecordWorkExperienceFromWordsProblems
import tallyvane.experience.web.request.RecordWorkExperienceHttpRequest
import tallyvane.experience.web.response.ExperienceHttpResponses
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import kotlin.uuid.Uuid

/**
 * `POST /experience-entries`: records what the signed-in person says about their work. An identifier that is not one
 * is answered like one that names nothing.
 */
internal class ExperienceEntryRoutes(
    private val record: RecordWorkExperienceFromWordsUseCase,
    private val problems: RecordWorkExperienceFromWordsProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/experience-entries")

    override fun install(route: Route) {
        route.post {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<RecordWorkExperienceHttpRequest>()
            val request = request(Requester(call).account(), body)
            when (val outcome = record.record(request)) {
                is RecordWorkExperienceFromWordsOutcome.Recorded -> call.respond(
                    ExperienceHttpResponses().recorded(outcome.addedFacts, outcome.followUpQuestion),
                )

                is RecordWorkExperienceFromWordsOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    private fun request(account: Uuid, body: RecordWorkExperienceHttpRequest): RecordWorkExperienceFromWordsRequest =
        RecordWorkExperienceFromWordsRequest(
            account,
            body.words,
            ExperienceWordsSource(
                body.channel,
                body.answeringDetail,
                body.workplaceId?.let(::identifier),
                body.answeringEntryId?.let(::identifier),
            ),
        )

    private fun identifier(text: String): Uuid = Uuid.parseOrNull(text) ?: Uuid.NIL

    override fun toString(): String = "ExperienceEntryRoutes"
}
