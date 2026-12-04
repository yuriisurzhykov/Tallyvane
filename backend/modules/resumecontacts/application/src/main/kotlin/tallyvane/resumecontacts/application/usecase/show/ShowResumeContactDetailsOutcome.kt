package tallyvane.resumecontacts.application.usecase.show

import tallyvane.resumecontacts.domain.details.ResumeContactDetails

/**
 * What asking for the contact details answers. Asking never fails: an account that saved nothing sees empty ones.
 */
public sealed interface ShowResumeContactDetailsOutcome {
    /**
     * The contact details as they are kept, or empty ones when nothing was saved.
     */
    public class Shown(public val details: ResumeContactDetails) : ShowResumeContactDetailsOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.details == details

        override fun hashCode(): Int = details.hashCode()

        override fun toString(): String = "Shown($details)"
    }
}
