package tallyvane.experience.application

import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class DeclaredMissingExperienceRepositoryFakeSpec : DeclaredMissingExperienceRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val declarations: DeclaredMissingExperienceRepository = DeclaredMissingExperienceRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
