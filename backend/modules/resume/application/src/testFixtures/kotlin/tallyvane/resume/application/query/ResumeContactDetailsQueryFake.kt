package tallyvane.resume.application.query

import tallyvane.resumecontacts.contract.model.ResumeContactDetailsView
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import kotlin.uuid.Uuid

/**
 * A [ResumeContactDetailsQuery] for an account that has left every field empty. The resume use cases that build and
 * show a resume never read the contact details, so no test needs more.
 */
class ResumeContactDetailsQueryFake : ResumeContactDetailsQuery {
    override fun contactDetailsOf(account: Uuid): ResumeContactDetailsView =
        ResumeContactDetailsView(null, null, null, null, null, null, null)

    override fun toString(): String = "ResumeContactDetailsQueryFake"
}
