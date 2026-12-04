package tallyvane.resume.application.usecase.confirm

import tallyvane.platform.kernel.Failure
import tallyvane.resume.application.model.screen.ResumeLineView

/**
 * What confirming a line as new experience answers: the line as saved, or the reason nothing was edited.
 */
public sealed interface ConfirmResumeLineAsNewExperienceOutcome {
    /**
     * The line was saved with the new text and the facts the words gave.
     */
    public class Saved(public val line: ResumeLineView) : ConfirmResumeLineAsNewExperienceOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.line == line

        override fun hashCode(): Int = line.hashCode()

        override fun toString(): String = "Saved($line)"
    }

    /**
     * The line was not saved.
     */
    public sealed interface Failed :
        ConfirmResumeLineAsNewExperienceOutcome,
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
         * "This résumé was sent and cannot be changed." The resume is frozen.
         */
        public class Frozen : Failed {
            override fun equals(other: Any?): Boolean = other is Frozen

            override fun hashCode(): Int = Frozen::class.hashCode()

            override fun toString(): String = "Failed.Frozen"
        }

        /**
         * "Nothing new about your work was found in this line." The words held no fact, so nothing is kept.
         */
        public class NothingToRecord : Failed {
            override fun equals(other: Any?): Boolean = other is NothingToRecord

            override fun hashCode(): Int = NothingToRecord::class.hashCode()

            override fun toString(): String = "Failed.NothingToRecord"
        }

        /**
         * "The résumé cannot be written right now. Try again later." The model did not answer. The words are kept
         * as not yet read, and the line stays as it was.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * "Today's limit is used up, try again tomorrow." The words are kept as not yet read, and the line stays.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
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
    }
}
