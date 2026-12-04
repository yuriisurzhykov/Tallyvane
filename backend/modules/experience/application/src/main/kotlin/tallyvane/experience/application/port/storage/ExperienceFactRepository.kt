package tallyvane.experience.application.port.storage

import tallyvane.experience.domain.fact.ExperienceFact
import kotlin.uuid.Uuid

/**
 * Where the facts about people's work are kept with their quotes, and the revision of each account's experience.
 *
 * A fact quotes entries and may hang on a workplace, so those are saved before it. Methods run inside the
 * transaction of whoever calls them and open none of their own.
 */
public interface ExperienceFactRepository {
    /**
     * The facts of [account] that nothing has replaced, in no particular order.
     */
    public fun liveOfAccount(account: Uuid): List<ExperienceFact>

    /**
     * The fact [id], replaced or not, or null when there is none.
     */
    public fun find(id: Uuid): ExperienceFact?

    /**
     * Keeps each of [facts], replacing what was kept under its id.
     */
    public fun save(facts: List<ExperienceFact>)

    /**
     * The revision of the experience of [account]; zero where it was never advanced.
     */
    public fun revisionOf(account: Uuid): Long

    /**
     * Raises the revision of [account] by one and answers the new one.
     */
    public fun advanceRevision(account: Uuid): Long

    /**
     * Forgets the facts and the revision of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
