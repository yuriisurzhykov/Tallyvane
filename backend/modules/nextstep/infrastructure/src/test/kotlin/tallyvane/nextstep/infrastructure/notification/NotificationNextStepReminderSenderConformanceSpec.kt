package tallyvane.nextstep.infrastructure.notification

import tallyvane.nextstep.application.port.notification.NextStepReminderSender
import tallyvane.nextstep.application.port.notification.NextStepReminderSenderConformance
import tallyvane.platform.notification.NotificationSenderFake

/**
 * The sender over the platform's notification port, judged by the same suite the in-memory fake passes. The platform's
 * sender here is the recording fake, so the suite checks the sender and not a channel.
 */
class NotificationNextStepReminderSenderConformanceSpec : NextStepReminderSenderConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val sender: NextStepReminderSender = NotificationNextStepReminderSender(NotificationSenderFake())
    }
}
