package tallyvane.nextstep.application.model.naming

import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency

/**
 * The words a person sends for a frequency and a channel, and the choice each word means. A word nothing means is
 * null, so the use case can refuse it by name.
 */
public class NextStepReminderNames {
    /**
     * The frequency the word [key] means, or null for a word no frequency has.
     */
    public fun frequencyOf(key: String): NextStepReminderFrequency? = when (key) {
        "daily_at_nine" -> NextStepReminderFrequency.DailyAtNine
        "only_when_important" -> NextStepReminderFrequency.OnlyWhenImportant
        "paused_for_a_week" -> NextStepReminderFrequency.PausedForAWeek
        else -> null
    }

    /**
     * The channel the word [key] means, or null for a word no channel has.
     */
    public fun channelOf(key: String): NextStepReminderChannel? = when (key) {
        "telegram" -> NextStepReminderChannel.Telegram
        "in_app" -> NextStepReminderChannel.InApp
        else -> null
    }

    override fun toString(): String = "NextStepReminderNames"
}
