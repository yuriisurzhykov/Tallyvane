package tallyvane.nextstep.application.port.storage

import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import java.time.LocalDate
import kotlin.uuid.Uuid

/**
 * Which reminders went out, counted per account, per day and per kind. An interview reminder and a question reminder
 * of the same day are two records, so one never stops the other.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own.
 */
public interface SentNextStepReminderRepository {
    /**
     * The latest day on which a reminder of [kind] was sent to [account], or null when none was.
     */
    public fun lastSentOn(account: Uuid, kind: NextStepReminderKind): LocalDate?

    /**
     * Records that a reminder of [kind] goes to [account] on [day]. Returns true when this call recorded it, and false
     * when a reminder of that kind already holds that day.
     */
    public fun claim(account: Uuid, kind: NextStepReminderKind, day: LocalDate): Boolean

    /**
     * Forgets the records of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
