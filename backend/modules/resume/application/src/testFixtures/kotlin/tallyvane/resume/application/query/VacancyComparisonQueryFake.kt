package tallyvane.resume.application.query

import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import tallyvane.vacancymatching.contract.query.VacancyComparisonQuery
import kotlin.uuid.Uuid

/**
 * An in-memory [VacancyComparisonQuery] that answers with the comparisons it was given, each for the account it was
 * kept for. The list of open comparisons is not read by the resume use cases, so it answers nothing.
 */
class VacancyComparisonQueryFake : VacancyComparisonQuery {
    private val kept = linkedMapOf<Pair<Uuid, Uuid>, VacancyComparisonView>()

    /**
     * Keeps [comparison] as the comparison of [account] for its vacancy, replacing what was kept before.
     */
    fun keep(account: Uuid, comparison: VacancyComparisonView) {
        kept[account to comparison.vacancyId] = comparison
    }

    /**
     * Forgets the comparison of [account] for [vacancyId], as if it was never made.
     */
    fun forget(account: Uuid, vacancyId: Uuid) {
        kept.remove(account to vacancyId)
    }

    override fun comparisonOf(account: Uuid, vacancyId: Uuid): VacancyComparisonView? = kept[account to vacancyId]

    override fun comparisonsWithOpenQuestionsOf(account: Uuid): List<VacancyComparisonSummaryView> = emptyList()

    override fun toString(): String = "VacancyComparisonQueryFake(${kept.size})"
}
