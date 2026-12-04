package tallyvane.resume.application.usecase.build

import tallyvane.platform.kernel.Failure
import tallyvane.resume.application.model.screen.ResumeScreenView

/**
 * What building a resume answers: the resume screen as it stands after the build, or the reason it was not built.
 */
public sealed interface BuildResumeForVacancyOutcome {
    /**
     * The resume was built, or rebuilt, and kept. [screen] is the resume as the person now sees it.
     */
    public class Built(public val screen: ResumeScreenView) : BuildResumeForVacancyOutcome {
        override fun equals(other: Any?): Boolean = other is Built && other.screen == screen

        override fun hashCode(): Int = screen.hashCode()

        override fun toString(): String = "Built($screen)"
    }

    /**
     * The resume was not built, and nothing was written.
     */
    public sealed interface Failed :
        BuildResumeForVacancyOutcome,
        Failure {
        /**
         * There is no such vacancy of the account, or it was deleted while the model was asked.
         */
        public class UnknownVacancy : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownVacancy

            override fun hashCode(): Int = UnknownVacancy::class.hashCode()

            override fun toString(): String = "Failed.UnknownVacancy"
        }

        /**
         * The vacancy has no comparison with the experience yet, or the comparison is outdated. The owner approved the
         * text shown to the person: "Compare this vacancy with your experience first."
         */
        public class NotCompared : Failed {
            override fun equals(other: Any?): Boolean = other is NotCompared

            override fun hashCode(): Int = NotCompared::class.hashCode()

            override fun toString(): String = "Failed.NotCompared"
        }

        /**
         * The comparison with the experience still has open required questions. [count] is the number of them.
         */
        public class OpenQuestionsRemain(public val count: Int) : Failed {
            override fun equals(other: Any?): Boolean = other is OpenQuestionsRemain && other.count == count

            override fun hashCode(): Int = count.hashCode()

            override fun toString(): String = "Failed.OpenQuestionsRemain($count)"
        }

        /**
         * The experience holds nothing a resume could show.
         */
        public class NothingToShow : Failed {
            override fun equals(other: Any?): Boolean = other is NothingToShow

            override fun hashCode(): Int = NothingToShow::class.hashCode()

            override fun toString(): String = "Failed.NothingToShow"
        }

        /**
         * The resume was sent and is frozen, so it cannot be built again.
         */
        public class Frozen : Failed {
            override fun equals(other: Any?): Boolean = other is Frozen

            override fun hashCode(): Int = Frozen::class.hashCode()

            override fun toString(): String = "Failed.Frozen"
        }

        /**
         * The model gave no usable answer.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * Today's budget for model calls is spent.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
