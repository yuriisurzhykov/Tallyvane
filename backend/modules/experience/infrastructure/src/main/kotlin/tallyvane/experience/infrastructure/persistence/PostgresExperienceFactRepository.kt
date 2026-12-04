package tallyvane.experience.infrastructure.persistence

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.plus
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.infrastructure.persistence.row.ExperienceFactRowMapper
import tallyvane.experience.infrastructure.persistence.table.ExperienceFactQuoteTable
import tallyvane.experience.infrastructure.persistence.table.ExperienceFactTable
import tallyvane.experience.infrastructure.persistence.table.ExperienceRevisionTable
import kotlin.uuid.Uuid

/**
 * [ExperienceFactRepository] over the `experience` schema, inside the caller's transaction.
 */
internal class PostgresExperienceFactRepository : ExperienceFactRepository {
    override fun liveOfAccount(account: Uuid): List<ExperienceFact> = restored(
        ExperienceFactTable.selectAll()
            .where { (ExperienceFactTable.accountId eq account) and ExperienceFactTable.replacedBy.isNull() }
            .toList(),
    )

    override fun find(id: Uuid): ExperienceFact? =
        restored(ExperienceFactTable.selectAll().where { ExperienceFactTable.id eq id }.toList()).singleOrNull()

    override fun save(facts: List<ExperienceFact>) {
        facts.forEach { ExperienceFactRowMapper().upsertFrom(it) }
    }

    override fun revisionOf(account: Uuid): Long = ExperienceRevisionTable.selectAll()
        .where { ExperienceRevisionTable.accountId eq account }
        .singleOrNull()
        ?.get(ExperienceRevisionTable.revision)
        ?: 0L

    // One statement raises the number, so two writers cannot both read the same revision and write it back.
    override fun advanceRevision(account: Uuid): Long {
        ExperienceRevisionTable.upsert(
            onUpdate = { it[ExperienceRevisionTable.revision] = ExperienceRevisionTable.revision + 1L },
        ) {
            it[ExperienceRevisionTable.accountId] = account
            it[ExperienceRevisionTable.revision] = 1L
        }
        return revisionOf(account)
    }

    override fun eraseOf(account: Uuid) {
        // The quotes go with their facts: the foreign key cascades.
        ExperienceFactTable.deleteWhere { accountId eq account }
        ExperienceRevisionTable.deleteWhere { accountId eq account }
    }

    private fun restored(rows: List<ResultRow>): List<ExperienceFact> {
        val ids = rows.map { it[ExperienceFactTable.id] }
        val quotes = ExperienceFactQuoteTable.selectAll()
            .where { ExperienceFactQuoteTable.factId inList ids }
            .orderBy(ExperienceFactQuoteTable.ordinal)
            .groupBy { it[ExperienceFactQuoteTable.factId] }
        return rows.map { ExperienceFactRowMapper().restore(it, quotes[it[ExperienceFactTable.id]].orEmpty()) }
    }

    override fun toString(): String = "PostgresExperienceFactRepository(schema=experience)"
}
