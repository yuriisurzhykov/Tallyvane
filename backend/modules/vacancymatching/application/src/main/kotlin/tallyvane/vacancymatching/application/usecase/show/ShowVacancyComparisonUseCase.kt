package tallyvane.vacancymatching.application.usecase.show

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancymatching.application.flow.ComparisonScreenFlow
import tallyvane.vacancymatching.application.flow.ComparisonSources

/**
 * Shows a person the comparison screen of a vacancy.
 */
public interface ShowVacancyComparisonUseCase : UseCase {
    /**
     * The comparison screen of the vacancy, or the reason there is none. Nothing is written and no model is asked.
     */
    public suspend fun show(request: ShowVacancyComparisonRequest): ShowVacancyComparisonOutcome

    /**
     * Reads the vacancy, the stored comparison and the experience in one read-only transaction and assembles the screen
     * from them. A vacancy of another account is unknown, and so is its comparison.
     */
    public class ShowVacancyComparison(
        private val sources: ComparisonSources,
        private val transactions: TransactionRunner,
    ) : ShowVacancyComparisonUseCase {
        private val screen = ComparisonScreenFlow()

        override suspend fun show(request: ShowVacancyComparisonRequest): ShowVacancyComparisonOutcome =
            transactions.inTransaction { Verdict.Rollback(outcomeOf(request)) }

        private fun outcomeOf(request: ShowVacancyComparisonRequest): ShowVacancyComparisonOutcome {
            val vacancy = sources.vacancies.vacancyOf(request.account, request.vacancyId)
            val comparison = sources.comparisons.find(request.account, request.vacancyId)
            return when {
                vacancy == null -> ShowVacancyComparisonOutcome.Failed.UnknownVacancy()
                comparison == null -> ShowVacancyComparisonOutcome.Failed.NotComparedYet()
                else -> ShowVacancyComparisonOutcome.Shown(
                    screen.assemble(vacancy, comparison, sources.experience.experienceOf(request.account)),
                )
            }
        }

        override fun toString(): String = "ShowVacancyComparison"
    }
}
