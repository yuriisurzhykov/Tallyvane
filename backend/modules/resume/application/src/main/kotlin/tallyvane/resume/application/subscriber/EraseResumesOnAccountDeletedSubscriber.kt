package tallyvane.resume.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.platform.events.EventSubscriber
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepository
import tallyvane.resume.application.port.storage.ResumeRepository
import kotlin.reflect.KClass
import kotlin.uuid.Uuid

/**
 * Answers an account being deleted by forgetting its resumes, their lines and the copies of its sent resumes.
 *
 * Runs in the transaction that deletes the account, so everything goes in the same commit as the account.
 */
public class EraseResumesOnAccountDeletedSubscriber(
    private val resumes: ResumeRepository,
    private val snapshots: FrozenResumeSnapshotRepository,
) : EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> erase(account.value) }
    }

    private fun erase(account: Uuid) {
        resumes.eraseOf(account)
        snapshots.eraseOf(account)
    }

    override fun toString(): String = "EraseResumesOnAccountDeletedSubscriber($resumes, $snapshots)"
}
