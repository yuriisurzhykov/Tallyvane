package tallyvane.platform.notification

/**
 * The port through which features send notifications.
 *
 * Features depend on this interface only; the composition root picks the implementation, so a
 * Telegram or email sender can replace the logging one without touching any feature.
 */
public interface NotificationSender {
    /**
     * Hands [notification] to its channel and reports what the sender did with it.
     */
    public suspend fun send(notification: Notification): NotificationSendingOutcome
}
