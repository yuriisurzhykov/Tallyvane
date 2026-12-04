package tallyvane.experience.application.port.storage

import tallyvane.experience.domain.entry.ExperienceEntry
import kotlin.uuid.Uuid

/**
 * Where what people said about their work is kept. An entry never changes, so it is saved once.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own.
 */
public interface ExperienceEntryRepository {
    /**
     * Keeps a new entry.
     */
    public fun save(entry: ExperienceEntry)

    /**
     * The entry [id], or null when there is none.
     */
    public fun find(id: Uuid): ExperienceEntry?

    /**
     * The entries among [ids] that are kept, in no particular order.
     */
    public fun findAll(ids: List<Uuid>): List<ExperienceEntry>

    /**
     * Every entry of [account], in no particular order.
     */
    public fun ofAccount(account: Uuid): List<ExperienceEntry>

    /**
     * Forgets the entries of [account] and nothing else. The facts that quote them are erased first.
     */
    public fun eraseOf(account: Uuid)
}
