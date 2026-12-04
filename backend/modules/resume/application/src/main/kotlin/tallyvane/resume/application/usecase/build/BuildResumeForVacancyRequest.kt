package tallyvane.resume.application.usecase.build

import kotlin.uuid.Uuid

/**
 * Asks for the resume of the vacancy [vacancyId] of [account] to be built from the person's experience.
 */
public class BuildResumeForVacancyRequest(public val account: Uuid, public val vacancyId: Uuid) {
    override fun equals(other: Any?): Boolean = other is BuildResumeForVacancyRequest &&
        other.account == account &&
        other.vacancyId == vacancyId

    override fun hashCode(): Int = listOf(account, vacancyId).hashCode()

    override fun toString(): String = "BuildResumeForVacancyRequest($vacancyId)"
}
