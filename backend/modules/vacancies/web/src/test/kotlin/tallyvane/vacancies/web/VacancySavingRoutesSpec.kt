package tallyvane.vacancies.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp
import tallyvane.vacancies.application.VacancyPageFetcherFake
import tallyvane.vacancies.application.model.VacancyPageOutcome
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")

// Every case has a ledger of its own and sends one request, so one key serves them all.
private const val KEY = "0199a000-0000-7000-8000-000000000300"
private const val TEXT = "Backend engineer. We use Kotlin daily."

private suspend fun ApplicationTestBuilder.saving(body: String): HttpResponse = client.post("/api/v1/vacancies") {
    fromApp()
    header("Idempotency-Key", KEY)
    contentType(ContentType.Application.Json)
    setBody(body)
}

class VacancySavingRoutesSpec :
    StringSpec(
        {
            "saves pasted text, answers 201 with the new vacancy, and is never cached" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"text_or_link":"$TEXT"}""")

                    answer.status shouldBe HttpStatusCode.Created
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "\"already_saved\":false"
                    harness.vacancies.ofAccount(ADA).size shouldBe 1
                }
            }

            "answers 200 and already_saved when the same text is sent again" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }
                    saving("""{"text_or_link":"$TEXT"}""")

                    val answer = saving("""{"text_or_link":"$TEXT"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.bodyAsText() shouldContain "\"already_saved\":true"
                }
            }

            "answers 422 naming the page when a link cannot be read, and keeps nothing" {
                testApplication {
                    val harness = VacancyRoutesHarness(pages = VacancyPageFetcherFake(VacancyPageOutcome.Unreadable()))
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"text_or_link":"https://example.test/jobs/1"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    answer.bodyAsText() shouldContain "The page cannot be read. Paste the text of the vacancy."
                    harness.vacancies.ofAccount(ADA).size shouldBe 0
                }
            }

            "answers 400 for blank text" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"text_or_link":"   "}""")

                    answer.status shouldBe HttpStatusCode.BadRequest
                    answer.bodyAsText() shouldContain "Paste a link or the text of the vacancy."
                }
            }

            "answers 422 for a text longer than the backend keeps" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }
                    val long = "x".repeat(20_001)

                    val answer = saving("""{"text_or_link":"$long"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "The text is too long. Paste only the vacancy itself."
                }
            }

            "is closed to a request with no session, and keeps nothing" {
                testApplication {
                    val harness = VacancyRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = saving("""{"text_or_link":"$TEXT"}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    harness.vacancies.ofAccount(ADA).size shouldBe 0
                }
            }
        },
    )
