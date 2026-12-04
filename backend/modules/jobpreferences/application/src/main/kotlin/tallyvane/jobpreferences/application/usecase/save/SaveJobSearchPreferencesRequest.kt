package tallyvane.jobpreferences.application.usecase.save

import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import kotlin.uuid.Uuid

/**
 * Asks for the job preferences of [account] to be replaced by the given salary, regions and positions.
 */
public class SaveJobSearchPreferencesRequest(
    public val account: Uuid,
    public val salaryFromCents: Long?,
    public val lists: JobSearchPreferenceLists,
) {
    override fun toString(): String = "SaveJobSearchPreferencesRequest($account)"
}
