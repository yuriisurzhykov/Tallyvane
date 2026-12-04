package tallyvane.vacancymatching.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.ADA
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.EVE
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.REQUIREMENTS
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.SESSION
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.VACANCY
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.comparisonOutcome
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.kotlinFact
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.posting

private suspend fun ApplicationTestBuilder.startedBy(
    callers: Callers,
    harness: VacancyMatchingRoutesHarness,
    vacancy: String,
): HttpResponse {
    application { harness.api(callers).install(this) }
    return posting("/api/v1/vacancy-comparisons/$vacancy")
}

private fun harnessWith(
    outcome: CoverageEvaluationOutcome,
    prepare: VacancyMatchingRoutesHarness.() -> Unit,
): VacancyMatchingRoutesHarness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(outcome)).apply(prepare)

private fun refusal(status: HttpStatusCode, detail: String, harness: VacancyMatchingRoutesHarness) {
    testApplication {
        val answer = startedBy(Callers { Caller.Signed(ADA, SESSION) }, harness, VACANCY.toString())

        answer.status shouldBe status
        answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
        answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
        answer.bodyAsText() shouldContain detail
    }
}

class VacancyComparisonStartRoutesSpec :
    StringSpec({
        "compares the vacancy and answers with its count, never cached" {
            testApplication {
                val harness = harnessWith(comparisonOutcome) {
                    keepVacancy(ADA, REQUIREMENTS)
                    experience.keep(ADA, WorkExperienceView(emptyList(), listOf(kotlinFact()), emptyList(), 1L))
                }

                val answer = startedBy(Callers { Caller.Signed(ADA, SESSION) }, harness, VACANCY.toString())

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                val body = answer.bodyAsText()
                body shouldContain "\"company\":\"Acme\""
                body shouldContain "\"position\":\"Backend engineer\""
                body shouldContain "\"closed\":1"
                body shouldContain "\"total\":2"
                body shouldContain "\"open_questions\":1"
            }
        }

        "answers 404 for a vacancy that is not the person's, and keeps no comparison for them" {
            testApplication {
                val harness = harnessWith(comparisonOutcome) {
                    keepVacancy(ADA, REQUIREMENTS)
                    experience.keep(ADA, WorkExperienceView(emptyList(), listOf(kotlinFact()), emptyList(), 1L))
                }

                val answer = startedBy(Callers { Caller.Signed(EVE, SESSION) }, harness, VACANCY.toString())

                answer.status shouldBe HttpStatusCode.NotFound
                answer.bodyAsText() shouldContain "This vacancy was not found."
                harness.comparisons.ofAccount(EVE).size shouldBe 0
            }
        }

        "answers 404 for an identifier that is not one" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))

                val answer = startedBy(Callers { Caller.Signed(ADA, SESSION) }, harness, "not-an-id")

                answer.status shouldBe HttpStatusCode.NotFound
                answer.bodyAsText() shouldContain "This vacancy was not found."
            }
        }

        "answers 409 when the vacancy has no requirements to compare" {
            refusal(
                HttpStatusCode.Conflict,
                "Read the requirements of this vacancy first.",
                harnessWith(comparisonOutcome) {
                    keepVacancy(ADA, emptyList())
                    experience.keep(ADA, WorkExperienceView(emptyList(), listOf(kotlinFact()), emptyList(), 1L))
                },
            )
        }

        "answers 409 when the person has told nothing about their work yet" {
            refusal(
                HttpStatusCode.Conflict,
                "Tell about your work first.",
                harnessWith(comparisonOutcome) { keepVacancy(ADA, REQUIREMENTS) },
            )
        }

        "answers 503 when the model is unavailable" {
            refusal(
                HttpStatusCode.ServiceUnavailable,
                "The comparison cannot be made right now. Try again later.",
                harnessWith(CoverageEvaluationOutcome.Unavailable()) {
                    keepVacancy(ADA, REQUIREMENTS)
                    experience.keep(ADA, WorkExperienceView(emptyList(), listOf(kotlinFact()), emptyList(), 1L))
                },
            )
        }

        "answers 429 when today's allowance is spent" {
            refusal(
                HttpStatusCode.TooManyRequests,
                "Today's limit is used up, try again tomorrow.",
                harnessWith(CoverageEvaluationOutcome.OverBudget()) {
                    keepVacancy(ADA, REQUIREMENTS)
                    experience.keep(ADA, WorkExperienceView(emptyList(), listOf(kotlinFact()), emptyList(), 1L))
                },
            )
        }

        "is closed to a request with no session, and compares nothing" {
            testApplication {
                val harness = harnessWith(comparisonOutcome) { keepVacancy(ADA, REQUIREMENTS) }

                val answer = startedBy(Callers.Anonymous(), harness, VACANCY.toString())

                answer.status shouldBe HttpStatusCode.Unauthorized
                harness.comparisons.ofAccount(ADA).size shouldBe 0
            }
        }
    })
