package tallyvane.jobapplications.application

import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

class JobApplicationRepositoryFakeSpec : JobApplicationRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val applications: JobApplicationRepository = JobApplicationRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
