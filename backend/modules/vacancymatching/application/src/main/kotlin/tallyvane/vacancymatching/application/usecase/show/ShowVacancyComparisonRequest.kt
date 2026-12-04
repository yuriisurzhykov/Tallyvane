package tallyvane.vacancymatching.application.usecase.show

import kotlin.uuid.Uuid

/**
 * Asks for the comparison screen of the vacancy [vacancyId] of [account].
 */
public class ShowVacancyComparisonRequest(public val account: Uuid, public val vacancyId: Uuid) {
    override fun toString(): String = "ShowVacancyComparisonRequest($vacancyId)"
}
