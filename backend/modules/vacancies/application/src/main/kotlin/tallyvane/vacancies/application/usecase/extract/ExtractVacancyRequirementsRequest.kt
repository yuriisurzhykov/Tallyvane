package tallyvane.vacancies.application.usecase.extract

import kotlin.uuid.Uuid

/**
 * Asks for the requirements of the vacancy [vacancyId] of [account] to be read, if they were not read already.
 */
public class ExtractVacancyRequirementsRequest(public val account: Uuid, public val vacancyId: Uuid) {
    override fun toString(): String = "ExtractVacancyRequirementsRequest($vacancyId)"
}
