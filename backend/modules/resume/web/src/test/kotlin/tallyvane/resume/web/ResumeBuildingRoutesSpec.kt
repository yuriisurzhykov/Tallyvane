package tallyvane.resume.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.web.ResumeRoutesHarness.Companion.ADA
import tallyvane.resume.web.ResumeRoutesHarness.Companion.EVE
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.VACANCY
import tallyvane.resume.web.ResumeRoutesHarness.Companion.comparison
import tallyvane.resume.web.ResumeRoutesHarness.Companion.experienceWith
import tallyvane.resume.web.ResumeRoutesHarness.Companion.posting

class ResumeBuildingRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }
            val body = """{"vacancy_id":"$VACANCY"}"""

            "builds the resume, answers the screen in snake_case, and is never cached" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val text = answer.bodyAsText()
                    text shouldContain "\"headline\""
                    text shouldContain "\"frozen\":false"
                    text shouldContain "\"name\":\"plain\",\"suits_ats\":true,\"chosen\":true"
                    harness.resumes.find(ADA, VACANCY) shouldNotBe null
                }
            }

            "answers 404 when the vacancy is not the person's, and keeps nothing" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.vacancies.forget(ADA, VACANCY)
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    answer.bodyAsText() shouldContain "This vacancy was not found."
                    harness.resumes.find(ADA, VACANCY) shouldBe null
                }
            }

            "answers 409 when the vacancy was never compared" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.comparisons.forget(ADA, VACANCY)
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "Compare this vacancy with your experience first."
                }
            }

            "answers 409 when the comparison is outdated" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.comparisons.keep(ADA, comparison(openQuestions = 0, outdated = true))
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "Compare this vacancy with your experience first."
                }
            }

            "answers 409 when open questions remain" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.comparisons.keep(ADA, comparison(openQuestions = 2, outdated = false))
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "Answer the open questions about this vacancy first."
                }
            }

            "answers 409 when the experience holds nothing to show" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.experience.keep(ADA, experienceWith(emptyList()))
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "There is nothing in your experience to put in a résumé yet."
                }
            }

            "answers 409 when the resume was sent and is frozen" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume(frozen = true)
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.Conflict
                    answer.bodyAsText() shouldContain "This résumé was sent and cannot be changed."
                }
            }

            "answers 503 when the model cannot write, and keeps nothing" {
                testApplication {
                    val harness = ResumeRoutesHarness(answer = ResumeWritingOutcome.Unavailable())
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.ServiceUnavailable
                    answer.bodyAsText() shouldContain "The résumé cannot be written right now. Try again later."
                    harness.resumes.find(ADA, VACANCY) shouldBe null
                }
            }

            "answers 429 when today's allowance for the model is spent, and keeps nothing" {
                testApplication {
                    val harness = ResumeRoutesHarness(answer = ResumeWritingOutcome.OverBudget())
                    application { harness.api(signedIn).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.TooManyRequests
                    answer.bodyAsText() shouldContain "Today's limit is used up, try again tomorrow."
                    harness.resumes.find(ADA, VACANCY) shouldBe null
                }
            }

            "answers 404 for a vacancy of another person" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(EVE, SESSION) }).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.NotFound
                    harness.resumes.find(EVE, VACANCY) shouldBe null
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = posting("/api/v1/resumes", body)

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    harness.resumes.find(ADA, VACANCY) shouldBe null
                }
            }
        },
    )
