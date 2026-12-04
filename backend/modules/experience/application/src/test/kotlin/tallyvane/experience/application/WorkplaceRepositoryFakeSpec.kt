package tallyvane.experience.application

import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class WorkplaceRepositoryFakeSpec : WorkplaceRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val workplaces: WorkplaceRepository = WorkplaceRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
