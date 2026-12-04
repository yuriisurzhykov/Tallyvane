package tallyvane.resume.application.usecase.show

import tallyvane.platform.kernel.Failure
import tallyvane.resume.application.model.screen.ResumeScreenView

/**
 * What asking for a resume answers: the resume screen, or the reason there is none.
 */
public sealed interface ShowResumeForVacancyOutcome {
    /**
     * The resume of the vacancy as it stands, frozen or not.
     */
    public class Shown(public val screen: ResumeScreenView) : ShowResumeForVacancyOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.screen == screen

        override fun hashCode(): Int = screen.hashCode()

        override fun toString(): String = "Shown($screen)"
    }

    /**
     * The resume was not shown.
     */
    public sealed interface Failed :
        ShowResumeForVacancyOutcome,
        Failure {
        /**
         * No resume has been built for the vacancy of the account yet, or the vacancy is not theirs.
         */
        public class NotBuiltYet : Failed {
            override fun equals(other: Any?): Boolean = other is NotBuiltYet

            override fun hashCode(): Int = NotBuiltYet::class.hashCode()

            override fun toString(): String = "Failed.NotBuiltYet"
        }
    }
}
