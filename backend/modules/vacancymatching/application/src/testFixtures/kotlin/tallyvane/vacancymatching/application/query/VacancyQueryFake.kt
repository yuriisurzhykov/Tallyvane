package tallyvane.vacancymatching.application.query

import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancies.contract.query.VacancyQuery
import kotlin.uuid.Uuid

/**
 * An in-memory [VacancyQuery] that answers with the vacancies it was given, each for the account it was kept for.
 */
class VacancyQueryFake : VacancyQuery {
    private val kept = linkedMapOf<Pair<Uuid, Uuid>, VacancyView>()

    /**
     * Keeps [vacancy] as a vacancy of [account].
     */
    fun keep(account: Uuid, vacancy: VacancyView) {
        kept[account to vacancy.id] = vacancy
    }

    /**
     * Forgets the vacancy [vacancyId] of [account], as a deleted vacancy is no longer answered.
     */
    fun forget(account: Uuid, vacancyId: Uuid) {
        kept.remove(account to vacancyId)
    }

    override fun vacancyOf(account: Uuid, vacancyId: Uuid): VacancyView? = kept[account to vacancyId]

    override fun vacanciesOf(account: Uuid): List<VacancyView> = kept.filterKeys { it.first == account }.values.toList()

    override fun toString(): String = "VacancyQueryFake(${kept.size})"
}
