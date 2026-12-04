package tallyvane.jobapplications.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val OTHER_APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val LATER: Instant = Instant.parse("2026-12-04T09:00:00Z")

private fun opened(id: Uuid, account: Uuid, vacancy: Uuid, recordHex: String): JobApplication = JobApplication.opened(
    JobApplicationIdentity(id, account, vacancy),
    JobApplicationChange(AT, Uuid.parse("00000000-0000-7000-8000-00000000000$recordHex")),
)

/**
 * The behaviour every [JobApplicationRepository] must show. Each adapter and each fake runs this same suite.
 */
abstract class JobApplicationRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val applications: JobApplicationRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "gives back the application that was saved, with its status and its history" {
            val subject = fresh()
            val saved = opened(APPLICATION, ADA, VACANCY, "1")
                .movedTo(
                    JobApplicationStatus.Sent,
                    JobApplicationChange(LATER, Uuid.parse("00000000-0000-7000-8000-0000000000e2")),
                )
            subject.inOwn { subject.applications.save(saved) }

            subject.inOwn { subject.applications.find(APPLICATION) } shouldBe saved
        }

        "finds the application of a vacancy for its own account only" {
            val subject = fresh()
            subject.inOwn { subject.applications.save(opened(APPLICATION, ADA, VACANCY, "1")) }

            subject.inOwn { subject.applications.findByVacancy(ADA, VACANCY)?.id() } shouldBe APPLICATION
            subject.inOwn { subject.applications.findByVacancy(GRACE, VACANCY) } shouldBe null
            subject.inOwn { subject.applications.findByVacancy(ADA, OTHER_VACANCY) } shouldBe null
        }

        "searches the company by a part of its name, ignoring case" {
            val subject = fresh()
            subject.inOwn {
                subject.applications.save(opened(APPLICATION, ADA, VACANCY, "1").companyEntered("Acme Labs"))
                subject.applications.save(opened(OTHER_APPLICATION, ADA, OTHER_VACANCY, "2").companyEntered("Other"))
            }

            subject.inOwn { subject.applications.ofAccount(ADA, "acme") }.map { it.id() } shouldBe listOf(APPLICATION)
        }

        "erases the applications of one account and leaves the others" {
            val subject = fresh()
            subject.inOwn {
                subject.applications.save(opened(APPLICATION, ADA, VACANCY, "1"))
                subject.applications.save(opened(OTHER_APPLICATION, GRACE, VACANCY, "2"))
            }

            subject.inOwn { subject.applications.eraseOf(ADA) }

            subject.inOwn { subject.applications.find(APPLICATION) } shouldBe null
            subject.inOwn { subject.applications.ofAccount(GRACE, null).map { it.id() } } shouldBe
                listOf(OTHER_APPLICATION)
        }

        "answers nothing for an identifier it never kept" {
            val subject = fresh()

            subject.inOwn { subject.applications.find(APPLICATION) } shouldBe null
        }
    }
}
