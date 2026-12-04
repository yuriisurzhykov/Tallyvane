package tallyvane.resumecontacts.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.datetime.CurrentTimestamp
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import tallyvane.resumecontacts.infrastructure.persistence.table.ResumeContactDetailsTable
import kotlin.uuid.Uuid

/**
 * Moves contact details between the domain and a row of `resumecontacts.details`.
 *
 * One mapper takes one set of details: it is made for a single write and gathers the set through
 * [ResumeContactDetails.Record].
 */
internal class ResumeContactDetailsRowMapper : ResumeContactDetails.Record {
    private var ownerAccount: Uuid? = null
    private var kept: ResumeContactFields? = null

    /**
     * Writes [details] as the row of their account, replacing the row that account had and refreshing its time.
     */
    fun upsertFrom(details: ResumeContactDetails) {
        details.writeTo(this)
        val owner = checkNotNull(ownerAccount)
        val fields = checkNotNull(kept)
        // The update clause repeats every column: a replaced row must take the new values as well.
        ResumeContactDetailsTable.upsert(
            onUpdate = {
                it[ResumeContactDetailsTable.name] = fields.name
                it[ResumeContactDetailsTable.email] = fields.email
                it[ResumeContactDetailsTable.phone] = fields.phone
                it[ResumeContactDetailsTable.city] = fields.city
                it[ResumeContactDetailsTable.address] = fields.address
                it[ResumeContactDetailsTable.github] = fields.github
                it[ResumeContactDetailsTable.linkedin] = fields.linkedin
                it[ResumeContactDetailsTable.updatedAt] = CurrentTimestamp
            },
        ) {
            it[ResumeContactDetailsTable.accountId] = owner
            it[ResumeContactDetailsTable.name] = fields.name
            it[ResumeContactDetailsTable.email] = fields.email
            it[ResumeContactDetailsTable.phone] = fields.phone
            it[ResumeContactDetailsTable.city] = fields.city
            it[ResumeContactDetailsTable.address] = fields.address
            it[ResumeContactDetailsTable.github] = fields.github
            it[ResumeContactDetailsTable.linkedin] = fields.linkedin
        }
    }

    /**
     * The contact details a row holds.
     */
    fun restore(row: ResultRow): ResumeContactDetails = ResumeContactDetails.restore(
        row[ResumeContactDetailsTable.accountId],
        ResumeContactFields(
            name = row[ResumeContactDetailsTable.name],
            email = row[ResumeContactDetailsTable.email],
            phone = row[ResumeContactDetailsTable.phone],
            city = row[ResumeContactDetailsTable.city],
            address = row[ResumeContactDetailsTable.address],
            github = row[ResumeContactDetailsTable.github],
            linkedin = row[ResumeContactDetailsTable.linkedin],
        ),
    )

    override fun details(account: Uuid, fields: ResumeContactFields) {
        ownerAccount = account
        kept = fields
    }

    override fun toString(): String = "ResumeContactDetailsRowMapper"
}
