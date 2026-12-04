package tallyvane.platform.notification

/**
 * What happened when a notification was handed to a [NotificationSender].
 *
 * A failure is a value, not an exception, so the caller decides what an undelivered notification
 * means for its own work. [Failed.reason] is kept for the caller and is not part of [toString].
 */
public sealed interface NotificationSendingOutcome {
    /**
     * The sender accepted the notification.
     */
    public class Delivered : NotificationSendingOutcome {
        override fun equals(other: Any?): Boolean = other is Delivered

        override fun hashCode(): Int = 0

        override fun toString(): String = "NotificationSendingOutcome.Delivered"
    }

    /**
     * The sender did not accept the notification, with the reason it gave.
     */
    public class Failed(public val reason: String) : NotificationSendingOutcome {
        override fun equals(other: Any?): Boolean = other is Failed && reason == other.reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "NotificationSendingOutcome.Failed"
    }
}
