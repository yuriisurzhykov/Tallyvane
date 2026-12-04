package tallyvane.vacancymatching.infrastructure

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryConformance
import tallyvane.vacancymatching.infrastructure.factory.VacancyMatchingInfrastructureFactory

/**
 * The adapter over Postgres, judged by the same suite the in-memory fake passes.
 */
class PostgresVacancyExperienceComparisonRepositoryIntegrationSpec :
    VacancyExperienceComparisonRepositoryConformance() {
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
            override val comparisons: VacancyExperienceComparisonRepository =
                VacancyMatchingInfrastructureFactory().comparisons()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
