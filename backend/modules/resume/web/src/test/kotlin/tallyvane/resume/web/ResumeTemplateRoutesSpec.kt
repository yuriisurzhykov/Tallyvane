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
import tallyvane.resume.web.ResumeRoutesHarness.Companion.ADA
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.VACANCY
import tallyvane.resume.web.ResumeRoutesHarness.Companion.putting

class ResumeTemplateRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }
            val templateUrl = "/api/v1/resume-template/$VACANCY"

            "chooses the template and answers its key, never cached" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(templateUrl, """{"template":"compact"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldBe "{\"template\":\"compact\"}"
                }
            }

            "answers 422 for a template that is not known" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(templateUrl, """{"template":"fancy"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "This template is not known."
                }
            }

            "answers 404 when no resume was built for the vacancy yet" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(templateUrl, """{"template":"compact"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "There is no résumé for this vacancy yet."
                }
            }

            "answers 409 when the resume was sent and is frozen" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume(frozen = true)
                    application { harness.api(signedIn).install(this) }

                    val answer = putting(templateUrl, """{"template":"compact"}""")

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "This résumé was sent and cannot be changed."
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = putting(templateUrl, """{"template":"compact"}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
