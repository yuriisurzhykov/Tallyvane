package tallyvane.nextstep.application.port.storage

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory sent-reminder repository judged by the same suite the Postgres one is.
 */
class SentNextStepReminderRepositoryFakeSpec : SentNextStepReminderRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val sent: SentNextStepReminderRepository = SentNextStepReminderRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
