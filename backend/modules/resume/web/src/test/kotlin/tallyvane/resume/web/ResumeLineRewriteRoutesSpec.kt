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
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.WrittenResumeLineView
import tallyvane.resume.web.ResumeRoutesHarness.Companion.ADA
import tallyvane.resume.web.ResumeRoutesHarness.Companion.EVE
import tallyvane.resume.web.ResumeRoutesHarness.Companion.KOTLIN_FACT
import tallyvane.resume.web.ResumeRoutesHarness.Companion.LINE_ID
import tallyvane.resume.web.ResumeRoutesHarness.Companion.LINE_TEXT
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.VACANCY
import tallyvane.resume.web.ResumeRoutesHarness.Companion.posting
import kotlin.uuid.Uuid

class ResumeLineRewriteRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }
            val rewriteUrl = "/api/v1/resume-line-rewrites/$LINE_ID"

            "keeps the rewritten line, answers it as rewritten by the model, and is never cached" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"Say it more plainly"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val text = answer.bodyAsText()
                    text shouldContain "\"saved\":true"
                    text shouldContain "\"style\":\"rewritten_by_model\""
                    text shouldContain "\"unconfirmed\":[]"
                }
            }

            "answers not saved with the numbers to confirm, and keeps the line as it was" {
                testApplication {
                    val answer = ResumeWritingOutcome.Written(
                        listOf(WrittenResumeLineView(listOf(KOTLIN_FACT), "Built the billing service for 12 teams")),
                    )
                    val harness = ResumeRoutesHarness(answer = answer)
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val response = posting(rewriteUrl, """{"instruction":"Add the team size"}""")

                    response.status shouldBe HttpStatusCode.OK
                    val text = response.bodyAsText()
                    text shouldContain "\"saved\":false"
                    text shouldContain "\"unconfirmed\":[\"12\"]"
                    harness.resumes.find(ADA, VACANCY)?.lineOf(LINE_ID)?.text shouldBe LINE_TEXT
                }
            }

            "answers 400 for a blank instruction" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"   "}""")

                    answer.status shouldBe HttpStatusCode.BadRequest
                    answer.bodyAsText() shouldContain "Write some text first."
                }
            }

            "answers 422 for an instruction longer than the limit" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }
                    val long = "a".repeat(ResumeTextLimits.INSTRUCTION + 1)

                    val answer = posting(rewriteUrl, """{"instruction":"$long"}""")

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

                    val answer = posting("/api/v1/resume-line-rewrites/$unknown", """{"instruction":"Shorter"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "This line was not found."
                }
            }

            "answers 404 for a line of another person" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(Callers { Caller.Signed(EVE, SESSION) }).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"Shorter"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                }
            }

            "answers 409 when the resume was sent and is frozen" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume(frozen = true)
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"Shorter"}""")

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "This résumé was sent and cannot be changed."
                }
            }

            "answers 503 when the model cannot answer, and keeps the line" {
                testApplication {
                    val harness = ResumeRoutesHarness(answer = ResumeWritingOutcome.Unavailable())
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"Shorter"}""")

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.bodyAsText() shouldContain "The résumé cannot be written right now. Try again later."
                    harness.resumes.find(ADA, VACANCY)?.lineOf(LINE_ID)?.text shouldBe LINE_TEXT
                }
            }

            "answers 429 when today's allowance for the model is spent, and keeps the line" {
                testApplication {
                    val harness = ResumeRoutesHarness(answer = ResumeWritingOutcome.OverBudget())
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"Shorter"}""")

                    answer.status shouldBe HttpStatusCode.TooManyRequests
                    answer.bodyAsText() shouldContain "Today's limit is used up, try again tomorrow."
                    harness.resumes.find(ADA, VACANCY)?.lineOf(LINE_ID)?.text shouldBe LINE_TEXT
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = posting(rewriteUrl, """{"instruction":"Shorter"}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
