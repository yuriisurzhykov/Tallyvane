package tallyvane.vacancymatching.application.usecase.show

import tallyvane.platform.kernel.Failure
import tallyvane.vacancymatching.application.model.screen.VacancyComparisonScreenView

/**
 * What asking for a comparison screen answers: the screen, or the reason there is none.
 */
public sealed interface ShowVacancyComparisonOutcome {
    /**
     * The comparison screen of the vacancy as it stands.
     */
    public class Shown(public val screen: VacancyComparisonScreenView) : ShowVacancyComparisonOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.screen == screen

        override fun hashCode(): Int = screen.hashCode()

        override fun toString(): String = "Shown($screen)"
    }

    /**
     * The screen was not shown.
     */
    public sealed interface Failed :
        ShowVacancyComparisonOutcome,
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
         * The vacancy has not been compared with the experience yet.
         */
        public class NotComparedYet : Failed {
            override fun equals(other: Any?): Boolean = other is NotComparedYet

            override fun hashCode(): Int = NotComparedYet::class.hashCode()

            override fun toString(): String = "Failed.NotComparedYet"
        }
    }
}
