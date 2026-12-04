package tallyvane.experience.application.port.storage

import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import kotlin.uuid.Uuid

/**
 * Where people's statements that they have no experience of something are kept.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own.
 */
public interface DeclaredMissingExperienceRepository {
    /**
     * Every statement of [account], in no particular order.
     */
    public fun ofAccount(account: Uuid): List<DeclaredMissingExperience>

    /**
     * Keeps [declaration]. Where its account has already declared the same topic, written the same way, the first
     * statement stays as it was.
     */
    public fun add(declaration: DeclaredMissingExperience)

    /**
     * Forgets the statements of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
