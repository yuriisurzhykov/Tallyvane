package tallyvane.resumecontacts.application.usecase.show

import kotlin.uuid.Uuid

/**
 * Asks for the contact details of [account], the signed-in person asking.
 */
public class ShowResumeContactDetailsRequest(public val account: Uuid) {
    override fun toString(): String = "ShowResumeContactDetailsRequest($account)"
}
