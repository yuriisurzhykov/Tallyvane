package tallyvane.jobpreferences.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
private const val SALARY = 16_000_000L
private const val TOO_LONG_TEXT_LENGTH = 101

// Every case has a ledger of its own and sends one request, so one key serves them all.
private const val KEY = "0199a000-0000-7000-8000-000000000200"

private suspend fun ApplicationTestBuilder.saving(body: String): HttpResponse =
    client.put("/api/v1/job-search-preferences") {
        fromApp()
        header("Idempotency-Key", KEY)
        contentType(ContentType.Application.Json)
        setBody(body)
    }

class JobSearchPreferencesSavingRoutesSpec :
    StringSpec(
        {
            "saves the preferences, answers them in snake_case, and is never cached" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.put("/api/v1/job-search-preferences") {
                        fromApp()
                        header("Idempotency-Key", KEY)
                        contentType(ContentType.Application.Json)
                        setBody(
                            """{"salary_from_cents":16000000,"regions":["Berlin"],"positions":["Android engineer"]}""",
                        )
                    }

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val body = answer.bodyAsText()
                    body shouldContain "\"salary_from_cents\":16000000"
                    body shouldContain "\"regions\":[\"Berlin\"]"
                    body shouldContain "\"positions\":[\"Android engineer\"]"
                    harness.repository.find(ADA) shouldBe JobSearchPreferences.of(
                        ADA,
                        SALARY,
                        JobSearchPreferenceLists(listOf("Berlin"), listOf("Android engineer")),
                    )
                }
            }

            "answers without the salary field when none was sent" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val body = saving("""{"regions":[],"positions":["Android engineer"]}""").bodyAsText()

                    body shouldContain "\"positions\":[\"Android engineer\"]"
                    body shouldNotContain "salary_from_cents"
                }
            }

            "answers 422 naming the salary when it is zero, and keeps nothing" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"salary_from_cents":0,"regions":[],"positions":[]}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    val body = answer.bodyAsText()
                    body shouldContain "\"field\":\"salary_from_cents\""
                    body shouldContain "\"code\":\"out_of_range\""
                    harness.repository.find(ADA) shouldBe null
                }
            }

            "answers 422 naming the salary when it is above ten million dollars" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"salary_from_cents":1000000001,"regions":[],"positions":[]}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "\"code\":\"out_of_range\""
                }
            }

            "answers 422 naming the regions when there are twenty-one" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }
                    val regions = (1..21).joinToString(",") { "\"region $it\"" }

                    val answer = saving("""{"regions":[$regions],"positions":[]}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    val body = answer.bodyAsText()
                    body shouldContain "\"field\":\"regions\""
                    body shouldContain "\"code\":\"too_many\""
                    harness.repository.find(ADA) shouldBe null
                }
            }

            "answers 422 naming the positions when one is longer than a hundred characters" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }
                    val long = "x".repeat(TOO_LONG_TEXT_LENGTH)

                    val answer = saving("""{"regions":[],"positions":["$long"]}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    val body = answer.bodyAsText()
                    body shouldContain "\"field\":\"positions\""
                    body shouldContain "\"code\":\"too_long\""
                    harness.repository.find(ADA) shouldBe null
                }
            }

            "is closed to a request with no session, and keeps nothing" {
                testApplication {
                    val harness = JobPreferencesRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = saving("""{"regions":["Berlin"],"positions":[]}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    harness.repository.find(ADA) shouldBe null
                }
            }
        },
    )
