package tallyvane.experience.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.ADA
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.SESSION
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp

private const val PATH = "/api/v1/work-experience"

class WorkExperienceRoutesSpec :
    StringSpec({
        "answers 200 with the workplaces and the facts that have none, never cached" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                harness.told("I rewrote billing", ADA, "Acme")
                harness.told("I mentored two people", ADA)
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = client.get(PATH) { fromApp() }

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                val body = answer.bodyAsText()
                body shouldContain "\"company\":\"Acme\",\"started_month\":\"2021-06\""
                body shouldContain "\"without_workplace\":[{"
                body shouldContain "\"channel\":\"voice\""
            }
        }

        "answers 200 with empty lists when nothing was told" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                client.get(PATH) { fromApp() }.bodyAsText() shouldBe "{\"workplaces\":[],\"without_workplace\":[]}"
            }
        }

        "is closed to a request with no session" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                application { harness.api(Callers.Anonymous()).install(this) }

                client.get(PATH) { fromApp() }.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    })
