package tallyvane.experience.application

import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import kotlin.uuid.Uuid

/**
 * An in-memory [DeclaredMissingExperienceRepository] for the tests of the use cases.
 */
class DeclaredMissingExperienceRepositoryFake : DeclaredMissingExperienceRepository {
    private val kept = linkedMapOf<Pair<Uuid, String>, DeclaredMissingExperience>()

    override fun ofAccount(account: Uuid): List<DeclaredMissingExperience> =
        kept.values.filter { it.account == account }

    override fun add(declaration: DeclaredMissingExperience) {
        kept.putIfAbsent(declaration.account to declaration.topic, declaration)
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.account == account }
    }

    override fun toString(): String = "DeclaredMissingExperienceRepositoryFake(${kept.size})"
}
