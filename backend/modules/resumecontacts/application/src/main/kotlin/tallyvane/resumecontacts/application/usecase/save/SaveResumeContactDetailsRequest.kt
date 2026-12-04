package tallyvane.resumecontacts.application.usecase.save

import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

/**
 * Asks for the contact details of [account] to be replaced by [fields].
 */
public class SaveResumeContactDetailsRequest(public val account: Uuid, public val fields: ResumeContactFields) {
    override fun toString(): String = "SaveResumeContactDetailsRequest($account)"
}
