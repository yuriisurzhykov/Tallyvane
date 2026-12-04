package tallyvane.nextstep.infrastructure.factory

import tallyvane.nextstep.application.port.notification.NextStepReminderSender
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepository
import tallyvane.nextstep.infrastructure.notification.NotificationNextStepReminderSender
import tallyvane.nextstep.infrastructure.persistence.PostgresNextStepReminderSettingsRepository
import tallyvane.nextstep.infrastructure.persistence.PostgresSentNextStepReminderRepository
import tallyvane.platform.notification.NotificationSender

/**
 * Hands out the adapters of `nextstep` as the ports its application layer speaks to.
 */
public class NextStepInfrastructureFactory {
    /**
     * Where the reminder settings of each account are kept.
     */
    public fun settings(): NextStepReminderSettingsRepository = PostgresNextStepReminderSettingsRepository()

    /**
     * Where the reminders already sent to each account are recorded.
     */
    public fun sentReminders(): SentNextStepReminderRepository = PostgresSentNextStepReminderRepository()

    /**
     * Hands reminders to [notifications], the platform's sender that the composition root chose.
     */
    public fun reminderSender(notifications: NotificationSender): NextStepReminderSender =
        NotificationNextStepReminderSender(notifications)

    override fun toString(): String = "NextStepInfrastructureFactory(schema=nextstep)"
}
