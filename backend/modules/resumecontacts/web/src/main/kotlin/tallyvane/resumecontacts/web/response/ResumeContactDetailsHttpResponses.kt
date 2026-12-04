package tallyvane.resumecontacts.web.response

import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

/**
 * Turns contact details into the body the routes answer with, by reading them through [ResumeContactDetails.writeTo].
 */
internal class ResumeContactDetailsHttpResponses {
    fun of(details: ResumeContactDetails): ResumeContactDetailsHttpResponse {
        val reading = Reading()
        details.writeTo(reading)
        val fields = checkNotNull(reading.fields)
        return ResumeContactDetailsHttpResponse(
            name = fields.name,
            email = fields.email,
            phone = fields.phone,
            city = fields.city,
            address = fields.address,
            github = fields.github,
            linkedin = fields.linkedin,
        )
    }

    override fun toString(): String = "ResumeContactDetailsHttpResponses"

    /**
     * Gathers what [ResumeContactDetails.writeTo] tells, for one response.
     */
    private class Reading : ResumeContactDetails.Record {
        var fields: ResumeContactFields? = null

        override fun details(account: Uuid, fields: ResumeContactFields) {
            this.fields = fields
        }

        override fun toString(): String = "Reading"
    }
}
