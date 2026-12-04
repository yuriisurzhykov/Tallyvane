package tallyvane.nextstep.infrastructure

import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepository
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepositoryConformance
import tallyvane.nextstep.infrastructure.factory.NextStepInfrastructureFactory
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence

/**
 * The adapter over Postgres, judged by the same suite the in-memory fake passes.
 */
class PostgresSentNextStepReminderRepositoryIntegrationSpec : SentNextStepReminderRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val sent: SentNextStepReminderRepository = NextStepInfrastructureFactory().sentReminders()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
