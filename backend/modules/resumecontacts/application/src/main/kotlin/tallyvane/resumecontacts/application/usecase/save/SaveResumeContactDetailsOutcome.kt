package tallyvane.resumecontacts.application.usecase.save

import tallyvane.platform.kernel.Failure
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactDetailsViolation

/**
 * What saving the contact details answers: the details as they are kept, or the refusal and what offends.
 */
public sealed interface SaveResumeContactDetailsOutcome {
    /**
     * The contact details were kept, tidied as they are now.
     */
    public class Saved(public val details: ResumeContactDetails) : SaveResumeContactDetailsOutcome {
        override fun equals(other: Any?): Boolean = other is Saved && other.details == details

        override fun hashCode(): Int = details.hashCode()

        override fun toString(): String = "Saved($details)"
    }

    /**
     * The contact details were refused and nothing was written.
     */
    public sealed interface Failed :
        SaveResumeContactDetailsOutcome,
        Failure {
        /**
         * Some fields are too long or not valid; [violations] names each of them.
         */
        public class InvalidFields(public val violations: List<ResumeContactDetailsViolation>) : Failed {
            override fun equals(other: Any?): Boolean = other is InvalidFields && other.violations == violations

            override fun hashCode(): Int = violations.hashCode()

            override fun toString(): String = "InvalidFields(${violations.size})"
        }
    }
}
