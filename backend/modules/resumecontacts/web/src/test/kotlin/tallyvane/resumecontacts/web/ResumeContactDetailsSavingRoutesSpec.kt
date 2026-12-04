package tallyvane.resumecontacts.web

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
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp
import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")

// Every case has a ledger of its own and sends one request, so one key serves them all.
private const val KEY = "0199a000-0000-7000-8000-000000000200"

private suspend fun ApplicationTestBuilder.saving(body: String): HttpResponse =
    client.put("/api/v1/resume-contact-details") {
        fromApp()
        header("Idempotency-Key", KEY)
        contentType(ContentType.Application.Json)
        setBody(body)
    }

class ResumeContactDetailsSavingRoutesSpec :
    StringSpec(
        {
            "saves the details, answers them in snake_case, and is never cached" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"name":"Ada","email":"ada@example.test","github":"ada"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val body = answer.bodyAsText()
                    body shouldContain "\"name\":\"Ada\""
                    body shouldContain "\"email\":\"ada@example.test\""
                    body shouldContain "\"github\":\"ada\""
                    harness.repository.find(ADA) shouldBe ResumeContactDetails.of(
                        ADA,
                        ResumeContactFields("Ada", "ada@example.test", null, null, null, "ada", null),
                    )
                }
            }

            "answers without the fields that were not sent" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val body = saving("""{"city":"Berlin"}""").bodyAsText()

                    body shouldContain "\"city\":\"Berlin\""
                    body shouldNotContain "\"email\""
                }
            }

            "answers 422 naming the email when it has no at sign, and keeps nothing" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"email":"nope"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    val body = answer.bodyAsText()
                    body shouldContain "\"field\":\"email\""
                    body shouldContain "\"code\":\"not_an_email\""
                    harness.repository.find(ADA) shouldBe null
                }
            }

            "answers 422 naming the address when it is longer than two hundred characters" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }
                    val long = "x".repeat(201)

                    val answer = saving("""{"address":"$long"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    val body = answer.bodyAsText()
                    body shouldContain "\"field\":\"address\""
                    body shouldContain "\"code\":\"too_long\""
                    harness.repository.find(ADA) shouldBe null
                }
            }

            "is closed to a request with no session, and keeps nothing" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = saving("""{"name":"Ada"}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    harness.repository.find(ADA) shouldBe null
                }
            }

            "saves a readable phone number in E.164 and answers it in that form" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness(
                        mapOf("(206) 555-0100" to PhoneNumberReading.Read("+12065550100")),
                    )
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val body = saving("""{"phone":"(206) 555-0100"}""").bodyAsText()

                    body shouldContain "\"phone\":\"+12065550100\""
                    harness.repository.find(ADA) shouldBe ResumeContactDetails.of(
                        ADA,
                        ResumeContactFields(null, null, "+12065550100", null, null, null, null),
                    )
                }
            }

            "answers 422 saying the phone number cannot be read, with its code, and keeps nothing" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = saving("""{"phone":"206 555 0100 ext. 12"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    val body = answer.bodyAsText()
                    body shouldContain "\"detail\":\"This phone number cannot be read.\""
                    body shouldContain "\"field\":\"phone\""
                    body shouldContain "\"code\":\"cannot_be_read\""
                    harness.repository.find(ADA) shouldBe null
                }
            }
        },
    )
