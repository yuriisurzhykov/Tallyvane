package tallyvane.vacancymatching.application.usecase.decline

import tallyvane.platform.kernel.Failure
import tallyvane.vacancymatching.application.model.screen.VacancyComparisonScreenView

/**
 * What declining a requirement question gives back: the comparison screen, or the reason the decline was refused.
 */
public sealed interface DeclineUncoveredRequirementQuestionOutcome {
    /**
     * The requirement is declined, or it was closed already and nothing was written. [screen] is the comparison as it
     * stands now.
     */
    public class Declined(public val screen: VacancyComparisonScreenView) : DeclineUncoveredRequirementQuestionOutcome {
        override fun equals(other: Any?): Boolean = other is Declined && other.screen == screen

        override fun hashCode(): Int = screen.hashCode()

        override fun toString(): String = "Declined($screen)"
    }

    /**
     * The decline was refused, and nothing was written.
     */
    public sealed interface Failed :
        DeclineUncoveredRequirementQuestionOutcome,
        Failure {
        /**
         * There is no such requirement of the account, or the vacancy is not compared yet.
         */
        public class UnknownRequirement : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownRequirement

            override fun hashCode(): Int = UnknownRequirement::class.hashCode()

            override fun toString(): String = "Failed.UnknownRequirement"
        }
    }
}
