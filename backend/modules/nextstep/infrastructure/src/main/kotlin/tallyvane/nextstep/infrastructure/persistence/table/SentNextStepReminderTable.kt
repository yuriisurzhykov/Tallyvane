package tallyvane.nextstep.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `nextstep.sent_reminders`: one row for each day on which a reminder of one kind went out to an account.
 */
internal object SentNextStepReminderTable : Table("nextstep.sent_reminders") {
    val accountId = uuid("account_id")
    val kind = text("kind")
    val day = text("day")

    override val primaryKey = PrimaryKey(accountId, kind, day)
}
