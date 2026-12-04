package tallyvane.resume.application.usecase.rewrite

import tallyvane.platform.kernel.Failure
import tallyvane.resume.application.model.screen.ResumeLineView

/**
 * What rewriting a line answers: the line as saved, the numbers and names to confirm first, or the reason nothing was
 * changed.
 */
public sealed interface RewriteResumeLineByInstructionOutcome {
    /**
     * The line was saved with the rewritten text and the facts that back it.
     */
    public class Saved(public val line: ResumeLineView) : RewriteResumeLineByInstructionOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.line == line

        override fun hashCode(): Int = line.hashCode()

        override fun toString(): String = "Saved($line)"
    }

    /**
     * The rewritten text says numbers or known names that no fact gives. Nothing was saved; the person confirms them
     * as new experience first. [unconfirmed] are they, as the model wrote them.
     */
    public class NeedsConfirmation(public val unconfirmed: List<String>) : RewriteResumeLineByInstructionOutcome {
        override fun equals(other: Any?): Boolean = other is NeedsConfirmation && other.unconfirmed == unconfirmed

        override fun hashCode(): Int = unconfirmed.hashCode()

        override fun toString(): String = "NeedsConfirmation(${unconfirmed.size} unconfirmed)"
    }

    /**
     * The line was not saved.
     */
    public sealed interface Failed :
        RewriteResumeLineByInstructionOutcome,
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
         * "Write some text first." The instruction is blank.
         */
        public class EmptyText : Failed {
            override fun equals(other: Any?): Boolean = other is EmptyText

            override fun hashCode(): Int = EmptyText::class.hashCode()

            override fun toString(): String = "Failed.EmptyText"
        }

        /**
         * "This text is too long." The instruction is longer than an instruction may be.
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

        /**
         * "The résumé cannot be written right now. Try again later." The model gave no usable line, or no answer.
         * The line stays as it was.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * "Today's limit is used up, try again tomorrow." The line stays as it was.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
