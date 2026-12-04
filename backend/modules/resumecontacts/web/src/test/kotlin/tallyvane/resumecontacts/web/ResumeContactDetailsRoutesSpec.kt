package tallyvane.resumecontacts.web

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
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")

class ResumeContactDetailsRoutesSpec :
    StringSpec(
        {
            "shows the saved details in snake_case and is never cached" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    harness.repository.save(
                        ResumeContactDetails.of(
                            ADA,
                            ResumeContactFields("Ada", "ada@example.test", null, "Berlin", null, "ada", "ada-l"),
                        ),
                    )
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/resume-contact-details")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val body = answer.bodyAsText()
                    body shouldContain "\"name\":\"Ada\""
                    body shouldContain "\"email\":\"ada@example.test\""
                    body shouldContain "\"city\":\"Berlin\""
                    body shouldContain "\"github\":\"ada\""
                    body shouldContain "\"linkedin\":\"ada-l\""
                    body shouldNotContain "\"phone\""
                    body shouldNotContain "\"address\""
                }
            }

            "shows no field to a person who saved nothing" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val body = client.get("/api/v1/resume-contact-details").bodyAsText()

                    body shouldNotContain "\"name\""
                    body shouldNotContain "\"email\""
                }
            }

            "does not show the details of another account" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    harness.repository.save(
                        ResumeContactDetails.of(
                            OTHER,
                            ResumeContactFields("Grace", null, null, null, null, null, null),
                        ),
                    )
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    client.get("/api/v1/resume-contact-details").bodyAsText() shouldNotContain "Grace"
                }
            }

            "is closed to a request with no session, with a problem answer" {
                testApplication {
                    val harness = ResumeContactDetailsRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = client.get("/api/v1/resume-contact-details")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                }
            }
        },
    )
