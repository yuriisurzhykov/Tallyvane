package tallyvane.jobapplications.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldStartWith
import io.ktor.client.request.get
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
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.fromApp
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")

// Every case has a ledger of its own and sends one changing request, so one key serves the cases that change.
private const val KEY = "0199a000-0000-7000-8000-000000000300"

private fun seeded(harness: JobApplicationRoutesHarness) {
    harness.applications.save(
        JobApplication.opened(
            JobApplicationIdentity(APPLICATION, ADA, VACANCY),
            JobApplicationChange(JobApplicationRoutesHarness.AT, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
        ),
    )
}

private suspend fun ApplicationTestBuilder.putting(path: String, body: String): HttpResponse =
    client.put("/api/v1$path") {
        fromApp()
        header("Idempotency-Key", KEY)
        contentType(ContentType.Application.Json)
        setBody(body)
    }

class JobApplicationRoutesSpec :
    StringSpec(
        {
            "lists the applications in groups with snake_case keys, and is never cached" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/job-applications")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "\"group\":\"needs_action\""
                    answer.bodyAsText() shouldContain "\"vacancy_id\":\"$VACANCY\""
                }
            }

            "shows one application with its history" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/job-application/$APPLICATION")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.bodyAsText() shouldContain "\"kind\":\"vacancy_added\""
                }
            }

            "answers 404 for another account's application" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(GRACE, SESSION) }).install(this) }

                    val answer = client.get("/api/v1/job-application/$APPLICATION")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                    answer.bodyAsText() shouldContain "This application was not found."
                }
            }

            "moves the status and answers with the application as it now stands" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting("/job-application-status/$APPLICATION", """{"status":"sent"}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "\"status\":\"sent\""
                }
            }

            "answers 422 for a status that is none of the six" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting("/job-application-status/$APPLICATION", """{"status":"hired"}""")

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "This status is not known."
                }
            }

            "answers 422 for a time zone the platform does not know" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting(
                        "/job-application-interview/$APPLICATION",
                        """{"at":"2026-12-04T15:00:00+02:00","zone":"Mars/Base"}""",
                    )

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "This time zone is not known."
                }
            }

            "answers 400 for an interview time that cannot be read" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting(
                        "/job-application-interview/$APPLICATION",
                        """{"at":"tomorrow","zone":"UTC"}""",
                    )

                    answer.status shouldBe HttpStatusCode.BadRequest
                    answer.bodyAsText() shouldContain "The interview time cannot be read."
                }
            }

            "answers 422 for a company name longer than the backend keeps" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting(
                        "/job-application-company/$APPLICATION",
                        """{"company":"${"x".repeat(201)}"}""",
                    )

                    answer.status shouldBe HttpStatusCode.UnprocessableEntity
                    answer.bodyAsText() shouldContain "This company name is too long."
                }
            }

            "sets the interview of an application, and answers with it" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting(
                        "/job-application-interview/$APPLICATION",
                        """{"at":"2026-12-04T15:00:00+02:00","zone":"Europe/Kyiv"}""",
                    )

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "\"interview_zone\":\"Europe/Kyiv\""
                    answer.bodyAsText() shouldContain "\"interview_at\":\"2026-12-04T13:00:00Z\""
                }
            }

            "answers 404 when the interview is set for another account's application" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(GRACE, SESSION) }).install(this) }

                    val answer = putting(
                        "/job-application-interview/$APPLICATION",
                        """{"at":"2026-12-04T15:00:00+02:00","zone":"Europe/Kyiv"}""",
                    )

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "This application was not found."
                }
            }

            "answers 404 when the status is changed for another account's application" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(GRACE, SESSION) }).install(this) }

                    val answer = putting("/job-application-status/$APPLICATION", """{"status":"sent"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.bodyAsText() shouldContain "This application was not found."
                }
            }

            "answers 404 when the company is set for an application that is not kept" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting("/job-application-company/$APPLICATION", """{"company":"Acme"}""")

                    answer.status shouldBe HttpStatusCode.NotFound
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "This application was not found."
                }
            }

            "sets the company of an application, and answers with it" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                    val answer = putting("/job-application-company/$APPLICATION", """{"company":"  Acme Labs "}""")

                    answer.status shouldBe HttpStatusCode.OK
                    answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    answer.bodyAsText() shouldContain "\"company\":\"Acme Labs\""
                }
            }

            "is closed to a change with no session" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = putting("/job-application-status/$APPLICATION", """{"status":"sent"}""")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                }
            }

            "is closed to a request with no session" {
                testApplication {
                    val harness = JobApplicationRoutesHarness()
                    seeded(harness)
                    application { harness.api(Callers.Anonymous()).install(this) }

                    val answer = client.get("/api/v1/job-applications")

                    answer.status shouldBe HttpStatusCode.Unauthorized
                    answer.headers[HttpHeaders.ContentType] shouldStartWith "application/problem+json"
                }
            }
        },
    )
