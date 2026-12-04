package tallyvane.nextstep.application.port.notification

import tallyvane.nextstep.application.model.reminder.NextStepReminderSendingOutcome
import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import java.util.concurrent.atomic.AtomicInteger

/**
 * An in-memory [NextStepReminderSender] that keeps what it delivered and fails the sends a test asks it to fail.
 */
class NextStepReminderSenderFake : NextStepReminderSender {
    private val delivered = mutableListOf<NextStepReminderView>()
    private val refusals = AtomicInteger(0)

    /**
     * The reminders that went out, in the order they were sent.
     */
    val sentReminders: List<NextStepReminderView> get() = delivered.toList()

    /**
     * Makes the next [times] sends fail.
     */
    fun failNext(times: Int) {
        refusals.set(times)
    }

    override suspend fun send(reminder: NextStepReminderView): NextStepReminderSendingOutcome {
        if (refusals.getAndDecrement() > 0) {
            return NextStepReminderSendingOutcome.Failed()
        }
        delivered += reminder
        return NextStepReminderSendingOutcome.Sent()
    }

    override fun toString(): String = "NextStepReminderSenderFake(${delivered.size})"
}
