package tallyvane.platform.mail

/**
 * What happened when a letter was handed to an [EmailSender].
 *
 * A refusal is a value, not an exception, so the caller decides what a failed letter means for
 * its own work. [Rejected.reason] is kept for the caller and is not part of [toString].
 */
public sealed interface EmailSendingOutcome {
    /**
     * The letter was accepted by the sender.
     */
    public class Sent : EmailSendingOutcome {
        override fun equals(other: Any?): Boolean = other is Sent

        override fun hashCode(): Int = 0

        override fun toString(): String = "EmailSendingOutcome.Sent"
    }

    /**
     * The letter was not accepted, with the reason the sender gave.
     */
    public class Rejected(public val reason: String) : EmailSendingOutcome {
        override fun equals(other: Any?): Boolean = other is Rejected && reason == other.reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "EmailSendingOutcome.Rejected"
    }
}
