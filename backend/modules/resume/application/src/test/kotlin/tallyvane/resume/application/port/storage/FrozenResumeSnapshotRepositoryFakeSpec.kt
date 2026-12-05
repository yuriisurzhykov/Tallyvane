package tallyvane.resume.application.port.storage

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory copy repository judged by the same suite a database one is judged by.
 */
class FrozenResumeSnapshotRepositoryFakeSpec : FrozenResumeSnapshotRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val snapshots: FrozenResumeSnapshotRepository = FrozenResumeSnapshotRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
