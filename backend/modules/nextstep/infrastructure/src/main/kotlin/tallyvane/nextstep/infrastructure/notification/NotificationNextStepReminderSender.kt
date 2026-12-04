package tallyvane.nextstep.infrastructure.notification

import tallyvane.nextstep.application.model.reminder.NextStepReminderSendingOutcome
import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import tallyvane.nextstep.application.port.notification.NextStepReminderSender
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.platform.notification.Notification
import tallyvane.platform.notification.NotificationChannel
import tallyvane.platform.notification.NotificationSender
import tallyvane.platform.notification.NotificationSendingOutcome

/**
 * Hands a next-step reminder to the platform's notification sender as the notification it is.
 *
 * The account and the channel are passed on unchanged, and the kind and the sentence say what the reminder is about. A
 * refused notification is answered as a failed reminder, so the sweep may retry it. Nothing here logs the notification,
 * so the sentence, which may name a company, never reaches a log line.
 */
internal class NotificationNextStepReminderSender(private val notifications: NotificationSender) :
    NextStepReminderSender {
    private val text = NextStepReminderNotificationText()

    override suspend fun send(reminder: NextStepReminderView): NextStepReminderSendingOutcome =
        when (notifications.send(notificationOf(reminder))) {
            is NotificationSendingOutcome.Delivered -> NextStepReminderSendingOutcome.Sent()
            is NotificationSendingOutcome.Failed -> NextStepReminderSendingOutcome.Failed()
        }

    private fun notificationOf(reminder: NextStepReminderView): Notification = Notification(
        account = reminder.account,
        kind = kindWord(reminder.kind),
        channel = channelOf(reminder.channel),
        text = text.of(reminder),
    )

    private fun kindWord(kind: NextStepReminderKind): String = when (kind) {
        NextStepReminderKind.Interview -> "interview_today"
        NextStepReminderKind.Question -> "open_vacancy_questions"
    }

    private fun channelOf(channel: NextStepReminderChannel): NotificationChannel = when (channel) {
        NextStepReminderChannel.Telegram -> NotificationChannel.Telegram
        NextStepReminderChannel.InApp -> NotificationChannel.InApp
    }

    override fun toString(): String = "NotificationNextStepReminderSender"
}
