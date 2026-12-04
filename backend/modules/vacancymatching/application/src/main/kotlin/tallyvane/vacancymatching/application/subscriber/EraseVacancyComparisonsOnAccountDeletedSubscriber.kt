package tallyvane.vacancymatching.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.platform.events.EventSubscriber
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting every comparison it had.
 *
 * Runs in the transaction that deletes the account, so the erasure commits together with the deletion.
 */
public class EraseVacancyComparisonsOnAccountDeletedSubscriber(
    private val comparisons: VacancyExperienceComparisonRepository,
) : EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> comparisons.eraseOf(account.value) }
    }

    override fun toString(): String = "EraseVacancyComparisonsOnAccountDeletedSubscriber"
}
