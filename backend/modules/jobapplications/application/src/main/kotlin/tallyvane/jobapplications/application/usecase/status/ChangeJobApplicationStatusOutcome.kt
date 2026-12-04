package tallyvane.jobapplications.application.usecase.status

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.platform.kernel.Failure

/**
 * What changing the status answers: the application as it is after the change, or the refusal with its reason.
 */
public sealed interface ChangeJobApplicationStatusOutcome {
    /**
     * The application with its status as it now stands. A repeat of the status it already has is answered the same way,
     * and writes nothing.
     */
    public class Changed(public val details: JobApplicationDetailsView) : ChangeJobApplicationStatusOutcome {
        override fun equals(other: Any?): Boolean = other is Changed && other.details == details

        override fun hashCode(): Int = details.hashCode()

        override fun toString(): String = "Changed($details)"
    }

    /**
     * The change is refused.
     */
    public sealed interface Failed :
        ChangeJobApplicationStatusOutcome,
        Failure {
        /**
         * The application is missing, or belongs to another account; the two are not told apart.
         */
        public class UnknownApplication : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownApplication

            override fun hashCode(): Int = UnknownApplication::class.hashCode()

            override fun toString(): String = "Failed.UnknownApplication"
        }

        /**
         * The status spelled in the request is none of the six there are.
         */
        public class UnknownStatus : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownStatus

            override fun hashCode(): Int = UnknownStatus::class.hashCode()

            override fun toString(): String = "Failed.UnknownStatus"
        }
    }
}
