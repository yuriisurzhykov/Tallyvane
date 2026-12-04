package tallyvane.experience.application.port.storage

import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

/**
 * Where the places people worked at are kept.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own.
 */
public interface WorkplaceRepository {
    /**
     * Every workplace of [account], in no particular order.
     */
    public fun ofAccount(account: Uuid): List<Workplace>

    /**
     * The workplace [id], or null when there is none.
     */
    public fun find(id: Uuid): Workplace?

    /**
     * Keeps [workplace], replacing what was kept under its id.
     */
    public fun save(workplace: Workplace)

    /**
     * Forgets the workplaces of [account] and nothing else. The facts that hang on them are erased first.
     */
    public fun eraseOf(account: Uuid)
}
