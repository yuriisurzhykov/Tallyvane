package tallyvane.nextstep.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.nextstep.infrastructure.persistence.table.NextStepReminderSettingsTable
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves the reminder settings of one account between the domain and its row in `nextstep.reminder_settings`.
 *
 * One mapper takes one account: [write] gathers the settings through [NextStepReminderSettings.Record], and [restore]
 * rebuilds them from the row. A stored word the domain does not know fails with a fixed message that names no content.
 */
internal class NextStepReminderSettingsRowMapper : NextStepReminderSettings.Record {
    private val words = NextStepReminderStoredWords()
    private var kept: KeptSettings? = null

    /**
     * Keeps [settings]: its row is inserted, or replaces the row of the same account.
     */
    fun write(settings: NextStepReminderSettings) {
        kept = null
        settings.writeTo(this)
        val fields = checkNotNull(kept) { "Settings always tell their own row" }
        NextStepReminderSettingsTable.upsert(
            onUpdate = {
                it[NextStepReminderSettingsTable.frequency] = words.frequencyWord(fields.choice.frequency)
                it[NextStepReminderSettingsTable.channel] = words.channelWord(fields.choice.channel)
                it[NextStepReminderSettingsTable.zone] = fields.choice.zone.id
                it[NextStepReminderSettingsTable.pausedUntil] = fields.pausedUntil
            },
        ) {
            it[NextStepReminderSettingsTable.accountId] = fields.account
            it[NextStepReminderSettingsTable.frequency] = words.frequencyWord(fields.choice.frequency)
            it[NextStepReminderSettingsTable.channel] = words.channelWord(fields.choice.channel)
            it[NextStepReminderSettingsTable.zone] = fields.choice.zone.id
            it[NextStepReminderSettingsTable.pausedUntil] = fields.pausedUntil
        }
    }

    /**
     * The settings held by [row].
     */
    fun restore(row: ResultRow): NextStepReminderSettings {
        val choice = NextStepReminderChoice(
            words.frequencyOf(row[NextStepReminderSettingsTable.frequency]),
            words.channelOf(row[NextStepReminderSettingsTable.channel]),
            ZoneId.of(row[NextStepReminderSettingsTable.zone]),
        )
        return NextStepReminderSettings.restore(
            row[NextStepReminderSettingsTable.accountId],
            choice,
            row[NextStepReminderSettingsTable.pausedUntil],
        )
    }

    override fun reminder(account: Uuid, choice: NextStepReminderChoice, pausedUntil: Instant?) {
        kept = KeptSettings(account, choice, pausedUntil)
    }

    override fun toString(): String = "NextStepReminderSettingsRowMapper"

    /**
     * The fields of the settings being written, as [NextStepReminderSettings.Record.reminder] gave them.
     */
    private class KeptSettings(val account: Uuid, val choice: NextStepReminderChoice, val pausedUntil: Instant?)
}
