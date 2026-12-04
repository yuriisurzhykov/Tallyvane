package tallyvane.vacancies.application.usecase.show

import kotlin.uuid.Uuid

/**
 * Asks for the vacancy [vacancyId] of [account], with the requirements read from it.
 */
public class ShowVacancyWithRequirementsRequest(public val account: Uuid, public val vacancyId: Uuid) {
    override fun toString(): String = "ShowVacancyWithRequirementsRequest($vacancyId)"
}
