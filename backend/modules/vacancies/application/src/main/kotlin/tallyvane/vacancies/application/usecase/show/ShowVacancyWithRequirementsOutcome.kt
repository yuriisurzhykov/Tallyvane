package tallyvane.vacancies.application.usecase.show

import tallyvane.platform.kernel.Failure
import tallyvane.vacancies.application.model.VacancyWithRequirementsView

/**
 * What showing a vacancy answers: the vacancy, or the refusal that it is not one the account can see.
 */
public sealed interface ShowVacancyWithRequirementsOutcome {
    /**
     * The vacancy of the account, with its requirements.
     */
    public class Shown(public val vacancy: VacancyWithRequirementsView) : ShowVacancyWithRequirementsOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.vacancy == vacancy

        override fun hashCode(): Int = vacancy.hashCode()

        override fun toString(): String = "Shown($vacancy)"
    }

    /**
     * No vacancy of this account has that identifier.
     */
    public sealed interface Failed :
        ShowVacancyWithRequirementsOutcome,
        Failure {
        /**
         * The vacancy is missing, or belongs to another account; the two are not told apart.
         */
        public class UnknownVacancy : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownVacancy

            override fun hashCode(): Int = UnknownVacancy::class.hashCode()

            override fun toString(): String = "Failed.UnknownVacancy"
        }
    }
}
