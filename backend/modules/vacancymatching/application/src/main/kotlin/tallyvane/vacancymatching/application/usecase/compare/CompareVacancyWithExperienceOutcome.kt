package tallyvane.vacancymatching.application.usecase.compare

import tallyvane.platform.kernel.Failure
import tallyvane.vacancymatching.application.model.screen.ComparisonCountView

/**
 * What comparing a vacancy with the experience of a person answers: the count shown on the screen, or the refusal.
 */
public sealed interface CompareVacancyWithExperienceOutcome {
    /**
     * The comparison is made, or was already made and still stands. [count] is the count the screen shows.
     */
    public class Compared(public val count: ComparisonCountView) : CompareVacancyWithExperienceOutcome {
        override fun equals(other: Any?): Boolean = other is Compared && other.count == count

        override fun hashCode(): Int = count.hashCode()

        override fun toString(): String = "Compared($count)"
    }

    /**
     * The comparison was refused, and nothing was written.
     */
    public sealed interface Failed :
        CompareVacancyWithExperienceOutcome,
        Failure {
        /**
         * There is no such vacancy of the account.
         */
        public class UnknownVacancy : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownVacancy

            override fun hashCode(): Int = UnknownVacancy::class.hashCode()

            override fun toString(): String = "Failed.UnknownVacancy"
        }

        /**
         * The vacancy has no requirements to compare.
         */
        public class NoRequirements : Failed {
            override fun equals(other: Any?): Boolean = other is NoRequirements

            override fun hashCode(): Int = NoRequirements::class.hashCode()

            override fun toString(): String = "Failed.NoRequirements"
        }

        /**
         * The account has told no facts about its work yet.
         */
        public class NoExperience : Failed {
            override fun equals(other: Any?): Boolean = other is NoExperience

            override fun hashCode(): Int = NoExperience::class.hashCode()

            override fun toString(): String = "Failed.NoExperience"
        }

        /**
         * The model could not evaluate the requirements. The stored comparison stays as it was.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * The account has spent what a day allows, and the model was not asked. The stored comparison stays as it was.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
