package tallyvane.nextstep.domain.reminder

import tallyvane.nextstep.domain.step.HomeScreenNextStep
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.uuid.Uuid

/**
 * Decides whether a step is due as a reminder now. A reminder of one kind goes out at most once a day in the person's
 * zone, never during a pause, and only for a step the person's frequency asks for. Questions are sent from nine in the
 * morning in their zone. An interview is sent from nine as well, or earlier when it starts before nine, and never once
 * it has started.
 */
public class NextStepReminderDuePolicy {
    private val firstSendTime: LocalTime = LocalTime.of(9, 0)

    /**
     * The kind of reminder [step] is sent as, or null when [step] is never sent as a reminder.
     */
    public fun kindOf(step: HomeScreenNextStep): NextStepReminderKind? = when (step) {
        is HomeScreenNextStep.FirstVisit, is HomeScreenNextStep.NothingUrgent -> null
        is HomeScreenNextStep.InterviewToday -> NextStepReminderKind.Interview
        is HomeScreenNextStep.OpenVacancyQuestions -> NextStepReminderKind.Question
    }

    /**
     * Whether [step] is due for [settings] at [moment]. The `lastSentOnOfSameKind` of [moment] must be the day of the
     * last reminder of [kindOf] the step, never of another kind.
     */
    public fun isDue(settings: NextStepReminderSettings, step: HomeScreenNextStep, moment: ReminderMoment): Boolean {
        val reading = readingOf(settings)
        val sentToday = moment.lastSentOnOfSameKind == dayOf(moment.now, reading.choice.zone)
        val paused = reading.pausedUntil != null && moment.now < reading.pausedUntil
        return !sentToday && !paused && stepDue(reading, step, moment.now)
    }

    private fun stepDue(reading: ScheduleReading, step: HomeScreenNextStep, now: Instant): Boolean = when (step) {
        is HomeScreenNextStep.FirstVisit, is HomeScreenNextStep.NothingUrgent -> false
        is HomeScreenNextStep.InterviewToday -> interviewWindowOpen(step.at, now, reading.choice.zone)
        is HomeScreenNextStep.OpenVacancyQuestions ->
            reading.choice.frequency == NextStepReminderFrequency.DailyAtNine &&
                !localTimeOf(now, reading.choice.zone).isBefore(firstSendTime)
    }

    private fun interviewWindowOpen(at: Instant, now: Instant, zone: ZoneId): Boolean =
        now < at && (!localTimeOf(now, zone).isBefore(firstSendTime) || localTimeOf(at, zone).isBefore(firstSendTime))

    private fun dayOf(moment: Instant, zone: ZoneId): LocalDate = moment.toJavaInstant().atZone(zone).toLocalDate()

    private fun localTimeOf(moment: Instant, zone: ZoneId): LocalTime =
        moment.toJavaInstant().atZone(zone).toLocalTime()

    private fun readingOf(settings: NextStepReminderSettings): ScheduleReading {
        val collector = ScheduleCollector()
        settings.writeTo(collector)
        return collector.readings.single()
    }

    override fun toString(): String = "NextStepReminderDuePolicy"

    /**
     * The part of the stored settings the due check needs.
     */
    private class ScheduleReading(val choice: NextStepReminderChoice, val pausedUntil: Instant?) {
        override fun toString(): String = "ScheduleReading($choice)"
    }

    /**
     * Keeps what the settings hand over, so the policy can read it once.
     */
    private class ScheduleCollector : NextStepReminderSettings.Record {
        val readings = mutableListOf<ScheduleReading>()

        override fun reminder(account: Uuid, choice: NextStepReminderChoice, pausedUntil: Instant?) {
            readings += ScheduleReading(choice, pausedUntil)
        }

        override fun toString(): String = "ScheduleCollector(${readings.size})"
    }
}
