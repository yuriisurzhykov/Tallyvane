package tallyvane.platform.notification.logging

import org.slf4j.Logger
import tallyvane.platform.notification.Notification
import tallyvane.platform.notification.NotificationSender
import tallyvane.platform.notification.NotificationSendingOutcome

/**
 * Writes one log line per notification instead of delivering it.
 *
 * It stands in for real channels until they are connected. The text is left out of the line on
 * purpose: only its length is logged, so the log does not keep what people were told.
 */
internal class LoggingNotificationSender(private val log: Logger) : NotificationSender {
    override suspend fun send(notification: Notification): NotificationSendingOutcome {
        log.info(
            "Notification logged: kind={}, channel={}, account={}, textLength={}",
            notification.kind,
            notification.channel,
            notification.account,
            notification.text.length,
        )
        return NotificationSendingOutcome.Delivered()
    }
}
