package tallyvane.experience.application.usecase.correct

import tallyvane.experience.application.model.FactOverviewView
import tallyvane.platform.kernel.Failure

/**
 * What correcting a fact answers: the fact that replaced it, or the refusal.
 */
public sealed interface CorrectExperienceFactOutcome {
    /**
     * The old fact is replaced by [fact].
     */
    public class Corrected(public val fact: FactOverviewView) : CorrectExperienceFactOutcome {
        override fun equals(other: Any?): Boolean = other is Corrected && other.fact == fact

        override fun hashCode(): Int = fact.hashCode()

        override fun toString(): String = "Corrected($fact)"
    }

    /**
     * The correction was refused, and the fact stays as it was.
     */
    public sealed interface Failed :
        CorrectExperienceFactOutcome,
        Failure {
        /**
         * Nothing was said, or only blanks.
         */
        public class EmptyWords : Failed {
            override fun equals(other: Any?): Boolean = other is EmptyWords

            override fun hashCode(): Int = EmptyWords::class.hashCode()

            override fun toString(): String = "Failed.EmptyWords"
        }

        /**
         * The words are longer than the backend takes in one go.
         */
        public class TooLongWords : Failed {
            override fun equals(other: Any?): Boolean = other is TooLongWords

            override fun hashCode(): Int = TooLongWords::class.hashCode()

            override fun toString(): String = "Failed.TooLongWords"
        }

        /**
         * There is no such fact of the account, or it was already replaced.
         */
        public class UnknownFact : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownFact

            override fun hashCode(): Int = UnknownFact::class.hashCode()

            override fun toString(): String = "Failed.UnknownFact"
        }

        /**
         * Nothing the model read in the words holds as a new fact. The words are kept.
         */
        public class NothingToChange : Failed {
            override fun equals(other: Any?): Boolean = other is NothingToChange

            override fun hashCode(): Int = NothingToChange::class.hashCode()

            override fun toString(): String = "Failed.NothingToChange"
        }

        /**
         * The model could not read the words. They are kept.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * The account has spent what a day allows, and the model was not asked. The words are kept.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
