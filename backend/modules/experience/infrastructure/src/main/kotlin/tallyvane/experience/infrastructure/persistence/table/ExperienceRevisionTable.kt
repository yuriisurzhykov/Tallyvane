package tallyvane.experience.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `experience.revisions`: the revision of each account's experience, one row once it has changed.
 */
internal object ExperienceRevisionTable : Table("experience.revisions") {
    val accountId = uuid("account_id")
    val revision = long("revision")

    override val primaryKey = PrimaryKey(accountId)
}
