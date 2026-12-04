package tallyvane.journal.web

import io.ktor.http.HttpHeaders
import io.ktor.server.application.call
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.identity.contract.AccountId
import tallyvane.journal.application.ShowSecurityActivitySummaryOutcome
import tallyvane.journal.application.ShowSecurityActivitySummaryUseCase
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.Requester
import tallyvane.platform.http.RouteModule

/**
 * The count of notable things on the signed-in person's account over the last thirty days (ADR-083).
 *
 * ```
 * GET /api/v1/security-activity-summary   how many notable entries, and over how many days
 * ```
 *
 * Closed to everyone but a signed-in person, and it counts nobody's entries but theirs: the account is the one the
 * edge found. Never cached, for the same reason the journal is not.
 */
internal class SecurityActivitySummaryRoutes(private val summary: ShowSecurityActivitySummaryUseCase) : RouteModule {
    override val basePath: BasePath = BasePath("/security-activity-summary")

    override fun install(route: Route) {
        route.get {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            when (val outcome = summary.summarize(AccountId(Requester(call).account()))) {
                is ShowSecurityActivitySummaryOutcome.Summarized -> call.respond(
                    SecurityActivitySummaryHttpResponse(outcome.notableCount, outcome.days),
                )
            }
        }
    }

    override fun toString(): String = "SecurityActivitySummaryRoutes"
}
