package tallyvane.experience.application

import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class ExperienceEntryRepositoryFakeSpec : ExperienceEntryRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val entries: ExperienceEntryRepository = ExperienceEntryRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
