package tallyvane.vacancies.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp
import tallyvane.vacancies.application.VacancyRequirementExtractorFake
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.domain.requirement.ProposedVacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily."

// Every case has a ledger of its own and sends one request, so one key serves them all.
private const val KEY = "0199a000-0000-7000-8000-000000000400"

private fun kotlinAnswer(): VacancyExtractionOutcome.Extracted = VacancyExtractionOutcome.Extracted(
    VacancyEmployer("Acme", "Engineer"),
    listOf(
        ProposedVacancyRequirement(
            "Kotlin daily",
            "Writes Kotlin.",
            VacancyRequirementPriority.Required,
            listOf("kotlin"),
        ),
    ),
)

private fun harnessWith(answer: VacancyExtractionOutcome, owner: Uuid = ADA): VacancyRoutesHarness {
    val harness = VacancyRoutesHarness(extractor = VacancyRequirementExtractorFake(answer))
    harness.vacancies.save(Vacancy.saved(VACANCY, owner, TEXT, null, AT))
    return harness
}

private suspend fun ApplicationTestBuilder.extracting(vacancy: Uuid): HttpResponse =
    client.post("/api/v1/vacancy-requirement-extractions/$vacancy") {
        fromApp()
        header("Idempotency-Key", KEY)
    }

class VacancyRequirementExtractionRoutesSpec :
    StringSpec(
        {
            "reads the requirements of a vacancy, answers 200 with them, and is never cached" {
                testApplication {
                    val harness = harnessWith(kotlinAnswer())
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = extracting(VACANCY)

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val body = answer.bodyAsText()
                    body shouldContain "\"phrase\":\"Kotlin daily\""
                    body shouldContain "\"priority\":\"required\""
                    body shouldContain "\"company\":\"Acme\""
                }
            }

            "answers 404 for a vacancy of another account, and asks the model for nothing" {
                testApplication {
                    val harness = harnessWith(kotlinAnswer(), owner = GRACE)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    extracting(VACANCY).status shouldBe HttpStatusCode.NotFound
                    harness.extractor.texts.size shouldBe 0
                }
            }

            "answers 503 when the model is unavailable, and keeps no requirement" {
                testApplication {
                    val harness = harnessWith(VacancyExtractionOutcome.Unavailable())
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = extracting(VACANCY)

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    harness.vacancies.find(VACANCY)?.hasRequirements() shouldBe false
                }
            }

            "answers 429 when the day's allowance is spent" {
                testApplication {
                    val harness = harnessWith(VacancyExtractionOutcome.OverBudget())
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    extracting(VACANCY).status shouldBe HttpStatusCode.TooManyRequests
                }
            }

            "answers 422 when no requirement holds in the text" {
                testApplication {
                    val none = VacancyExtractionOutcome.Extracted(
                        VacancyEmployer(null, null),
                        listOf(
                            ProposedVacancyRequirement("Haskell", "x", VacancyRequirementPriority.Required, listOf()),
                        ),
                    )
                    val harness = harnessWith(none)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = extracting(VACANCY)

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "No requirements were found in this text."
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = harnessWith(kotlinAnswer())
                    application { harness.api(Callers.Anonymous()).install(this) }

                    extracting(VACANCY).status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
