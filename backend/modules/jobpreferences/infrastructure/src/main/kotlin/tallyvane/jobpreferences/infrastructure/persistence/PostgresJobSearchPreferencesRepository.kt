package tallyvane.jobpreferences.infrastructure.persistence

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.jobpreferences.infrastructure.persistence.row.JobSearchPreferencesRowMapper
import tallyvane.jobpreferences.infrastructure.persistence.table.JobSearchPreferencesTable
import kotlin.uuid.Uuid

/**
 * [JobSearchPreferencesRepository] over the `jobpreferences` schema, inside the caller's transaction.
 */
internal class PostgresJobSearchPreferencesRepository : JobSearchPreferencesRepository {
    override fun find(account: Uuid): JobSearchPreferences? = JobSearchPreferencesTable.selectAll()
        .where { JobSearchPreferencesTable.accountId eq account }
        .singleOrNull()
        ?.let { JobSearchPreferencesRowMapper().restore(it) }

    override fun save(preferences: JobSearchPreferences) {
        JobSearchPreferencesRowMapper().upsertFrom(preferences)
    }

    override fun eraseOf(account: Uuid) {
        JobSearchPreferencesTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresJobSearchPreferencesRepository(schema=jobpreferences)"
}
