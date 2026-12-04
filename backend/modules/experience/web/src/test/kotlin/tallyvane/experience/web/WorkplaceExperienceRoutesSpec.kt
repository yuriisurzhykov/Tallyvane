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
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.EVE
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.SESSION
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp

private const val PATH = "/api/v1/workplace-experience"
private const val WORDS = "I rewrote billing"

class WorkplaceExperienceRoutesSpec :
    StringSpec({
        "answers 200 with the person's words and the quoted places, never cached" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                harness.told(WORDS, ADA, "Acme")
                val workplace = harness.workplaces.ofAccount(ADA).single().id()
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = client.get("$PATH/$workplace") { fromApp() }

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                val body = answer.bodyAsText()
                body shouldContain "\"words\":\"$WORDS\""
                body shouldContain "\"highlights\":[{\"start\":0,\"end\":${WORDS.length}}]"
                body shouldContain "\"said_at\":\"2026-12-04T09:00:00Z\""
            }
        }

        "answers 404 for another account's workplace and for what is not an identifier" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                harness.told(WORDS, EVE, "Acme")
                val hers = harness.workplaces.ofAccount(EVE).single().id()
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                listOf("$hers", "not-an-id").forEach { id ->
                    val answer = client.get("$PATH/$id") { fromApp() }

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "This workplace was not found."
                }
            }
        }

        "is closed to a request with no session" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                application { harness.api(Callers.Anonymous()).install(this) }

                client.get("$PATH/not-an-id") { fromApp() }.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    })
