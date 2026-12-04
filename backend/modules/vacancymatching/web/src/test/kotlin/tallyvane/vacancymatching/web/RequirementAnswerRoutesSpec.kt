package tallyvane.vacancymatching.web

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
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.ADA
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.KAFKA_REQUIREMENT_ID
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.SESSION
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.UNKNOWN_REQUIREMENT_ID
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.VACANCY
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.comparisonOutcome
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.posting

private const val WORDS = "I ran Kafka at Acme"

private fun bodyOf(words: String, channel: String? = "typed"): String {
    val channelPart = channel?.let { ",\"channel\":\"$it\"" }.orEmpty()
    return """{"vacancy_id":"$VACANCY","words":"$words"$channelPart}"""
}

private suspend fun ApplicationTestBuilder.answering(
    harness: VacancyMatchingRoutesHarness,
    requirement: String,
    body: String,
): HttpResponse {
    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }
    return posting("/api/v1/requirement-answers/$requirement", body)
}

private fun refusal(status: HttpStatusCode, detail: String, body: String) {
    testApplication {
        val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
        harness.compared()

        val answer = answering(harness, KAFKA_REQUIREMENT_ID.toString(), body)

        answer.status shouldBe status
        answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
        answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
        answer.bodyAsText() shouldContain detail
        answer.bodyAsText() shouldNotContain WORDS
    }
}

class RequirementAnswerRoutesSpec :
    StringSpec({
        "keeps the words and answers with the comparison, never cached, without asking the model" {
            testApplication {
                val evaluator = RequirementCoverageEvaluatorFake(comparisonOutcome)
                val harness = VacancyMatchingRoutesHarness(evaluator)
                harness.compared()
                val asksBefore = evaluator.requests.size

                val answer = answering(harness, KAFKA_REQUIREMENT_ID.toString(), bodyOf(WORDS))

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                answer.bodyAsText() shouldContain "\"rows\""
                answer.bodyAsText() shouldNotContain "\"question\""
                evaluator.requests.size shouldBe asksBefore
            }
        }

        "refuses blank words with 400 and does not echo them" {
            refusal(HttpStatusCode.BadRequest, "Say or type something about your work.", bodyOf("   "))
        }

        "refuses words that are too long with 422" {
            refusal(
                HttpStatusCode.UnprocessableEntity,
                "That is too long. Send it in parts.",
                bodyOf("a".repeat(20_001)),
            )
        }

        "refuses a way of sending words that is not known with 422" {
            refusal(
                HttpStatusCode.UnprocessableEntity,
                "This way of sending words is not known.",
                bodyOf(WORDS, channel = "telepathy"),
            )
        }

        "answers 404 for a requirement the vacancy does not have" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))

                val answer = answering(harness, UNKNOWN_REQUIREMENT_ID.toString(), bodyOf(WORDS))

                answer.status shouldBe HttpStatusCode.NotFound
                answer.bodyAsText() shouldContain "This requirement was not found."
            }
        }

        "is closed to a request with no session" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.compared()
                application { harness.api(Callers.Anonymous()).install(this) }

                val answer = posting("/api/v1/requirement-answers/$KAFKA_REQUIREMENT_ID", bodyOf(WORDS))

                answer.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    })
