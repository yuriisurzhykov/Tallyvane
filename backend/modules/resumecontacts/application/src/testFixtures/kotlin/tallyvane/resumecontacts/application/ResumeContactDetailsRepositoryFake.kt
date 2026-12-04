package tallyvane.resumecontacts.application

import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

/**
 * An in-memory repository for the tests of the use cases, keeping one set of contact details per account.
 */
class ResumeContactDetailsRepositoryFake : ResumeContactDetailsRepository {
    private val kept = linkedMapOf<Uuid, ResumeContactDetails>()

    override fun find(account: Uuid): ResumeContactDetails? = kept[account]

    override fun save(details: ResumeContactDetails) {
        val capture = AccountCapture()
        details.writeTo(capture)
        kept[checkNotNull(capture.account)] = details
    }

    override fun eraseOf(account: Uuid) {
        kept.remove(account)
    }

    override fun toString(): String = "ResumeContactDetailsRepositoryFake(${kept.size})"

    /**
     * Learns the account of a set of details, since the port's [save] is not told it.
     */
    private class AccountCapture : ResumeContactDetails.Record {
        var account: Uuid? = null

        override fun details(account: Uuid, fields: ResumeContactFields) {
            this.account = account
        }

        override fun toString(): String = "AccountCapture"
    }
}
