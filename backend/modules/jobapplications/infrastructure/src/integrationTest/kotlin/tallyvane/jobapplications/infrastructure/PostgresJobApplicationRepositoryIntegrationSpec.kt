package tallyvane.jobapplications.infrastructure

import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.application.JobApplicationRepositoryConformance
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.JobInterviewAppointment
import tallyvane.jobapplications.infrastructure.factory.JobApplicationsInfrastructureFactory
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val LATER: Instant = Instant.parse("2026-12-04T09:00:00Z")

/**
 * The adapter over Postgres, judged by the suite the fake already passes, and by what only a row can do.
 */
class PostgresJobApplicationRepositoryIntegrationSpec : JobApplicationRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }

        "keeps the typed company, the interview with its zone, and the history with its interview" {
            val subject = fresh()
            val interview = JobInterviewAppointment(LATER, ZoneId.of("Europe/Kyiv"))
            val made = JobApplication.opened(
                JobApplicationIdentity(APPLICATION, ADA, VACANCY),
                JobApplicationChange(AT, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
            ).companyEntered("Acme")
                .interviewScheduled(
                    interview,
                    JobApplicationChange(LATER, Uuid.parse("00000000-0000-7000-8000-0000000000e2")),
                )
                .movedTo(
                    JobApplicationStatus.Interview,
                    JobApplicationChange(LATER, Uuid.parse("00000000-0000-7000-8000-0000000000e3")),
                )
            subject.transactions.inTransaction {
                subject.applications.save(made)
                Verdict.Commit(Unit)
            }

            val read = subject.transactions.inTransaction { Verdict.Rollback(subject.applications.find(APPLICATION)) }

            read shouldBe made
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val applications: JobApplicationRepository = JobApplicationsInfrastructureFactory().applications()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
