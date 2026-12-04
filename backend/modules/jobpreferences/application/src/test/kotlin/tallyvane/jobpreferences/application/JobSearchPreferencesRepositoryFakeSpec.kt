package tallyvane.jobpreferences.application

import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class JobSearchPreferencesRepositoryFakeSpec : JobSearchPreferencesRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val preferences: JobSearchPreferencesRepository = JobSearchPreferencesRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
