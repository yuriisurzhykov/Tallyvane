package tallyvane.resumecontacts.application.port.storage

import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import kotlin.uuid.Uuid

/**
 * Where the contact details of each account are kept, one set per account.
 *
 * Methods run inside the transaction of the use case or query that calls them and open none of their own.
 */
public interface ResumeContactDetailsRepository {
    /**
     * The contact details of [account], or null when it never saved any.
     */
    public fun find(account: Uuid): ResumeContactDetails?

    /**
     * Keeps [details] for their account, replacing what was kept before.
     */
    public fun save(details: ResumeContactDetails)

    /**
     * Forgets the contact details of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
