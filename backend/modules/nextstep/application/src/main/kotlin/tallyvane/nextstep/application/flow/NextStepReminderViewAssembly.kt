package tallyvane.nextstep.application.flow

import tallyvane.nextstep.application.model.reading.NextStepReminderSettingsReading
import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.nextstep.domain.step.HomeScreenNextStep

/**
 * Turns a home screen step into the reminder that is sent for it.
 * A step that is never sent as a reminder gives no reminder.
 */
public class NextStepReminderViewAssembly {
    /**
     * The reminder for [step] to the account in [reading], or null for a step that is never sent as a reminder.
     */
    public fun reminderOf(reading: NextStepReminderSettingsReading, step: HomeScreenNextStep): NextStepReminderView? =
        when (step) {
            is HomeScreenNextStep.InterviewToday -> NextStepReminderView(
                reading.account,
                NextStepReminderKind.Interview,
                reading.choice.channel,
                step.company,
                step.at,
                reading.choice.zone,
                null,
            )

            is HomeScreenNextStep.OpenVacancyQuestions -> NextStepReminderView(
                reading.account,
                NextStepReminderKind.Question,
                reading.choice.channel,
                step.company,
                null,
                reading.choice.zone,
                step.questionCount,
            )

            is HomeScreenNextStep.FirstVisit, is HomeScreenNextStep.NothingUrgent -> null
        }

    override fun toString(): String = "NextStepReminderViewAssembly"
}
