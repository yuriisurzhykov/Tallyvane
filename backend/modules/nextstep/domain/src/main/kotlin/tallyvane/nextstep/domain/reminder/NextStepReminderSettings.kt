package tallyvane.nextstep.domain.reminder

import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A person's reminder settings: how often and where the next step is sent, the zone their days are counted in, and
 * until when a pause lasts. The stored frequency is never [NextStepReminderFrequency.PausedForAWeek]: a pause lives in
 * [pausedUntil], so the frequency from before the pause comes back by itself when the pause ends.
 */
public class NextStepReminderSettings private constructor(
    private val account: Uuid,
    private val frequency: NextStepReminderFrequency,
    private val channel: NextStepReminderChannel,
    private val zone: ZoneId,
    private val pausedUntil: Instant?,
) {
    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Whether a pause is still running at [moment].
     */
    public fun isPausedAt(moment: Instant): Boolean = pausedUntil != null && moment < pausedUntil

    /**
     * The settings after the person picks [choice] at [now]. Pausing keeps the frequency and lasts a week from [now],
     * unless a pause is still running, which it does not extend. Any other frequency ends a pause.
     */
    public fun changed(choice: NextStepReminderChoice, now: Instant): NextStepReminderSettings {
        val pausing = choice.frequency == NextStepReminderFrequency.PausedForAWeek
        val kept = if (pausing) frequency else choice.frequency
        val until = when {
            !pausing -> null
            isPausedAt(now) -> pausedUntil
            else -> now + PAUSE_LENGTH
        }
        return NextStepReminderSettings(account, kept, choice.channel, choice.zone, until)
    }

    /**
     * Hands the stored state to [record].
     */
    public fun writeTo(record: Record) {
        record.reminder(account, NextStepReminderChoice(frequency, channel, zone), pausedUntil)
    }

    override fun equals(other: Any?): Boolean = other is NextStepReminderSettings &&
        other.account == account &&
        other.frequency == frequency &&
        other.channel == channel &&
        other.zone == zone &&
        other.pausedUntil == pausedUntil

    override fun hashCode(): Int = listOf(account, frequency, channel, zone, pausedUntil).hashCode()

    override fun toString(): String = "NextStepReminderSettings($account)"

    /**
     * Receives the stored state of the settings, so a repository or a policy can read it without the aggregate giving
     * out any other view of itself.
     */
    public interface Record {
        public fun reminder(account: Uuid, choice: NextStepReminderChoice, pausedUntil: Instant?)
    }

    public companion object {
        private val PAUSE_LENGTH: Duration = 7.days

        /**
         * The settings a person has before they change anything: only for important steps, in the app, in UTC,
         * not paused.
         */
        public fun initial(account: Uuid): NextStepReminderSettings = NextStepReminderSettings(
            account,
            NextStepReminderFrequency.OnlyWhenImportant,
            NextStepReminderChannel.InApp,
            ZoneOffset.UTC,
            null,
        )

        /**
         * The settings as they were stored. The frequency of a stored choice is never a pause, because a pause is kept
         * in [pausedUntil] instead.
         */
        public fun restore(
            account: Uuid,
            choice: NextStepReminderChoice,
            pausedUntil: Instant?,
        ): NextStepReminderSettings {
            require(choice.frequency != NextStepReminderFrequency.PausedForAWeek) {
                "A stored frequency cannot be a pause; the pause is kept in pausedUntil."
            }
            return NextStepReminderSettings(account, choice.frequency, choice.channel, choice.zone, pausedUntil)
        }
    }
}
