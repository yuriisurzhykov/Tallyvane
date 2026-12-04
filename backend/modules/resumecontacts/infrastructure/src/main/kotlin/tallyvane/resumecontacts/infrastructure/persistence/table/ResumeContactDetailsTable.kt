package tallyvane.resumecontacts.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `resumecontacts.details`: the contact details of each account, one row for an account that saved any.
 */
internal object ResumeContactDetailsTable : Table("resumecontacts.details") {
    val accountId = uuid("account_id")
    val name = text("name").nullable()
    val email = text("email").nullable()
    val phone = text("phone").nullable()
    val city = text("city").nullable()
    val address = text("address").nullable()
    val github = text("github").nullable()
    val linkedin = text("linkedin").nullable()
    val updatedAt = timestamp("updated_at")

    override val primaryKey = PrimaryKey(accountId)
}
