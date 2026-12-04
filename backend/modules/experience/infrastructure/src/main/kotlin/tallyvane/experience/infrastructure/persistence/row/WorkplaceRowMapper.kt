package tallyvane.experience.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.experience.domain.workplace.WorkMonthText
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import tallyvane.experience.infrastructure.persistence.table.WorkplaceTable
import kotlin.uuid.Uuid

/**
 * Moves a workplace between the domain and a row of `experience.workplaces`. A month is kept as `YYYY-MM`, and a bare
 * year as `YYYY`.
 */
internal class WorkplaceRowMapper : Workplace.Record {
    private val months = WorkMonthText()

    /**
     * Writes [workplace] as the row of its id, replacing what that row held.
     */
    fun upsertFrom(workplace: Workplace) {
        workplace.writeTo(this)
    }

    /**
     * The workplace a row holds.
     */
    fun restore(row: ResultRow): Workplace = Workplace.restore(
        row[WorkplaceTable.id],
        row[WorkplaceTable.accountId],
        row[WorkplaceTable.company],
        row[WorkplaceTable.position],
        WorkPeriod(
            months.read(row[WorkplaceTable.startedMonth]),
            months.read(row[WorkplaceTable.endedMonth]),
        ),
    )

    override fun workplace(id: Uuid, account: Uuid, company: String?, position: String?, period: WorkPeriod) {
        val started = period.startedMonth?.let(months::write)
        val ended = period.endedMonth?.let(months::write)
        // The update clause repeats every column that can change: a replaced row must take the new values.
        WorkplaceTable.upsert(
            onUpdate = {
                it[WorkplaceTable.company] = company
                it[WorkplaceTable.position] = position
                it[WorkplaceTable.startedMonth] = started
                it[WorkplaceTable.endedMonth] = ended
            },
        ) {
            it[WorkplaceTable.id] = id
            it[WorkplaceTable.accountId] = account
            it[WorkplaceTable.company] = company
            it[WorkplaceTable.position] = position
            it[WorkplaceTable.startedMonth] = started
            it[WorkplaceTable.endedMonth] = ended
        }
    }

    override fun toString(): String = "WorkplaceRowMapper"
}
