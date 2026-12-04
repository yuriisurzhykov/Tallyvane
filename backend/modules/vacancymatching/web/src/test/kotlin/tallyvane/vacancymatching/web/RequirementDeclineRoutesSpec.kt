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
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.KAFKA_REQUIREMENT_ID
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.SESSION
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.UNKNOWN_REQUIREMENT_ID
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.VACANCY
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.comparisonOutcome
import tallyvane.vacancymatching.web.VacancyMatchingRoutesHarness.Companion.posting

private fun bodyOf(): String = """{"vacancy_id":"$VACANCY"}"""

class RequirementDeclineRoutesSpec :
    StringSpec({
        "declares the requirement never had and answers with the comparison, never cached" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.compared()
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = posting("/api/v1/requirement-declines/$KAFKA_REQUIREMENT_ID", bodyOf())

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                answer.bodyAsText() shouldContain "\"level\":\"never_had\""
            }
        }

        "answers 404 for a requirement the vacancy does not have" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = posting("/api/v1/requirement-declines/$UNKNOWN_REQUIREMENT_ID", bodyOf())

                answer.status shouldBe HttpStatusCode.NotFound
                answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                answer.bodyAsText() shouldContain "This requirement was not found."
            }
        }

        "is closed to a request with no session, and declares nothing" {
            testApplication {
                val harness = VacancyMatchingRoutesHarness(RequirementCoverageEvaluatorFake(comparisonOutcome))
                harness.compared()
                application { harness.api(Callers.Anonymous()).install(this) }

                val answer = posting("/api/v1/requirement-declines/$KAFKA_REQUIREMENT_ID", bodyOf())

                answer.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    })
