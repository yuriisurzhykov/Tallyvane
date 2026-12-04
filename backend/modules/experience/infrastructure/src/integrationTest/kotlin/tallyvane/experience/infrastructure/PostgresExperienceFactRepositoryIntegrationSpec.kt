package tallyvane.experience.infrastructure

import tallyvane.experience.application.ExperienceFactRepositoryConformance
import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.infrastructure.factory.ExperienceInfrastructureFactory
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence

/**
 * The adapter over Postgres, judged by the suite the fake already passes (ADR-046).
 */
class PostgresExperienceFactRepositoryIntegrationSpec : ExperienceFactRepositoryConformance() {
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
            override val facts: ExperienceFactRepository = storage.facts()
            override val entries: ExperienceEntryRepository = storage.entries()
            override val workplaces: WorkplaceRepository = storage.workplaces()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
