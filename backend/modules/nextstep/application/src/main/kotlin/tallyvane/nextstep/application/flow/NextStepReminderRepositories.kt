package tallyvane.nextstep.application.flow

import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepository

/**
 * The two stores a reminder pass reads and writes: the saved reminder settings and the record of reminders already
 * sent. Grouped so a use case takes one collaborator for both.
 */
public class NextStepReminderRepositories(
    public val settings: NextStepReminderSettingsRepository,
    public val sent: SentNextStepReminderRepository,
) {
    override fun toString(): String = "NextStepReminderRepositories"
}
