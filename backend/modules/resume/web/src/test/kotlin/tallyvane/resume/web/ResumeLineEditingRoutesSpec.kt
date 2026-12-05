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
import tallyvane.resume.web.ResumeRoutesHarness.Companion.LINE_TEXT
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.VACANCY
import tallyvane.resume.web.ResumeRoutesHarness.Companion.putting
import kotlin.uuid.Uuid

class ResumeLineEditingRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }
            val lineUrl = "/api/v1/resume-line/$LINE_ID"

            "keeps an edited line, answers it with its sources, and is never cached" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(lineUrl, """{"text":"Owned the billing service end to end"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val text = answer.bodyAsText()
                    text shouldContain "\"saved\":true"
                    text shouldContain "\"text\":\"Owned the billing service end to end\""
                    text shouldContain "\"style\":\"edited_by_person\""
                    text shouldContain "\"quote\":\"built the billing service in kotlin\""
                    text shouldContain "\"unconfirmed\":[]"
                }
            }

            "answers not saved with the numbers to confirm, and keeps the line as it was" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(lineUrl, """{"text":"Owned the billing service for 12 teams"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val text = answer.bodyAsText()
                    text shouldContain "\"saved\":false"
                    text shouldContain "\"unconfirmed\":[\"12\"]"
                    harness.resumes.find(ADA, VACANCY)?.lineOf(LINE_ID)?.text shouldBe LINE_TEXT
                }
            }

            "answers 400 for blank text" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(lineUrl, """{"text":"   "}""")

                    answer.status shouldBe HttpStatusCode.BadRequest
                    answer.bodyAsText() shouldContain "Write some text first."
                }
            }

            "answers 422 for text longer than a line" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }
                    val long = "a".repeat(ResumeTextLimits.LINE + 1)

                    val answer = putting(lineUrl, """{"text":"$long"}""")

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

                    val answer = putting("/api/v1/resume-line/$unknown", """{"text":"Owned the billing service"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "This line was not found."
                }
            }

            "answers 404 for a line that is not an identifier" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting("/api/v1/resume-line/not-an-id", """{"text":"Owned the billing service"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                }
            }

            "answers 404 for a line of another person, and changes nothing" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(Callers { Caller.Signed(EVE, SESSION) }).install(this) }

                    val answer = putting(lineUrl, """{"text":"Owned the billing service end to end"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                    harness.resumes.find(ADA, VACANCY)?.lineOf(LINE_ID)?.text shouldBe LINE_TEXT
                }
            }

            "answers 409 when the resume was sent and is frozen" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume(frozen = true)
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(lineUrl, """{"text":"Owned the billing service end to end"}""")

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "This résumé was sent and cannot be changed."
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = putting(lineUrl, """{"text":"Owned the billing service end to end"}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
