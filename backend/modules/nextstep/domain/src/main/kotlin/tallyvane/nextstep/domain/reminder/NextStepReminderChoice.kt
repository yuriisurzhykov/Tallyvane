package tallyvane.nextstep.domain.reminder

import java.time.ZoneId

/**
 * One choice a person makes on the reminder settings screen: how often, where, and in which time zone they live.
 */
public class NextStepReminderChoice(
    public val frequency: NextStepReminderFrequency,
    public val channel: NextStepReminderChannel,
    public val zone: ZoneId,
) {
    override fun equals(other: Any?): Boolean = other is NextStepReminderChoice &&
        other.frequency == frequency &&
        other.channel == channel &&
        other.zone == zone

    override fun hashCode(): Int = listOf(frequency, channel, zone).hashCode()

    override fun toString(): String = "NextStepReminderChoice($frequency, $channel)"
}
