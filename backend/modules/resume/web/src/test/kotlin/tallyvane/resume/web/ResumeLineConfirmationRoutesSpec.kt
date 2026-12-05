package tallyvane.resume.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.resume.application.flow.ResumeTextLimits
import tallyvane.resume.web.ResumeRoutesHarness.Companion.ADA
import tallyvane.resume.web.ResumeRoutesHarness.Companion.EVE
import tallyvane.resume.web.ResumeRoutesHarness.Companion.LINE_ID
import tallyvane.resume.web.ResumeRoutesHarness.Companion.NEW_TEXT
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.newFact
import tallyvane.resume.web.ResumeRoutesHarness.Companion.posting
import kotlin.uuid.Uuid

class ResumeLineConfirmationRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }
            val confirmUrl = "/api/v1/resume-line-confirmations/$LINE_ID"
            val body = """{"text":"$NEW_TEXT"}"""

            "keeps the words as new experience, saves the line, and is never cached" {
                testApplication {
                    val harness = ResumeRoutesHarness(recorded = listOf(newFact()))
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val text = answer.bodyAsText()
                    text shouldContain "\"saved\":true"
                    text shouldContain "\"text\":\"$NEW_TEXT\""
                    text shouldContain "\"style\":\"edited_by_person\""
                }
            }

            "answers 409 when nothing new about the work is in the words" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "Nothing new about your work was found in this line."
                }
            }

            "answers 503 when the model cannot read the words" {
                testApplication {
                    val harness = ResumeRoutesHarness(modelStatus = "unavailable")
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.bodyAsText() shouldContain "The résumé cannot be written right now. Try again later."
                }
            }

            "answers 429 when today's allowance for the model is spent" {
                testApplication {
                    val harness = ResumeRoutesHarness(modelStatus = "over_budget")
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.TooManyRequests
                    answer.bodyAsText() shouldContain "Today's limit is used up, try again tomorrow."
                }
            }

            "answers 400 for blank words" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(confirmUrl, """{"text":"   "}""")

                    answer.status shouldBe HttpStatusCode.BadRequest
                    answer.bodyAsText() shouldContain "Write some text first."
                }
            }

            "answers 422 for words longer than a line" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }
                    val long = "a".repeat(ResumeTextLimits.LINE + 1)

                    val answer = posting(confirmUrl, """{"text":"$long"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "This text is too long."
                }
            }

            "answers 404 for a line the resume does not have" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }
                    val unknown = Uuid.parse("00000000-0000-7000-8000-0000000000ff")

                    val answer = posting("/api/v1/resume-line-confirmations/$unknown", body)

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "This line was not found."
                }
            }

            "answers 404 for a line of another person" {
                testApplication {
                    val harness = ResumeRoutesHarness(recorded = listOf(newFact()))
                    harness.seedResume()
                    application { harness.api(Callers { Caller.Signed(EVE, SESSION) }).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.NotFound
                }
            }

            "answers 409 when the resume was sent and is frozen" {
                testApplication {
                    val harness = ResumeRoutesHarness(recorded = listOf(newFact()))
                    harness.seedResume(frozen = true)
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "This résumé was sent and cannot be changed."
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness(recorded = listOf(newFact()))
                    harness.seedResume()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = posting(confirmUrl, body)

                    answer.status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
