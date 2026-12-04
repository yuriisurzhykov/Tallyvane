package tallyvane.nextstep.application.port.storage

import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import kotlin.uuid.Uuid

/**
 * Where the reminder settings of each account are kept. An account has a row only once it has saved its settings; until
 * then it has none, and the settings it is shown are the initial ones.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own.
 */
public interface NextStepReminderSettingsRepository {
    /**
     * The settings of [account], or null when it has never saved them.
     */
    public fun find(account: Uuid): NextStepReminderSettings?

    /**
     * Keeps [settings] in place of the ones of the same account.
     */
    public fun save(settings: NextStepReminderSettings)

    /**
     * Up to [limit] settings in the order of their account id, starting after the account [after], or from the first
     * one when [after] is null.
     */
    public fun page(after: Uuid?, limit: Int): List<NextStepReminderSettings>

    /**
     * Forgets the settings of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
