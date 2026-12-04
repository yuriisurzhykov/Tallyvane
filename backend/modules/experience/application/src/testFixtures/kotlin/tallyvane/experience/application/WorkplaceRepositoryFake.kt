package tallyvane.experience.application

import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

/**
 * An in-memory [WorkplaceRepository] for the tests of the use cases.
 */
class WorkplaceRepositoryFake : WorkplaceRepository {
    private val kept = linkedMapOf<Uuid, Workplace>()

    override fun ofAccount(account: Uuid): List<Workplace> = kept.values.filter { it.isOf(account) }

    override fun find(id: Uuid): Workplace? = kept[id]

    override fun save(workplace: Workplace) {
        kept[workplace.id()] = workplace
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
    }

    override fun toString(): String = "WorkplaceRepositoryFake(${kept.size})"
}
