package tallyvane.nextstep.application.port.storage

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake

/**
 * The in-memory settings repository judged by the same suite the Postgres one is.
 */
class NextStepReminderSettingsRepositoryFakeSpec : NextStepReminderSettingsRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val settings: NextStepReminderSettingsRepository = NextStepReminderSettingsRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
