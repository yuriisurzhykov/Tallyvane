package tallyvane.nextstep.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `nextstep.reminder_settings`: one row for each account that has saved its reminder settings.
 */
internal object NextStepReminderSettingsTable : Table("nextstep.reminder_settings") {
    val accountId = uuid("account_id")
    val frequency = text("frequency")
    val channel = text("channel")
    val zone = text("zone")
    val pausedUntil = timestamp("paused_until").nullable()

    override val primaryKey = PrimaryKey(accountId)
}
