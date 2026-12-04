package tallyvane.nextstep.application.usecase.sendreminders

/**
 * What one pass over the reminder settings answers: how many reminders went out, and how many did not.
 */
public sealed interface SendDueNextStepRemindersOutcome {
    /**
     * The pass ended; every account was looked at, and a failed account does not stop the others.
     */
    public class Completed(public val sent: Int, public val failed: Int) : SendDueNextStepRemindersOutcome {
        /**
         * The totals of this pass and [other] added together.
         */
        public operator fun plus(other: Completed): Completed = Completed(sent + other.sent, failed + other.failed)

        override fun equals(other: Any?): Boolean = other is Completed && other.sent == sent && other.failed == failed

        override fun hashCode(): Int = listOf(sent, failed).hashCode()

        override fun toString(): String = "Completed($sent, $failed)"
    }
}
