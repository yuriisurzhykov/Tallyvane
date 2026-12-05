package tallyvane.resume.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.web.ResumeFileOutcomes.Companion.PDF_BYTES
import tallyvane.resume.web.ResumeFileOutcomes.Companion.WORD_BYTES
import tallyvane.resume.web.ResumeRoutesHarness.Companion.ADA
import tallyvane.resume.web.ResumeRoutesHarness.Companion.EVE
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.VACANCY
import tallyvane.resume.web.ResumeRoutesHarness.Companion.reading

private const val PDF_TYPE = "application/pdf"
private const val WORD_TYPE = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
private const val NO_STORE = "no-store"

class ResumeFileRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }

            /**
             * Installs the routes of [harness] for [callers] and asks for [path].
             */
            suspend fun ApplicationTestBuilder.downloading(
                harness: ResumeRoutesHarness,
                path: String,
                callers: Callers = signedIn,
            ): HttpResponse {
                application { harness.api(callers).install(this) }
                return reading(path)
            }

            "sends the Word file as an attachment that no cache keeps and no browser sniffs" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=word")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.bodyAsBytes().toList() shouldBe WORD_BYTES.toList()
                    answer.headers[HttpHeaders.ContentType] shouldStartWith WORD_TYPE
                    answer.headers[HttpHeaders.ContentDisposition] shouldBe
                        "attachment; filename=\"resume.docx\"; filename*=UTF-8''resume.docx"
                    answer.headers.getAll(HttpHeaders.CacheControl) shouldBe listOf(NO_STORE)
                    answer.headers["X-Content-Type-Options"] shouldBe "nosniff"
                }
            }

            "sends the PDF file as an attachment that no cache keeps and no browser sniffs" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=pdf")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.bodyAsBytes().toList() shouldBe PDF_BYTES.toList()
                    answer.headers[HttpHeaders.ContentType] shouldStartWith PDF_TYPE
                    answer.headers[HttpHeaders.ContentDisposition] shouldBe
                        "attachment; filename=\"resume.pdf\"; filename*=UTF-8''resume.pdf"
                    answer.headers.getAll(HttpHeaders.CacheControl) shouldBe listOf(NO_STORE)
                    answer.headers["X-Content-Type-Options"] shouldBe "nosniff"
                }
            }

            "answers 404 when no resume was built for the vacancy yet" {
                testApplication {
                    val harness = ResumeRoutesHarness()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=pdf")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers.getAll(HttpHeaders.CacheControl) shouldBe listOf(NO_STORE)
                    answer.bodyAsText() shouldContain "There is no résumé for this vacancy yet."
                }
            }

            "answers 404 for another person's resume, as for a resume that does not exist" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    val eve = Callers { Caller.Signed(EVE, SESSION) }

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=pdf", eve)

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "There is no résumé for this vacancy yet."
                }
            }

            "answers 404 for a vacancy that is not an identifier" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/not-an-id?format=pdf")

                    answer.status shouldBe HttpStatusCode.NotFound
                }
            }

            "answers 422 for a format that is not known, or for no format at all" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()

                    val unknown = downloading(harness, "/api/v1/resume-file/$VACANCY?format=xls")

                    unknown.status shouldBe HttpStatusCode.UnprocessableEntity
                    unknown.headers.getAll(HttpHeaders.CacheControl) shouldBe listOf(NO_STORE)
                    unknown.bodyAsText() shouldContain "This file format is not known."
                }
            }

            "answers 422 when the format is left out" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                }
            }

            "answers 503 when the PDF cannot be made" {
                testApplication {
                    val harness = ResumeRoutesHarness(
                        files = ResumeFileOutcomes(pdf = ResumeFileRenderingOutcome.Failed("renderer down")),
                    )
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=pdf")

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.headers.getAll(HttpHeaders.CacheControl) shouldBe listOf(NO_STORE)
                    answer.bodyAsText() shouldContain "The file cannot be made right now. Try again later."
                }
            }

            "answers 503 and hands out no PDF when the PDF does not read back to the resume" {
                testApplication {
                    val harness = ResumeRoutesHarness(
                        files = ResumeFileOutcomes(
                            readable = ResumeFileReadabilityOutcome.Unreadable(listOf("Built the billing service")),
                        ),
                    )
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=pdf")

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.headers[HttpHeaders.ContentDisposition] shouldBe null
                    answer.bodyAsText() shouldContain "The file cannot be made right now. Try again later."
                }
            }

            "answers 503 when the Word file cannot be made" {
                testApplication {
                    val harness = ResumeRoutesHarness(
                        files = ResumeFileOutcomes(word = ResumeFileRenderingOutcome.Failed("writer down")),
                    )
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=word")

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.headers.getAll(HttpHeaders.CacheControl) shouldBe listOf(NO_STORE)
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()

                    val answer = downloading(harness, "/api/v1/resume-file/$VACANCY?format=pdf", Callers.Anonymous())

                    answer.status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
