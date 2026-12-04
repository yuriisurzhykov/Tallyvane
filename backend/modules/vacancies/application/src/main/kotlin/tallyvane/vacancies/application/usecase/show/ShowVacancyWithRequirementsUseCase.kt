package tallyvane.vacancies.application.usecase.show

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancies.application.model.VacancyWithRequirementsView
import tallyvane.vacancies.application.port.storage.VacancyRepository

/**
 * Shows one saved vacancy, with the requirements read from it so far.
 */
public interface ShowVacancyWithRequirementsUseCase : UseCase {
    /**
     * The vacancy of the account, or the refusal that it is not there.
     */
    public suspend fun show(request: ShowVacancyWithRequirementsRequest): ShowVacancyWithRequirementsOutcome

    /**
     * Reads the vacancy in one transaction that writes nothing.
     */
    public class ShowVacancyWithRequirements(
        private val vacancies: VacancyRepository,
        private val transactions: TransactionRunner,
    ) : ShowVacancyWithRequirementsUseCase {
        override suspend fun show(request: ShowVacancyWithRequirementsRequest): ShowVacancyWithRequirementsOutcome =
            transactions.inTransaction<ShowVacancyWithRequirementsOutcome> {
                val vacancy = vacancies.find(request.vacancyId)?.takeIf { it.isOf(request.account) }
                if (vacancy == null) {
                    Verdict.Rollback(ShowVacancyWithRequirementsOutcome.Failed.UnknownVacancy())
                } else {
                    Verdict.Rollback(ShowVacancyWithRequirementsOutcome.Shown(VacancyWithRequirementsView.of(vacancy)))
                }
            }

        override fun toString(): String = "ShowVacancyWithRequirements"
    }
}
