package tallyvane.resume.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.platform.events.EventSubscriber
import tallyvane.resume.application.port.storage.ResumeRepository
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting its resumes and their lines.
 *
 * Runs in the transaction that deletes the account, so the resumes go in the same commit as the account.
 */
public class EraseResumesOnAccountDeletedSubscriber(private val resumes: ResumeRepository) :
    EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> resumes.eraseOf(account.value) }
    }

    override fun toString(): String = "EraseResumesOnAccountDeletedSubscriber($resumes)"
}
