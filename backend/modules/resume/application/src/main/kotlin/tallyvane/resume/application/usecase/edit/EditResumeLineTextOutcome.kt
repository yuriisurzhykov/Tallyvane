package tallyvane.resume.application.usecase.edit

import tallyvane.platform.kernel.Failure
import tallyvane.resume.application.model.screen.ResumeLineView

/**
 * What editing a line answers: the line as saved, the numbers and names to confirm first, or the reason nothing was
 * changed.
 */
public sealed interface EditResumeLineTextOutcome {
    /**
     * The line was saved with the new text and the facts that back it.
     */
    public class Saved(public val line: ResumeLineView) : EditResumeLineTextOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.line == line

        override fun hashCode(): Int = line.hashCode()

        override fun toString(): String = "Saved($line)"
    }

    /**
     * The text says numbers or known names that no fact gives. Nothing was saved; the person confirms them as new
     * experience first. [unconfirmed] are they, as the text wrote them.
     */
    public class NeedsConfirmation(public val unconfirmed: List<String>) : EditResumeLineTextOutcome {
        override fun equals(other: Any?): Boolean = other is NeedsConfirmation && other.unconfirmed == unconfirmed

        override fun hashCode(): Int = unconfirmed.hashCode()

        override fun toString(): String = "NeedsConfirmation(${unconfirmed.size} unconfirmed)"
    }

    /**
     * The line was not saved.
     */
    public sealed interface Failed :
        EditResumeLineTextOutcome,
        Failure {
        /**
         * "This line was not found." The line is not in a resume of the account.
         */
        public class UnknownLine : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownLine

            override fun hashCode(): Int = UnknownLine::class.hashCode()

            override fun toString(): String = "Failed.UnknownLine"
        }

        /**
         * "Write some text first." The text is blank.
         */
        public class EmptyText : Failed {
            override fun equals(other: Any?): Boolean = other is EmptyText

            override fun hashCode(): Int = EmptyText::class.hashCode()

            override fun toString(): String = "Failed.EmptyText"
        }

        /**
         * "This text is too long." The text is longer than a resume line may be.
         */
        public class TooLongText : Failed {
            override fun equals(other: Any?): Boolean = other is TooLongText

            override fun hashCode(): Int = TooLongText::class.hashCode()

            override fun toString(): String = "Failed.TooLongText"
        }

        /**
         * "This résumé was sent and cannot be changed." The resume is frozen.
         */
        public class Frozen : Failed {
            override fun equals(other: Any?): Boolean = other is Frozen

            override fun hashCode(): Int = Frozen::class.hashCode()

            override fun toString(): String = "Failed.Frozen"
        }
    }
}
