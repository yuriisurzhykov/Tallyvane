package tallyvane.vacancymatching.application.port.storage

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class VacancyExperienceComparisonRepositoryFakeSpec : VacancyExperienceComparisonRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val comparisons: VacancyExperienceComparisonRepository = VacancyExperienceComparisonRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
