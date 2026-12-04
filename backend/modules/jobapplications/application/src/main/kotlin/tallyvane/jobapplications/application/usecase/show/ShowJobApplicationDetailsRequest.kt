package tallyvane.jobapplications.application.usecase.show

import kotlin.uuid.Uuid

/**
 * A request for one application of the account, with its history.
 */
public class ShowJobApplicationDetailsRequest(public val account: Uuid, public val applicationId: Uuid) {
    override fun toString(): String = "ShowJobApplicationDetailsRequest($applicationId)"
}
