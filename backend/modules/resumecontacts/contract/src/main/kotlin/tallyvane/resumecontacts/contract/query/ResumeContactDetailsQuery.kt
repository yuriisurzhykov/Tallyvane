package tallyvane.resumecontacts.contract.query

import tallyvane.resumecontacts.contract.model.ResumeContactDetailsView
import kotlin.uuid.Uuid

/**
 * What a neighbouring module asks of `resumecontacts` about an account: the contact details for a résumé header.
 *
 * Called inside the transaction of the caller, so it opens no transaction of its own.
 */
public interface ResumeContactDetailsQuery {
    /**
     * The contact details of [account]; a field is null where the account left it empty or never saved it.
     */
    public fun contactDetailsOf(account: Uuid): ResumeContactDetailsView
}
