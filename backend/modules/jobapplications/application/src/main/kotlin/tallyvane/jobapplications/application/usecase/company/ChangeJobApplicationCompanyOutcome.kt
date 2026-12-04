package tallyvane.jobapplications.application.usecase.company

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.platform.kernel.Failure

/**
 * What typing the company answers: the application with the company set, or the refusal with its reason.
 */
public sealed interface ChangeJobApplicationCompanyOutcome {
    /**
     * The application with its company as the person typed it, or as the vacancy names it once theirs is removed.
     */
    public class Changed(public val details: JobApplicationDetailsView) : ChangeJobApplicationCompanyOutcome {
        override fun equals(other: Any?): Boolean = other is Changed && other.details == details

        override fun hashCode(): Int = details.hashCode()

        override fun toString(): String = "Changed($details)"
    }

    /**
     * The company is refused.
     */
    public sealed interface Failed :
        ChangeJobApplicationCompanyOutcome,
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
         * The company is longer than the backend keeps.
         */
        public class TooLongCompanyName : Failed {
            override fun equals(other: Any?): Boolean = other is TooLongCompanyName

            override fun hashCode(): Int = TooLongCompanyName::class.hashCode()

            override fun toString(): String = "Failed.TooLongCompanyName"
        }
    }
}
