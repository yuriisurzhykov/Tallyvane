package tallyvane.nextstep.infrastructure.persistence.row

import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency
import tallyvane.nextstep.domain.reminder.NextStepReminderKind

/**
 * The words the database keeps for the reminder frequency, channel and kind, and the frequency and channel each stored
 * word means. The words are the ones the application layer already uses for the frequency and the channel.
 */
internal class NextStepReminderStoredWords {
    /**
     * The word kept for [frequency]. A pause is never kept as a frequency, so asking for one is a programming error.
     */
    fun frequencyWord(frequency: NextStepReminderFrequency): String = when (frequency) {
        NextStepReminderFrequency.DailyAtNine -> "daily_at_nine"
        NextStepReminderFrequency.OnlyWhenImportant -> "only_when_important"
        NextStepReminderFrequency.PausedForAWeek -> error("A pause is kept in paused_until, not as a frequency")
    }

    /**
     * The frequency a stored [word] means. A word no frequency has is a stored value the domain cannot read.
     */
    fun frequencyOf(word: String): NextStepReminderFrequency = when (word) {
        "daily_at_nine" -> NextStepReminderFrequency.DailyAtNine
        "only_when_important" -> NextStepReminderFrequency.OnlyWhenImportant
        else -> error("A stored reminder frequency is not one the domain knows")
    }

    /**
     * The word kept for [channel].
     */
    fun channelWord(channel: NextStepReminderChannel): String = when (channel) {
        NextStepReminderChannel.Telegram -> "telegram"
        NextStepReminderChannel.InApp -> "in_app"
    }

    /**
     * The channel a stored [word] means. A word no channel has is a stored value the domain cannot read.
     */
    fun channelOf(word: String): NextStepReminderChannel = when (word) {
        "telegram" -> NextStepReminderChannel.Telegram
        "in_app" -> NextStepReminderChannel.InApp
        else -> error("A stored reminder channel is not one the domain knows")
    }

    /**
     * The word kept for [kind] of reminder, so an interview and a question are counted apart.
     */
    fun kindWord(kind: NextStepReminderKind): String = when (kind) {
        NextStepReminderKind.Interview -> "interview"
        NextStepReminderKind.Question -> "question"
    }

    override fun toString(): String = "NextStepReminderStoredWords"
}
