package tallyvane.nextstep.application.query

import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import tallyvane.vacancymatching.contract.query.VacancyComparisonQuery
import kotlin.uuid.Uuid

/**
 * An in-memory [VacancyComparisonQuery] that answers with the open-question summaries it was given for each account.
 * Next step reads only the summaries, so the single comparison is never answered.
 */
class VacancyComparisonQueryFake : VacancyComparisonQuery {
    private val kept = mutableMapOf<Uuid, List<VacancyComparisonSummaryView>>()

    /**
     * Keeps [summaries] as the comparisons with open questions of [account], replacing what was kept before.
     */
    fun keep(account: Uuid, summaries: List<VacancyComparisonSummaryView>) {
        kept[account] = summaries
    }

    override fun comparisonOf(account: Uuid, vacancyId: Uuid): VacancyComparisonView? = null

    override fun comparisonsWithOpenQuestionsOf(account: Uuid): List<VacancyComparisonSummaryView> =
        kept[account].orEmpty()

    override fun toString(): String = "VacancyComparisonQueryFake(${kept.size})"
}
