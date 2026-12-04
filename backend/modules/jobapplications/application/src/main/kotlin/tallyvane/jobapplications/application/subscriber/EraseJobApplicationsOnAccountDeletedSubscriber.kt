package tallyvane.jobapplications.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.platform.events.EventSubscriber
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting its applications and their history.
 *
 * Runs in the transaction that deletes the account, so the applications go in the same commit as the account.
 */
public class EraseJobApplicationsOnAccountDeletedSubscriber(private val applications: JobApplicationRepository) :
    EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> applications.eraseOf(account.value) }
    }

    override fun toString(): String = "EraseJobApplicationsOnAccountDeletedSubscriber($applications)"
}
