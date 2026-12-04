package tallyvane.resume.application.usecase.show

import kotlin.uuid.Uuid

/**
 * Asks for the resume of the vacancy [vacancyId] of [account] as it stands.
 */
public class ShowResumeForVacancyRequest(public val account: Uuid, public val vacancyId: Uuid) {
    override fun equals(other: Any?): Boolean = other is ShowResumeForVacancyRequest &&
        other.account == account &&
        other.vacancyId == vacancyId

    override fun hashCode(): Int = listOf(account, vacancyId).hashCode()

    override fun toString(): String = "ShowResumeForVacancyRequest($vacancyId)"
}
