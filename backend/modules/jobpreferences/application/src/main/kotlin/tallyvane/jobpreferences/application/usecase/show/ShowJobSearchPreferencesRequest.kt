package tallyvane.jobpreferences.application.usecase.show

import kotlin.uuid.Uuid

/**
 * Asks for the job preferences of [account], the signed-in person asking.
 */
public class ShowJobSearchPreferencesRequest(public val account: Uuid) {
    override fun toString(): String = "ShowJobSearchPreferencesRequest($account)"
}
