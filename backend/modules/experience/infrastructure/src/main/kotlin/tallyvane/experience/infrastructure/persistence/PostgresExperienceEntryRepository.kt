package tallyvane.experience.infrastructure.persistence

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.infrastructure.persistence.row.ExperienceEntryRowMapper
import tallyvane.experience.infrastructure.persistence.table.ExperienceEntryTable
import kotlin.uuid.Uuid

/**
 * [ExperienceEntryRepository] over the `experience` schema, inside the caller's transaction.
 */
internal class PostgresExperienceEntryRepository : ExperienceEntryRepository {
    override fun save(entry: ExperienceEntry) {
        ExperienceEntryRowMapper().insertFrom(entry)
    }

    override fun find(id: Uuid): ExperienceEntry? = ExperienceEntryTable.selectAll()
        .where { ExperienceEntryTable.id eq id }
        .singleOrNull()
        ?.let { ExperienceEntryRowMapper().restore(it) }

    override fun findAll(ids: List<Uuid>): List<ExperienceEntry> = ExperienceEntryTable.selectAll()
        .where { ExperienceEntryTable.id inList ids }
        .map { ExperienceEntryRowMapper().restore(it) }

    override fun ofAccount(account: Uuid): List<ExperienceEntry> = ExperienceEntryTable.selectAll()
        .where { ExperienceEntryTable.accountId eq account }
        .map { ExperienceEntryRowMapper().restore(it) }

    override fun eraseOf(account: Uuid) {
        ExperienceEntryTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresExperienceEntryRepository(schema=experience)"
}
