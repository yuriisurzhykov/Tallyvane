package tallyvane.resume.infrastructure

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.application.port.storage.ResumeRepositoryConformance
import tallyvane.resume.infrastructure.factory.ResumeInfrastructureFactory

/**
 * The adapter over Postgres, judged by the same suite the in-memory fake passes.
 */
class PostgresResumeRepositoryIntegrationSpec : ResumeRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val resumes: ResumeRepository = ResumeInfrastructureFactory().resumes()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
