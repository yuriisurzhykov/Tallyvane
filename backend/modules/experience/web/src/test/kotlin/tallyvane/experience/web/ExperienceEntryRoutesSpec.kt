package tallyvane.experience.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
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

private const val WORDS = "I rewrote billing"
private const val GOOD_BODY = """{"words":"$WORDS","channel":"typed"}"""

private suspend fun ApplicationTestBuilder.recording(body: String): HttpResponse =
    posting("/api/v1/experience-entries", body)

private fun refusal(body: String, status: HttpStatusCode, detail: String, prepare: ExperienceRoutesHarness.() -> Unit) {
    testApplication {
        val harness = ExperienceRoutesHarness().apply(prepare)
        application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

        val answer = recording(body)

        answer.status shouldBe status
        answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
        answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
        answer.bodyAsText() shouldContain detail
    }
}

class ExperienceEntryRoutesSpec :
    StringSpec({
        "answers 200 with the new facts and the question, never cached" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                harness.hears(WORDS)
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = recording(GOOD_BODY)

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                val body = answer.bodyAsText()
                body shouldContain "\"category\":\"project\""
                body shouldContain "\"quote\":\"$WORDS\""
                body shouldContain "\"said_at\":\"2026-12-04T09:00:00Z\""
                body shouldContain "\"detail\":\"company\""
                body shouldContain "\"text\":\"Which company was this at?\""
                body shouldContain "\"entry_id\":\"${harness.entries.ofAccount(ADA).single().id()}\""
                body shouldNotContain "workplace_id"
            }
        }

        "refuses blank words with 400" {
            refusal(
                """{"words":" ","channel":"typed"}""",
                HttpStatusCode.BadRequest,
                "Say or type something about your work.",
            ) {}
        }

        "refuses words that are too long with 422" {
            refusal(
                """{"words":"${"a".repeat(20_001)}","channel":"typed"}""",
                HttpStatusCode.UnprocessableEntity,
                "That is too long. Send it in parts.",
            ) {}
        }

        "refuses an unknown channel with 422" {
            refusal(
                """{"words":"$WORDS","channel":"telepathy"}""",
                HttpStatusCode.UnprocessableEntity,
                "This way of sending words is not known.",
            ) {}
        }

        "refuses an unknown question with 422" {
            refusal(
                """{"words":"$WORDS","channel":"typed","answering_detail":"salary"}""",
                HttpStatusCode.UnprocessableEntity,
                "This question is not known.",
            ) {}
        }

        "answers 404 for a workplace that is not the person's" {
            refusal(
                """{"words":"$WORDS","channel":"typed","workplace_id":"not-an-id"}""",
                HttpStatusCode.NotFound,
                "This workplace was not found.",
            ) {}
        }

        "answers 404 for an answered entry that is not the person's" {
            refusal(
                """{"words":"$WORDS","channel":"typed","answering_entry_id":"not-an-id"}""",
                HttpStatusCode.NotFound,
                "The story you are answering was not found.",
            ) {}
        }

        "answers 503 saying the words are saved when the model is unavailable" {
            refusal(
                GOOD_BODY,
                HttpStatusCode.ServiceUnavailable,
                "Your words are saved, but they cannot be read right now. Try again later.",
            ) { extractor.answers(ExperienceExtractionOutcome.Unavailable()) }
        }

        "answers 429 saying the words are saved when the day's limit is spent" {
            refusal(
                GOOD_BODY,
                HttpStatusCode.TooManyRequests,
                "Your words are saved. Today's limit is used up, try again tomorrow.",
            ) { extractor.answers(ExperienceExtractionOutcome.OverBudget()) }
        }

        "is closed to a request with no session, and keeps nothing" {
            testApplication {
                val harness = ExperienceRoutesHarness()
                application { harness.api(Callers.Anonymous()).install(this) }

                recording(GOOD_BODY).status shouldBe HttpStatusCode.Unauthorized

                harness.entries.ofAccount(ADA).size shouldBe 0
            }
        }
    })
