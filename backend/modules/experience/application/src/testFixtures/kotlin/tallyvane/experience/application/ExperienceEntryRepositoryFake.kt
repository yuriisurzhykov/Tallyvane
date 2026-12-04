package tallyvane.experience.application

import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.domain.entry.ExperienceEntry
import kotlin.uuid.Uuid

/**
 * An in-memory [ExperienceEntryRepository] for the tests of the use cases.
 */
class ExperienceEntryRepositoryFake : ExperienceEntryRepository {
    private val kept = linkedMapOf<Uuid, ExperienceEntry>()

    override fun save(entry: ExperienceEntry) {
        kept[entry.id()] = entry
    }

    override fun find(id: Uuid): ExperienceEntry? = kept[id]

    override fun findAll(ids: List<Uuid>): List<ExperienceEntry> = kept.values.filter { it.id() in ids }

    override fun ofAccount(account: Uuid): List<ExperienceEntry> = kept.values.filter { it.isOf(account) }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
    }

    override fun toString(): String = "ExperienceEntryRepositoryFake(${kept.size})"
}
