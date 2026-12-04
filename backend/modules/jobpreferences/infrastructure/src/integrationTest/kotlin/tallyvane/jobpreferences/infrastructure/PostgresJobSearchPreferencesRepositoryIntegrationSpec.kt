package tallyvane.jobpreferences.infrastructure

import io.kotest.matchers.shouldBe
import tallyvane.jobpreferences.application.JobSearchPreferencesRepositoryConformance
import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.jobpreferences.infrastructure.factory.JobPreferencesInfrastructureFactory
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

/**
 * The adapter over Postgres, judged by the suite the fake already passes (ADR-046), and by what only a row can do.
 */
class PostgresJobSearchPreferencesRepositoryIntegrationSpec : JobSearchPreferencesRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }

        "turns a line break inside an item into a space, since a row keeps its items on lines" {
            val subject = fresh()
            val made = JobSearchPreferences.of(
                ADA,
                null,
                JobSearchPreferenceLists(listOf("Berlin\nGermany"), listOf("Android\r\nengineer")),
            )

            subject.transactions.inTransaction {
                subject.preferences.save(made)
                Verdict.Commit(Unit)
            }
            val read = subject.transactions.inTransaction {
                Verdict.Rollback(subject.preferences.find(ADA))
            }

            read shouldBe JobSearchPreferences.restore(
                ADA,
                null,
                JobSearchPreferenceLists(listOf("Berlin Germany"), listOf("Android engineer")),
            )
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val preferences: JobSearchPreferencesRepository =
                JobPreferencesInfrastructureFactory().preferences()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
