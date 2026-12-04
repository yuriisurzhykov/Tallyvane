package tallyvane.vacancies.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `vacancies.vacancies`: one row for each vacancy a person saved, unique per account and text fingerprint.
 */
internal object VacancyTable : Table("vacancies.vacancies") {
    val id = uuid("id")
    val accountId = uuid("account_id")
    val text = text("text")
    val link = text("link").nullable()
    val company = text("company").nullable()
    val position = text("position").nullable()
    val fingerprint = text("fingerprint")
    val addedAt = timestamp("added_at")

    override val primaryKey = PrimaryKey(id)
}
