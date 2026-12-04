package tallyvane.experience.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.ADA
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.SESSION
import tallyvane.experience.web.ExperienceRoutesHarness.Companion.posting
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import kotlin.uuid.Uuid

private const val OLD = "I led a team of five"
private const val NEW = "I led a team of seven"

private suspend fun ApplicationTestBuilder.correcting(factId: String, words: String = NEW): HttpResponse =
    posting("/api/v1/experience-fact-corrections", """{"fact_id":"$factId","words":"$words"}""")

// ADA has told one fact; [prepare] then says what the model hears in the correction.
private fun correction(
    words: String,
    status: HttpStatusCode,
    expected: String,
    prepare: ExperienceRoutesHarness.() -> Unit,
) {
    testApplication {
        val harness = ExperienceRoutesHarness()
        harness.told(OLD, ADA)
        val fact: Uuid = harness.facts.liveOfAccount(ADA).single().id()
        harness.prepare()
        application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

        val answer = correcting("$fact", words)

        answer.status shouldBe status
        answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
        answer.bodyAsText() shouldContain expected
    }
}

class ExperienceFactCorrectionRoutesSpec :
    StringSpec({
        "answers 200 with the fact that replaced the old one, never cached" {
            correction(NEW, HttpStatusCode.OK, "\"quote\":\"$NEW\",\"said_at\":\"2026-12-04T09:00:00Z\"") {
                hears(NEW)
            }
        }

        "refuses blank words with 400" {
            correction(" ", HttpStatusCode.BadRequest, "Say or type something about your work.") {}
        }

        "refuses words that are too long with 422" {
            correction("a".repeat(20_001), HttpStatusCode.UnprocessableEntity, "Send it in parts.") {}
        }

        "answers 409 when nothing in the words changes the fact" {
            correction(NEW, HttpStatusCode.Conflict, "Nothing in your words changes this fact.") {
                hears("words never said")
            }
        }

        "answers 503 saying the words are saved when the model is unavailable" {
            correction(NEW, HttpStatusCode.ServiceUnavailable, "Your words are saved, but they cannot be read") {
                extractor.answers(ExperienceExtractionOutcome.Unavailable())
            }
        }

        "answers 429 saying the words are saved when the day's limit is spent" {
            correction(NEW, HttpStatusCode.TooManyRequests, "Your words are saved. Today's limit is used up") {
                extractor.answers(ExperienceExtractionOutcome.OverBudget())
            }
        }

        "answers 404 for a fact that does not exist" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = correcting("not-an-id")

                answer.status shouldBe HttpStatusCode.NotFound
                answer.bodyAsText() shouldContain "This fact was not found."
            }
        }

        "is closed to a request with no session, and keeps nothing" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                application { harness.api(Callers.Anonymous()).install(this) }

                correcting("not-an-id").status shouldBe HttpStatusCode.Unauthorized

                harness.entries.ofAccount(ADA).size shouldBe 0
            }
        }
    })
