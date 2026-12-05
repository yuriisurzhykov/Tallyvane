package tallyvane.resume.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.resume.web.ResumeRoutesHarness.Companion.ADA
import tallyvane.resume.web.ResumeRoutesHarness.Companion.SESSION
import tallyvane.resume.web.ResumeRoutesHarness.Companion.VACANCY
import tallyvane.resume.web.ResumeRoutesHarness.Companion.reading

class ResumeRoutesSpec :
    StringSpec(
        {
            val signedIn = Callers { Caller.Signed(ADA, SESSION) }

            "answers the resume of the vacancy in snake_case, never cached, and asks the model for nothing" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = reading("/api/v1/tailored-resume/$VACANCY")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    val text = answer.bodyAsText()
                    text shouldContain "\"headline\":\"Backend Engineer\""
                    text shouldContain "\"frozen\":false"
                    text shouldContain "\"style\":\"verbatim\""
                    text shouldContain "\"quote\":\"built the billing service in kotlin\""
                    text shouldContain "\"said_at\":\"2021-06-01T00:00:00Z\""
                    text shouldContain "\"name\":\"plain\",\"suits_ats\":true,\"chosen\":true"
                    text shouldNotContain "\"saidAt\""
                }
            }

            "shows a frozen resume as frozen" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume(frozen = true)
                    application { harness.api(signedIn).install(this) }

                    val answer = reading("/api/v1/tailored-resume/$VACANCY")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.bodyAsText() shouldContain "\"frozen\":true"
                }
            }

            "answers 404 when no resume was built for the vacancy yet" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    application { harness.api(signedIn).install(this) }

                    val answer = reading("/api/v1/tailored-resume/$VACANCY")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "There is no résumé for this vacancy yet."
                }
            }

            "answers 404 for a vacancy that is not an identifier" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(signedIn).install(this) }

                    val answer = reading("/api/v1/tailored-resume/not-an-id")

                    answer.status shouldBe HttpStatusCode.NotFound
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = ResumeRoutesHarness()
                    harness.seedResume()
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = reading("/api/v1/tailored-resume/$VACANCY")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                }
            }
        },
    )
