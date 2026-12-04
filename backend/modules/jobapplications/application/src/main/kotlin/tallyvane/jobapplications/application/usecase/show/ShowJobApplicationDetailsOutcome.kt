package tallyvane.jobapplications.application.usecase.show

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.platform.kernel.Failure

/**
 * What showing an application answers: its details, or the refusal that the account has no such application.
 */
public sealed interface ShowJobApplicationDetailsOutcome {
    /**
     * The application of the account, with its history.
     */
    public class Shown(public val details: JobApplicationDetailsView) : ShowJobApplicationDetailsOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.details == details

        override fun hashCode(): Int = details.hashCode()

        override fun toString(): String = "Shown($details)"
    }

    /**
     * The application does not exist or belongs to another account.
     */
    public sealed interface Failed :
        ShowJobApplicationDetailsOutcome,
        Failure {
        /**
         * The application is missing, or belongs to another account; the two are not told apart.
         */
        public class UnknownApplication : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownApplication

            override fun hashCode(): Int = UnknownApplication::class.hashCode()

            override fun toString(): String = "Failed.UnknownApplication"
        }
    }
}
