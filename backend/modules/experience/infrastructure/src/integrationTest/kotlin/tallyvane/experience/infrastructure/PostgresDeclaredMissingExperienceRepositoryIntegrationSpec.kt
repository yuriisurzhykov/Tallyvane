package tallyvane.experience.infrastructure

import tallyvane.experience.application.DeclaredMissingExperienceRepositoryConformance
import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.infrastructure.factory.ExperienceInfrastructureFactory
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence

/**
 * The adapter over Postgres, judged by the suite the fake already passes (ADR-046).
 */
class PostgresDeclaredMissingExperienceRepositoryIntegrationSpec : DeclaredMissingExperienceRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        val storage = ExperienceInfrastructureFactory()
        return object : Subject {
            override val declarations: DeclaredMissingExperienceRepository = storage.declaredMissing()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
