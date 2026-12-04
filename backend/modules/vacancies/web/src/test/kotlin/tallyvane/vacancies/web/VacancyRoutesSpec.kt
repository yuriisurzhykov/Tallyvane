package tallyvane.vacancies.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.vacancies.domain.requirement.VacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily."

class VacancyRoutesSpec :
    StringSpec(
        {
            "shows the vacancy of the account in snake_case, with its requirements, and is never cached" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    harness.vacancies.save(
                        Vacancy.saved(VACANCY, ADA, TEXT, "https://example.test/jobs/1", AT).withRequirements(
                            VacancyEmployer("Acme", "Engineer"),
                            listOf(
                                VacancyRequirement(
                                    REQUIREMENT,
                                    "Kotlin daily",
                                    TEXT.indexOf("Kotlin daily"),
                                    TEXT.indexOf("Kotlin daily") + "Kotlin daily".length,
                                    "Writes Kotlin.",
                                    VacancyRequirementPriority.Required,
                                    listOf("kotlin"),
                                ),
                            ),
                        ),
                    )
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/vacancy/$VACANCY")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val body = answer.bodyAsText()
                    body shouldContain "\"added_at\":\"2026-12-03T09:00:00Z\""
                    body shouldContain "\"link\":\"https://example.test/jobs/1\""
                    body shouldContain "\"start\":${TEXT.indexOf("Kotlin daily")}"
                    body shouldContain "\"priority\":\"required\""
                    body shouldNotContain "skills"
                }
            }

            "answers 404 for a vacancy of another account" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    harness.vacancies.save(Vacancy.saved(VACANCY, GRACE, TEXT, null, AT))
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/vacancy/$VACANCY")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    client.get("/api/v1/vacancy/$VACANCY").status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
