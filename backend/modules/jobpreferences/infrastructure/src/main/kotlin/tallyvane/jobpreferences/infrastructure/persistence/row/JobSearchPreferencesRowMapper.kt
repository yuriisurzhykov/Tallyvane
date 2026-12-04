package tallyvane.jobpreferences.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.datetime.CurrentTimestamp
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.jobpreferences.infrastructure.persistence.table.JobSearchPreferencesTable
import kotlin.uuid.Uuid

/**
 * Moves job preferences between the domain and a row of `jobpreferences.preferences`.
 *
 * A list is stored as its items joined by a line break, so a list is read back in its order. An item cannot hold a
 * line break in a row, so one that does gets a space in its place. One mapper takes one set of preferences: it is
 * made for a single write and gathers the set through [JobSearchPreferences.Record].
 */
internal class JobSearchPreferencesRowMapper : JobSearchPreferences.Record {
    private var ownerAccount: Uuid? = null
    private var salary: Long? = null
    private val regionItems = mutableListOf<String>()
    private val positionItems = mutableListOf<String>()

    /**
     * Writes [preferences] as the row of their account, replacing the row that account had and refreshing its time.
     */
    fun upsertFrom(preferences: JobSearchPreferences) {
        preferences.writeTo(this)
        val owner = checkNotNull(ownerAccount)
        val salaryCents = salary
        val regionsText = joined(regionItems)
        val positionsText = joined(positionItems)
        // The update clause repeats every column: a replaced row must take the new salary and lists as well.
        JobSearchPreferencesTable.upsert(
            onUpdate = {
                it[JobSearchPreferencesTable.salaryFromCents] = salaryCents
                it[JobSearchPreferencesTable.regions] = regionsText
                it[JobSearchPreferencesTable.positions] = positionsText
                it[JobSearchPreferencesTable.updatedAt] = CurrentTimestamp
            },
        ) {
            it[JobSearchPreferencesTable.accountId] = owner
            it[JobSearchPreferencesTable.salaryFromCents] = salaryCents
            it[JobSearchPreferencesTable.regions] = regionsText
            it[JobSearchPreferencesTable.positions] = positionsText
        }
    }

    /**
     * The preferences a row holds.
     */
    fun restore(row: ResultRow): JobSearchPreferences = JobSearchPreferences.restore(
        row[JobSearchPreferencesTable.accountId],
        row[JobSearchPreferencesTable.salaryFromCents],
        JobSearchPreferenceLists(
            regions = split(row[JobSearchPreferencesTable.regions]),
            positions = split(row[JobSearchPreferencesTable.positions]),
        ),
    )

    override fun preferences(account: Uuid, salaryFromCents: Long?) {
        ownerAccount = account
        salary = salaryFromCents
    }

    override fun region(name: String) {
        regionItems += name
    }

    override fun position(name: String) {
        positionItems += name
    }

    private fun joined(items: List<String>): String = items.joinToString(SEPARATOR) { it.replace(LINE_BREAK, " ") }

    private fun split(text: String): List<String> = if (text.isEmpty()) emptyList() else text.split(SEPARATOR)

    override fun toString(): String = "JobSearchPreferencesRowMapper"

    private companion object {
        const val SEPARATOR = "\n"

        val LINE_BREAK = Regex("\r\n|\r|\n")
    }
}
