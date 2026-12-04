package tallyvane.resumecontacts.application.published

import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.contract.model.ResumeContactDetailsView
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

/**
 * The contact details of an account, for the module that builds a résumé header. It reads inside the caller's
 * transaction and opens none of its own.
 */
public class PublishedResumeContactDetailsQuery(private val details: ResumeContactDetailsRepository) :
    ResumeContactDetailsQuery {
    override fun contactDetailsOf(account: Uuid): ResumeContactDetailsView {
        val kept = details.find(account)
            ?: ResumeContactDetails.of(
                account,
                ResumeContactFields(null, null, null, null, null, null, null),
            )
        val telling = Telling()
        kept.writeTo(telling)
        val fields = telling.told.single()
        return ResumeContactDetailsView(
            name = fields.name,
            email = fields.email,
            phone = fields.phone,
            city = fields.city,
            address = fields.address,
            github = fields.github,
            linkedin = fields.linkedin,
        )
    }

    override fun toString(): String = "PublishedResumeContactDetailsQuery"

    /**
     * Gathers the fields that [ResumeContactDetails.writeTo] tells, so that the view can be built from them.
     */
    private class Telling : ResumeContactDetails.Record {
        val told = mutableListOf<ResumeContactFields>()

        override fun details(account: Uuid, fields: ResumeContactFields) {
            told += fields
        }

        override fun toString(): String = "Telling"
    }
}
