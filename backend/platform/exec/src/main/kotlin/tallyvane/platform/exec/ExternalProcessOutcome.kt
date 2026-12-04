package tallyvane.platform.exec

/**
 * What happened when a program was run by an [ExternalProcessRunner].
 *
 * Every way a run can end is a value, not an exception, so the caller decides what a failed run
 * means for its own work. The output of a program is kept for the caller and is not part of [toString].
 */
public sealed interface ExternalProcessOutcome {
    /**
     * The program finished on its own, with the exit code it returned and everything it printed.
     */
    public class Completed(public val exitCode: Int, public val output: String) : ExternalProcessOutcome {
        override fun equals(other: Any?): Boolean = other is Completed &&
            exitCode == other.exitCode &&
            output == other.output

        override fun hashCode(): Int = 31 * exitCode + output.hashCode()

        override fun toString(): String =
            "ExternalProcessOutcome.Completed(exitCode=$exitCode, outputLength=${output.length})"
    }

    /**
     * The program ran past its time limit and was stopped, together with any process it started.
     */
    public class TimedOut : ExternalProcessOutcome {
        override fun equals(other: Any?): Boolean = other is TimedOut

        override fun hashCode(): Int = 0

        override fun toString(): String = "ExternalProcessOutcome.TimedOut"
    }

    /**
     * The program printed more than the allowed number of bytes and was stopped before it finished.
     */
    public class OutputTooLarge : ExternalProcessOutcome {
        override fun equals(other: Any?): Boolean = other is OutputTooLarge

        override fun hashCode(): Int = 0

        override fun toString(): String = "ExternalProcessOutcome.OutputTooLarge"
    }

    /**
     * The program could not be started, with the reason the operating system gave.
     *
     * The reason is kept for the caller and is not part of [toString], because it can name a path.
     */
    public class NotStarted(public val reason: String) : ExternalProcessOutcome {
        override fun equals(other: Any?): Boolean = other is NotStarted && reason == other.reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "ExternalProcessOutcome.NotStarted"
    }
}
