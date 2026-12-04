package tallyvane.resume.application.usecase.template

import kotlin.uuid.Uuid

/**
 * Asks for the resume of the vacancy [vacancyId] of [account] to take the template spelled [template]. The spelling is
 * what the person sent, so a spelling no template has is refused rather than read.
 */
public class ChooseResumeTemplateRequest(
    public val account: Uuid,
    public val vacancyId: Uuid,
    public val template: String,
) {
    override fun equals(other: Any?): Boolean = other is ChooseResumeTemplateRequest &&
        other.account == account &&
        other.vacancyId == vacancyId &&
        other.template == template

    override fun hashCode(): Int = listOf(account, vacancyId, template).hashCode()

    override fun toString(): String = "ChooseResumeTemplateRequest($vacancyId, $template)"
}
