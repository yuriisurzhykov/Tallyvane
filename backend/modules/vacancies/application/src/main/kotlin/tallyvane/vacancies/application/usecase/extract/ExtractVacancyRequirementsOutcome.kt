package tallyvane.vacancies.application.usecase.extract

import tallyvane.platform.kernel.Failure
import tallyvane.vacancies.application.model.VacancyWithRequirementsView

/**
 * What reading the requirements answers: the vacancy with its requirements, or the reason there are none to show.
 */
public sealed interface ExtractVacancyRequirementsOutcome {
    /**
     * The vacancy with its requirements, read now or read before.
     */
    public class Extracted(public val vacancy: VacancyWithRequirementsView) : ExtractVacancyRequirementsOutcome {
        override fun equals(other: Any?): Boolean = other is Extracted && other.vacancy == vacancy

        override fun hashCode(): Int = vacancy.hashCode()

        override fun toString(): String = "Extracted($vacancy)"
    }

    /**
     * The requirements were not read, and nothing was written.
     */
    public sealed interface Failed :
        ExtractVacancyRequirementsOutcome,
        Failure {
        /**
         * No vacancy of this account has that identifier.
         */
        public class UnknownVacancy : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownVacancy

            override fun hashCode(): Int = UnknownVacancy::class.hashCode()

            override fun toString(): String = "Failed.UnknownVacancy"
        }

        /**
         * The model read the text and found no requirement that holds in it.
         */
        public class NoRequirementsFound : Failed {
            override fun equals(other: Any?): Boolean = other is NoRequirementsFound

            override fun hashCode(): Int = NoRequirementsFound::class.hashCode()

            override fun toString(): String = "Failed.NoRequirementsFound"
        }

        /**
         * The model could not be asked, or did not answer in the form the backend reads.
         */
        public class ModelUnavailable : Failed {
            override fun equals(other: Any?): Boolean = other is ModelUnavailable

            override fun hashCode(): Int = ModelUnavailable::class.hashCode()

            override fun toString(): String = "Failed.ModelUnavailable"
        }

        /**
         * The account has spent what a day allows for the model.
         */
        public class BudgetSpent : Failed {
            override fun equals(other: Any?): Boolean = other is BudgetSpent

            override fun hashCode(): Int = BudgetSpent::class.hashCode()

            override fun toString(): String = "Failed.BudgetSpent"
        }
    }
}
