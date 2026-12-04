package tallyvane.resume.application.port.storage

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory repository judged by the same suite a database one is judged by.
 */
class ResumeRepositoryFakeSpec : ResumeRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val resumes: ResumeRepository = ResumeRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
