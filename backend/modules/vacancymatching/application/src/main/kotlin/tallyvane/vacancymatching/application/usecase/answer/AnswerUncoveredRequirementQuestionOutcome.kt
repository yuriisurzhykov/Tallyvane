package tallyvane.vacancymatching.application.usecase.answer

import tallyvane.platform.kernel.Failure
import tallyvane.vacancymatching.application.model.screen.FollowUpQuestionView
import tallyvane.vacancymatching.application.model.screen.VacancyComparisonScreenView

/**
 * What answering a requirement question gives back: the comparison screen with the question that is owed next, or the
 * reason the answer was refused.
 */
public sealed interface AnswerUncoveredRequirementQuestionOutcome {
    /**
     * The words were kept. [screen] is the comparison as it stands now; [followUp] is the question about a new
     * fact, when one is owed.
     */
    public class Answered(public val screen: VacancyComparisonScreenView, public val followUp: FollowUpQuestionView?) :
        AnswerUncoveredRequirementQuestionOutcome {
        override fun equals(other: Any?): Boolean = other is Answered &&
            other.screen == screen &&
            other.followUp == followUp

        override fun hashCode(): Int = listOf(screen, followUp).hashCode()

        override fun toString(): String = "Answered(${screen.count.closed} of ${screen.count.total})"
    }

    /**
     * The answer was refused.
     */
    public sealed interface Failed :
        AnswerUncoveredRequirementQuestionOutcome,
        Failure {
        /**
         * The words are empty once the invisible characters and the blanks are taken out.
         */
        public class EmptyWords : Failed {
            override fun equals(other: Any?): Boolean = other is EmptyWords

            override fun hashCode(): Int = EmptyWords::class.hashCode()

            override fun toString(): String = "Failed.EmptyWords"
        }

        /**
         * The words are longer than the longest text a person may send at once.
         */
        public class TooLongWords : Failed {
            override fun equals(other: Any?): Boolean = other is TooLongWords

            override fun hashCode(): Int = TooLongWords::class.hashCode()

            override fun toString(): String = "Failed.TooLongWords"
        }

        /**
         * The way the words came in is not one this module knows.
         */
        public class UnknownChannel : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownChannel

            override fun hashCode(): Int = UnknownChannel::class.hashCode()

            override fun toString(): String = "Failed.UnknownChannel"
        }

        /**
         * There is no such requirement of the account, or the vacancy is not compared yet.
         */
        public class UnknownRequirement : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownRequirement

            override fun hashCode(): Int = UnknownRequirement::class.hashCode()

            override fun toString(): String = "Failed.UnknownRequirement"
        }

        /**
         * The model could not evaluate the requirements. The words are kept; the requirement stays open.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * Today's budget for model calls is spent. The words are kept; the requirement stays open.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
