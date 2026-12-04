package tallyvane.jobpreferences.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.platform.events.EventSubscriber
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting its job preferences (ADR-090).
 *
 * Runs in the transaction that deletes the account, so the preferences go in the same commit as the account.
 */
public class EraseJobSearchPreferencesOnAccountDeletedSubscriber(
    private val preferences: JobSearchPreferencesRepository,
) : EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> preferences.eraseOf(account.value) }
    }

    override fun toString(): String = "EraseJobSearchPreferencesOnAccountDeletedSubscriber($preferences)"
}
