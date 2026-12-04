package tallyvane.experience.infrastructure.persistence

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.experience.infrastructure.persistence.row.DeclaredMissingExperienceRowMapper
import tallyvane.experience.infrastructure.persistence.table.DeclaredMissingExperienceTable
import kotlin.uuid.Uuid

/**
 * [DeclaredMissingExperienceRepository] over the `experience` schema, inside the caller's transaction.
 */
internal class PostgresDeclaredMissingExperienceRepository : DeclaredMissingExperienceRepository {
    override fun ofAccount(account: Uuid): List<DeclaredMissingExperience> = DeclaredMissingExperienceTable.selectAll()
        .where { DeclaredMissingExperienceTable.accountId eq account }
        .map { DeclaredMissingExperienceRowMapper().restore(it) }

    override fun add(declaration: DeclaredMissingExperience) {
        DeclaredMissingExperienceRowMapper().insertUnlessDeclared(declaration)
    }

    override fun eraseOf(account: Uuid) {
        DeclaredMissingExperienceTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresDeclaredMissingExperienceRepository(schema=experience)"
}
