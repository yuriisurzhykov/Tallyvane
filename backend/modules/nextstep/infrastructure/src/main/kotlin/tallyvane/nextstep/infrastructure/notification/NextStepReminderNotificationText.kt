package tallyvane.nextstep.infrastructure.notification

import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/**
 * The short English sentence a next-step reminder is sent as. An interview sentence names the time in the person's zone
 * and the company when the reminder carries them; a question sentence says how many questions wait.
 */
internal class NextStepReminderNotificationText {
    /**
     * The sentence for [reminder].
     */
    fun of(reminder: NextStepReminderView): String = when (reminder.kind) {
        NextStepReminderKind.Interview -> interviewSentence(reminder)
        NextStepReminderKind.Question -> questionSentence(reminder.questionCount)
    }

    private fun interviewSentence(reminder: NextStepReminderView): String {
        val time = reminder.interviewAt?.let { " at ${clockOf(it, reminder.zone)}" }.orEmpty()
        val company = reminder.company?.let { " with $it" }.orEmpty()
        return "You have an interview today$time$company."
    }

    private fun questionSentence(count: Int?): String = when (count) {
        null -> "You have open vacancy questions to answer."
        1 -> "You have 1 open vacancy question to answer."
        else -> "You have $count open vacancy questions to answer."
    }

    private fun clockOf(at: Instant, zone: ZoneId): String = at.toJavaInstant().atZone(zone).toLocalTime().format(CLOCK)

    override fun toString(): String = "NextStepReminderNotificationText"

    private companion object {
        val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    }
}
