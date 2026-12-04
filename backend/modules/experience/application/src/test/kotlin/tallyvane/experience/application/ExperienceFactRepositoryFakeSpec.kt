package tallyvane.experience.application

import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class ExperienceFactRepositoryFakeSpec : ExperienceFactRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val facts: ExperienceFactRepository = ExperienceFactRepositoryFake()
        override val entries: ExperienceEntryRepository = ExperienceEntryRepositoryFake()
        override val workplaces: WorkplaceRepository = WorkplaceRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
