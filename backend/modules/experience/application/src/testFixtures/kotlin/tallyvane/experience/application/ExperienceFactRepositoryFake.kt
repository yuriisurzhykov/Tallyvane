package tallyvane.experience.application

import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.domain.fact.ExperienceFact
import kotlin.uuid.Uuid

/**
 * An in-memory [ExperienceFactRepository] for the tests of the use cases.
 */
class ExperienceFactRepositoryFake : ExperienceFactRepository {
    private val kept = linkedMapOf<Uuid, ExperienceFact>()
    private val revisions = mutableMapOf<Uuid, Long>()

    override fun liveOfAccount(account: Uuid): List<ExperienceFact> =
        kept.values.filter { it.isOf(account) && it.isLive() }

    override fun find(id: Uuid): ExperienceFact? = kept[id]

    override fun save(facts: List<ExperienceFact>) {
        facts.forEach { kept[it.id()] = it }
    }

    override fun revisionOf(account: Uuid): Long = revisions[account] ?: 0L

    override fun advanceRevision(account: Uuid): Long {
        val next = revisionOf(account) + 1
        revisions[account] = next
        return next
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
        revisions.remove(account)
    }

    override fun toString(): String = "ExperienceFactRepositoryFake(${kept.size})"
}
