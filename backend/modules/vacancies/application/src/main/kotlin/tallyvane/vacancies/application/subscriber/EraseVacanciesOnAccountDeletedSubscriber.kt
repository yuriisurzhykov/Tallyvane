package tallyvane.vacancies.application.subscriber

import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.platform.events.EventSubscriber
import tallyvane.vacancies.application.port.storage.VacancyRepository
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting its vacancies and their requirements.
 *
 * Runs in the transaction that deletes the account, so the vacancies go in the same commit as the account.
 */
public class EraseVacanciesOnAccountDeletedSubscriber(private val vacancies: VacancyRepository) :
    EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId -> vacancies.eraseOf(account.value) }
    }

    override fun toString(): String = "EraseVacanciesOnAccountDeletedSubscriber($vacancies)"
}
