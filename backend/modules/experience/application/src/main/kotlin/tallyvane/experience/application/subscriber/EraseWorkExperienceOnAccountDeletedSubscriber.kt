package tallyvane.experience.application.subscriber

import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.platform.events.EventSubscriber
import kotlin.reflect.KClass

/**
 * Answers an account being deleted by forgetting everything it told about its work.
 *
 * Runs in the transaction that deletes the account, so it all goes in the same commit as the account.
 */
public class EraseWorkExperienceOnAccountDeletedSubscriber(
    private val repositories: ExperienceRepositories,
    private val declarations: DeclaredMissingExperienceRepository,
) : EventSubscriber<AccountDeleted> {
    override val eventType: KClass<AccountDeleted> = AccountDeleted::class

    override fun on(event: AccountDeleted) {
        event.reportTo { account: AccountId ->
            // Facts first: in storage they point at the entries they quote and the workplaces they hang on.
            repositories.facts.eraseOf(account.value)
            repositories.entries.eraseOf(account.value)
            repositories.workplaces.eraseOf(account.value)
            declarations.eraseOf(account.value)
        }
    }

    override fun toString(): String = "EraseWorkExperienceOnAccountDeletedSubscriber"
}
