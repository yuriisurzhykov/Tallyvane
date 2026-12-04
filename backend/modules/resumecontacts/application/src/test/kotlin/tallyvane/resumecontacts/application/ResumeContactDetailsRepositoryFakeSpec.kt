package tallyvane.resumecontacts.application

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository

/**
 * The in-memory repository judged by the same suite the Postgres one is.
 */
class ResumeContactDetailsRepositoryFakeSpec : ResumeContactDetailsRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val details: ResumeContactDetailsRepository = ResumeContactDetailsRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
