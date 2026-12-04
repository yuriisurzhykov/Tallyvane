package tallyvane.jobapplications.application.usecase.status

import kotlin.uuid.Uuid

/**
 * A request to move one application of the account to the status spelled [status].
 */
public class ChangeJobApplicationStatusRequest(
    public val account: Uuid,
    public val applicationId: Uuid,
    public val status: String,
) {
    override fun toString(): String = "ChangeJobApplicationStatusRequest($applicationId)"
}
