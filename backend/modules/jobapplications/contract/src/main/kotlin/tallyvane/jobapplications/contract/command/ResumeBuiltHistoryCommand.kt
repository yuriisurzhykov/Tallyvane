package tallyvane.jobapplications.contract.command

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Lets `resume` write into the history of an application that a résumé was built for it. Runs inside the caller's
 * transaction and does nothing when the account has no application for the vacancy.
 */
public interface ResumeBuiltHistoryCommand {
    /**
     * Records that a résumé was built for the vacancy of [account] at [at].
     */
    public fun recordResumeBuilt(account: Uuid, vacancyId: Uuid, at: Instant)
}
