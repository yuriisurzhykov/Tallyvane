package tallyvane.nextstep.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepository
import tallyvane.platform.events.EventSubscriber
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting its reminder settings and every reminder record it had.
 *
 * Runs in the transaction that deletes the account, so the erasure commits together with the deletion.
 */
public class EraseNextStepRemindersOnAccountDeletedSubscriber(
    private val settings: NextStepReminderSettingsRepository,
    private val sent: SentNextStepReminderRepository,
) : EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId ->
            settings.eraseOf(account.value)
            sent.eraseOf(account.value)
        }
    }

    override fun toString(): String = "EraseNextStepRemindersOnAccountDeletedSubscriber"
}
