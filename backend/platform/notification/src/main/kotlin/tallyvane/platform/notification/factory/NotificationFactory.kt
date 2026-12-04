package tallyvane.platform.notification.factory

import org.slf4j.Logger
import tallyvane.platform.notification.NotificationSender
import tallyvane.platform.notification.logging.LoggingNotificationSender

/**
 * The composition point for the notification port: the one place that decides which
 * [NotificationSender] runs.
 *
 * Callers ask this factory for a sender and never name the implementation, so replacing the log
 * with a real channel is a change here and in the server only.
 */
public class NotificationFactory {
    /**
     * A sender that writes each notification as a log line and reports it delivered.
     */
    public fun logging(log: Logger): NotificationSender = LoggingNotificationSender(log)
}
