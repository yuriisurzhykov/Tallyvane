package tallyvane.experience.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `experience.workplaces`: the places people worked at; a part nobody said is null.
 */
internal object WorkplaceTable : Table("experience.workplaces") {
    val id = uuid("id")
    val accountId = uuid("account_id")
    val company = text("company").nullable()
    val position = text("position").nullable()
    val startedMonth = text("started_month").nullable()
    val endedMonth = text("ended_month").nullable()

    override val primaryKey = PrimaryKey(id)
}
