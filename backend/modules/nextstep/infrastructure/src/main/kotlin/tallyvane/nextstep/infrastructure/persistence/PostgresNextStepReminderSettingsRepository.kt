package tallyvane.nextstep.infrastructure.persistence

import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.nextstep.infrastructure.persistence.row.NextStepReminderSettingsRowMapper
import tallyvane.nextstep.infrastructure.persistence.table.NextStepReminderSettingsTable
import kotlin.uuid.Uuid

/**
 * [NextStepReminderSettingsRepository] over the `nextstep` schema, inside the caller's transaction.
 *
 * Every read and every erase names the account, so the settings of another account are never reached by it. A page
 * is read in the order of the account id, so a cursor of the last account returned gives the next page.
 */
internal class PostgresNextStepReminderSettingsRepository : NextStepReminderSettingsRepository {
    override fun find(account: Uuid): NextStepReminderSettings? = NextStepReminderSettingsTable.selectAll()
        .where { NextStepReminderSettingsTable.accountId eq account }
        .singleOrNull()
        ?.let { NextStepReminderSettingsRowMapper().restore(it) }

    override fun save(settings: NextStepReminderSettings) {
        NextStepReminderSettingsRowMapper().write(settings)
    }

    override fun page(after: Uuid?, limit: Int): List<NextStepReminderSettings> = NextStepReminderSettingsTable
        .selectAll()
        .where { if (after == null) Op.TRUE else NextStepReminderSettingsTable.accountId greater after }
        .orderBy(NextStepReminderSettingsTable.accountId, SortOrder.ASC)
        .limit(limit)
        .map { NextStepReminderSettingsRowMapper().restore(it) }

    override fun eraseOf(account: Uuid) {
        NextStepReminderSettingsTable.deleteWhere { accountId eq account }
    }

    override fun toString(): String = "PostgresNextStepReminderSettingsRepository(schema=nextstep)"
}
