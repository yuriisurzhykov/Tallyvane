package tallyvane.vacancymatching.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.ADA
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.EVE
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.REQUIREMENTS
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.SESSION
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.VACANCY
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.comparisonOutcome
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.reading

class VacancyComparisonRoutesSpec :
    StringSpec({
        "shows the stored comparison with its rows and next question, never cached" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.compared()
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = reading("/api/v1/vacancy-comparison/$VACANCY")

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                val body = answer.bodyAsText()
                body shouldContain "\"outdated\":false"
                body shouldContain "\"level\":\"present\""
                body shouldContain "\"evidence\":\"I wrote Kotlin services\""
                body shouldContain "\"next_question\""
                body shouldContain "\"requirement_id\":\"${VacancyMatchingRoutesHarness.KAFKA_REQUIREMENT_ID}\""
            }
        }

        "answers 404 for a vacancy that was never compared" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.keepVacancy(ADA, REQUIREMENTS)
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = reading("/api/v1/vacancy-comparison/$VACANCY")

                answer.status shouldBe HttpStatusCode.NotFound
                answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                answer.bodyAsText() shouldContain "This vacancy has not been compared yet."
            }
        }

        "answers 404 for another account's vacancy, even when it was compared" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.compared()
                application { harness.api(Callers { Caller.Signed(EVE, SESSION) }).install(this) }

                val answer = reading("/api/v1/vacancy-comparison/$VACANCY")

                answer.status shouldBe HttpStatusCode.NotFound
                answer.bodyAsText() shouldContain "This vacancy was not found."
            }
        }

        "answers 404 for an identifier that is not one" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = reading("/api/v1/vacancy-comparison/not-an-id")

                answer.status shouldBe HttpStatusCode.NotFound
                answer.bodyAsText() shouldContain "This vacancy was not found."
            }
        }

        "is closed to a request with no session" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.compared()
                application { harness.api(Callers.Anonymous()).install(this) }

                reading("/api/v1/vacancy-comparison/$VACANCY").status shouldBe HttpStatusCode.Unauthorized
            }
        }
    })
