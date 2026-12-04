package tallyvane.vacancies.web.route

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Refused
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkOutcome
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkRequest
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkUseCase
import tallyvane.vacancies.web.problem.SaveVacancyFromTextOrLinkProblems
import tallyvane.vacancies.web.request.SaveVacancyHttpRequest
import tallyvane.vacancies.web.response.SavedVacancyHttpResponse

/**
 * `POST /vacancies`: keeps a vacancy the person pasted or linked to. `201` for a new vacancy, `200` when the same text
 * was already kept.
 */
internal class VacancySavingRoutes(
    private val save: SaveVacancyFromTextOrLinkUseCase,
    private val problems: SaveVacancyFromTextOrLinkProblems,
) : RouteModule {
    override val basePath: BasePath = BasePath("/vacancies")

    override fun install(route: Route) {
        route.post {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            val body = call.receive<SaveVacancyHttpRequest>()
            val request = SaveVacancyFromTextOrLinkRequest(Requester(call).account(), body.textOrLink)
            when (val outcome = save.save(request)) {
                is SaveVacancyFromTextOrLinkOutcome.Saved -> call.respond(
                    HttpStatusCode.Created,
                    SavedVacancyHttpResponse(outcome.vacancyId.toString(), alreadySaved = false),
                )
                is SaveVacancyFromTextOrLinkOutcome.AlreadySaved -> call.respond(
                    SavedVacancyHttpResponse(outcome.vacancyId.toString(), alreadySaved = true),
                )
                is SaveVacancyFromTextOrLinkOutcome.Failed -> call.respond(Refused(outcome, problems))
            }
        }
    }

    override fun toString(): String = "VacancySavingRoutes"
}
