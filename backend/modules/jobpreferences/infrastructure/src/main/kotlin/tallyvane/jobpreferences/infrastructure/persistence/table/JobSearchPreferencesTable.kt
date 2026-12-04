package tallyvane.jobpreferences.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `jobpreferences.preferences`: the job preferences of each account, one row for an account that saved any.
 */
internal object JobSearchPreferencesTable : Table("jobpreferences.preferences") {
    val accountId = uuid("account_id")
    val salaryFromCents = long("salary_from_cents").nullable()
    val regions = text("regions")
    val positions = text("positions")
    val updatedAt = timestamp("updated_at")

    override val primaryKey = PrimaryKey(accountId)
}
