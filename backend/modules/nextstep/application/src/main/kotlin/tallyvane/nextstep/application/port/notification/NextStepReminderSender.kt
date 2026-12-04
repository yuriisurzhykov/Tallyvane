package tallyvane.nextstep.application.port.notification

import tallyvane.nextstep.application.model.reminder.NextStepReminderSendingOutcome
import tallyvane.nextstep.application.model.reminder.NextStepReminderView

/**
 * Hands one reminder to the channel it is due on. A failure to deliver is an outcome, so an implementation answers
 * [NextStepReminderSendingOutcome.Failed] instead of throwing.
 */
public interface NextStepReminderSender {
    /**
     * Sends [reminder] and tells whether it went out.
     */
    public suspend fun send(reminder: NextStepReminderView): NextStepReminderSendingOutcome
}
