package tallyvane.nextstep.application.model.reminder

import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One reminder as the sender receives it: whom it is for, what it is about, where it goes, and the facts its text
 * names. The sentence itself is written by the channel, so this carries facts and never sentences.
 */
@Suppress("LongParameterList") // A reminder is these facts; each one is named where it is given.
public class NextStepReminderView(
    public val account: Uuid,
    public val kind: NextStepReminderKind,
    public val channel: NextStepReminderChannel,
    public val company: String?,
    public val interviewAt: Instant?,
    public val zone: ZoneId,
    public val questionCount: Int?,
) {
    override fun equals(other: Any?): Boolean = other is NextStepReminderView &&
        other.account == account &&
        other.kind == kind &&
        other.channel == channel &&
        other.company == company &&
        other.interviewAt == interviewAt &&
        other.zone == zone &&
        other.questionCount == questionCount

    override fun hashCode(): Int = listOf(account, kind, channel, company, interviewAt, zone, questionCount).hashCode()

    override fun toString(): String = "NextStepReminderView(account=$account, kind=$kind, channel=$channel)"
}
