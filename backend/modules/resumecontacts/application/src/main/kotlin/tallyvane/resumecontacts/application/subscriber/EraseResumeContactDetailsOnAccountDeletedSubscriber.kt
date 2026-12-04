package tallyvane.resumecontacts.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.platform.events.EventSubscriber
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting its contact details.
 *
 * Runs in the transaction that deletes the account, so the details go in the same commit as the account.
 */
public class EraseResumeContactDetailsOnAccountDeletedSubscriber(private val details: ResumeContactDetailsRepository) :
    EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> details.eraseOf(account.value) }
    }

    override fun toString(): String = "EraseResumeContactDetailsOnAccountDeletedSubscriber($details)"
}
