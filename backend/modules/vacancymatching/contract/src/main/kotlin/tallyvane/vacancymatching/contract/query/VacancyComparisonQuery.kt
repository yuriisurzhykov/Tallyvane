package tallyvane.vacancymatching.contract.query

import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import kotlin.uuid.Uuid

/**
 * The comparisons of a vacancy with the experience of an account, for the modules that prepare an interview, plan the
 * next step, or build a résumé. Each method reads inside the caller's transaction and opens none of its own.
 */
public interface VacancyComparisonQuery {
    /**
     * The comparison of [account] for [vacancyId], or null when there is none or it is not theirs.
     */
    public fun comparisonOf(account: Uuid, vacancyId: Uuid): VacancyComparisonView?

    /**
     * Every comparison of [account] that still has an open required requirement.
     */
    public fun comparisonsWithOpenQuestionsOf(account: Uuid): List<VacancyComparisonSummaryView>
}
