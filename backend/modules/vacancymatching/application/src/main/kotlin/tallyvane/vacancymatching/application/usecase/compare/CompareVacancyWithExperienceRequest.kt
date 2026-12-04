package tallyvane.vacancymatching.application.usecase.compare

import kotlin.uuid.Uuid

/**
 * Asks for the vacancy [vacancyId] of [account] to be compared with the work experience of that account.
 */
public class CompareVacancyWithExperienceRequest(public val account: Uuid, public val vacancyId: Uuid) {
    override fun toString(): String = "CompareVacancyWithExperienceRequest($vacancyId)"
}
