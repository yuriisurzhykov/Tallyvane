package tallyvane.jobapplications.application.usecase.company

import kotlin.uuid.Uuid

/**
 * A request to set the company the person types for one application of the account. A blank [company] removes the
 * company the person typed, so the company of the vacancy shows again.
 */
public class ChangeJobApplicationCompanyRequest(
    public val account: Uuid,
    public val applicationId: Uuid,
    public val company: String,
) {
    override fun toString(): String = "ChangeJobApplicationCompanyRequest($applicationId)"
}
