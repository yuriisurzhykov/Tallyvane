package tallyvane.nextstep.domain.reminder

import java.time.LocalDate
import kotlin.time.Instant

/**
 * The moment a reminder is judged at, and the day in the person's zone on which the last reminder of the SAME kind as
 * the step being judged was sent, if any. Reminders of the other kind do not count, so a question reminder sent today
 * does not stop an interview reminder. The caller takes that day for the kind given by
 * [NextStepReminderDuePolicy.kindOf].
 */
public class ReminderMoment(public val now: Instant, public val lastSentOnOfSameKind: LocalDate?) {
    override fun equals(other: Any?): Boolean = other is ReminderMoment &&
        other.now == now &&
        other.lastSentOnOfSameKind == lastSentOnOfSameKind

    override fun hashCode(): Int = listOf(now, lastSentOnOfSameKind).hashCode()

    override fun toString(): String = "ReminderMoment($now)"
}
