package tallyvane.experience.infrastructure.persistence

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.domain.workplace.Workplace
import tallyvane.experience.infrastructure.persistence.row.WorkplaceRowMapper
import tallyvane.experience.infrastructure.persistence.table.WorkplaceTable
import kotlin.uuid.Uuid

/**
 * [WorkplaceRepository] over the `experience` schema, inside the caller's transaction.
 */
internal class PostgresWorkplaceRepository : WorkplaceRepository {
    override fun ofAccount(account: Uuid): List<Workplace> = WorkplaceTable.selectAll()
        .where { WorkplaceTable.accountId eq account }
        .map { WorkplaceRowMapper().restore(it) }

    override fun find(id: Uuid): Workplace? = WorkplaceTable.selectAll()
        .where { WorkplaceTable.id eq id }
        .singleOrNull()
        ?.let { WorkplaceRowMapper().restore(it) }

    override fun save(workplace: Workplace) {
        WorkplaceRowMapper().upsertFrom(workplace)
    }

    override fun eraseOf(account: Uuid) {
        WorkplaceTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresWorkplaceRepository(schema=experience)"
}
