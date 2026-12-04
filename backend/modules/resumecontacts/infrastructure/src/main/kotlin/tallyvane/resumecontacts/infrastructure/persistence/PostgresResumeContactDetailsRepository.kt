package tallyvane.resumecontacts.infrastructure.persistence

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.infrastructure.persistence.row.ResumeContactDetailsRowMapper
import tallyvane.resumecontacts.infrastructure.persistence.table.ResumeContactDetailsTable
import kotlin.uuid.Uuid

/**
 * [ResumeContactDetailsRepository] over the `resumecontacts` schema, inside the caller's transaction.
 */
internal class PostgresResumeContactDetailsRepository : ResumeContactDetailsRepository {
    override fun find(account: Uuid): ResumeContactDetails? = ResumeContactDetailsTable.selectAll()
        .where { ResumeContactDetailsTable.accountId eq account }
        .singleOrNull()
        ?.let { ResumeContactDetailsRowMapper().restore(it) }

    override fun save(details: ResumeContactDetails) {
        ResumeContactDetailsRowMapper().upsertFrom(details)
    }

    override fun eraseOf(account: Uuid) {
        ResumeContactDetailsTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresResumeContactDetailsRepository(schema=resumecontacts)"
}
