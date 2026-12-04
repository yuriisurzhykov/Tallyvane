package tallyvane.jobpreferences.web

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
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
private const val SALARY = 16_000_000L

class JobSearchPreferencesRoutesSpec :
    StringSpec(
        {
            "shows the saved preferences in snake_case and is never cached" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    harness.repository.save(
                        JobSearchPreferences.of(
                            ADA,
                            SALARY,
                            JobSearchPreferenceLists(listOf("Berlin"), listOf("Android engineer")),
                        ),
                    )
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/job-search-preferences")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val body = answer.bodyAsText()
                    body shouldContain "\"salary_from_cents\":16000000"
                    body shouldContain "\"regions\":[\"Berlin\"]"
                    body shouldContain "\"positions\":[\"Android engineer\"]"
                }
            }

            "shows empty lists and no salary field to a person who saved nothing" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/job-search-preferences")

                    answer.status shouldBe HttpStatusCode.OK
                    val body = answer.bodyAsText()
                    body shouldContain "\"regions\":[]"
                    body shouldContain "\"positions\":[]"
                    body shouldNotContain "salary_from_cents"
                }
            }

            "does not show the preferences of another account" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    harness.repository.save(
                        JobSearchPreferences.of(OTHER, SALARY, JobSearchPreferenceLists(listOf("Lisbon"), emptyList())),
                    )
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val body = client.get("/api/v1/job-search-preferences").bodyAsText()

                    body shouldNotContain "Lisbon"
                    body shouldNotContain "salary_from_cents"
                }
            }

            "is closed to a request with no session, with a problem answer" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = client.get("/api/v1/job-search-preferences")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                }
            }
        },
    )
