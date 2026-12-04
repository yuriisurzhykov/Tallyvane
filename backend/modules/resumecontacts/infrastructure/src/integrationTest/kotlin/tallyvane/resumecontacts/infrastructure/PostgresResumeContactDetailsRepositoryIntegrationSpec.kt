package tallyvane.resumecontacts.infrastructure

import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import tallyvane.resumecontacts.application.ResumeContactDetailsRepositoryConformance
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import tallyvane.resumecontacts.infrastructure.factory.ResumeContactsInfrastructureFactory
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

/**
 * The adapter over Postgres, judged by the suite the fake already passes (ADR-046), and by what only a row can do.
 */
class PostgresResumeContactDetailsRepositoryIntegrationSpec : ResumeContactDetailsRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }

        "keeps an absent field as null when the row is read back" {
            val subject = fresh()
            val made = ResumeContactDetails.of(ADA, ResumeContactFields("Ada", null, null, null, null, null, null))

            subject.transactions.inTransaction {
                subject.details.save(made)
                Verdict.Commit(Unit)
            }
            val read = subject.transactions.inTransaction {
                Verdict.Rollback(subject.details.find(ADA))
            }

            read shouldBe made
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val details: ResumeContactDetailsRepository = ResumeContactsInfrastructureFactory().repository()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
