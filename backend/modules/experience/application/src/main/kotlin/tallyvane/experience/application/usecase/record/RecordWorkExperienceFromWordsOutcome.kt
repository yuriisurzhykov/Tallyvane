package tallyvane.experience.application.usecase.record

import tallyvane.experience.application.model.FactOverviewView
import tallyvane.experience.application.model.FollowUpQuestionView
import tallyvane.platform.kernel.Failure

/**
 * What recording a person's words answers: what was added with the one question to ask, or the refusal.
 */
public sealed interface RecordWorkExperienceFromWordsOutcome {
    /**
     * The words were kept; these facts were new, and this is what to ask next, if anything.
     */
    public class Recorded(
        public val addedFacts: List<FactOverviewView>,
        public val followUpQuestion: FollowUpQuestionView?,
    ) : RecordWorkExperienceFromWordsOutcome {
        override fun equals(other: Any?): Boolean =
            other is Recorded && other.addedFacts == addedFacts && other.followUpQuestion == followUpQuestion

        override fun hashCode(): Int = listOf(addedFacts, followUpQuestion).hashCode()

        override fun toString(): String = "Recorded(${addedFacts.size}, $followUpQuestion)"
    }

    /**
     * The recording was refused. Where the model failed, the words are kept all the same.
     */
    public sealed interface Failed :
        RecordWorkExperienceFromWordsOutcome,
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
         * The channel named is not one words come in by.
         */
        public class UnknownChannel : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownChannel

            override fun hashCode(): Int = UnknownChannel::class.hashCode()

            override fun toString(): String = "Failed.UnknownChannel"
        }

        /**
         * The detail said to be answered is not one the backend asks about.
         */
        public class UnknownDetail : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownDetail

            override fun hashCode(): Int = UnknownDetail::class.hashCode()

            override fun toString(): String = "Failed.UnknownDetail"
        }

        /**
         * The open workplace is not a workplace of the account.
         */
        public class UnknownWorkplace : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownWorkplace

            override fun hashCode(): Int = UnknownWorkplace::class.hashCode()

            override fun toString(): String = "Failed.UnknownWorkplace"
        }

        /**
         * The answered entry is not an entry of the account.
         */
        public class UnknownEntry : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownEntry

            override fun hashCode(): Int = UnknownEntry::class.hashCode()

            override fun toString(): String = "Failed.UnknownEntry"
        }

        /**
         * The model could not read the words.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * The account has spent what a day allows, and the model was not asked.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
