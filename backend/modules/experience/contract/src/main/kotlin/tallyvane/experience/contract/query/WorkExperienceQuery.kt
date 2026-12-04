package tallyvane.experience.contract.query

import tallyvane.experience.contract.model.WorkExperienceView
import kotlin.uuid.Uuid

/**
 * What a neighbouring module asks of `experience` about an account: the work the person has told of.
 *
 * Called inside the transaction of the caller, so it opens no transaction of its own.
 */
public interface WorkExperienceQuery {
    /**
     * Everything kept about the work of [account]; empty where the account has told nothing.
     */
    public fun experienceOf(account: Uuid): WorkExperienceView

    /**
     * The number that grows with every change to the experience of [account].
     */
    public fun revisionOf(account: Uuid): Long
}
