package tallyvane.nextstep.application.model.reminder

/**
 * What sending one reminder answered: it went out, or it did not.
 */
public sealed interface NextStepReminderSendingOutcome {
    /**
     * The reminder was handed to its channel.
     */
    public class Sent : NextStepReminderSendingOutcome {
        override fun equals(other: Any?): Boolean = other is Sent

        override fun hashCode(): Int = Sent::class.hashCode()

        override fun toString(): String = "Sent"
    }

    /**
     * The reminder was not handed to its channel.
     */
    public class Failed : NextStepReminderSendingOutcome {
        override fun equals(other: Any?): Boolean = other is Failed

        override fun hashCode(): Int = Failed::class.hashCode()

        override fun toString(): String = "Failed"
    }
}
