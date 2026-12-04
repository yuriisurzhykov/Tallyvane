package tallyvane.jobpreferences.application.usecase.show

import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict

/**
 * Shows a person their own job preferences. They are only shown: nothing here picks a vacancy.
 */
public interface ShowJobSearchPreferencesUseCase : UseCase {
    public suspend fun show(request: ShowJobSearchPreferencesRequest): ShowJobSearchPreferencesOutcome

    /**
     * Reads the preferences of the requesting account in a transaction that only reads, so nothing is committed.
     */
    public class ShowJobSearchPreferences(
        private val preferences: JobSearchPreferencesRepository,
        private val transactions: TransactionRunner,
    ) : ShowJobSearchPreferencesUseCase {
        override suspend fun show(request: ShowJobSearchPreferencesRequest): ShowJobSearchPreferencesOutcome =
            transactions.inTransaction {
                val kept = preferences.find(request.account) ?: JobSearchPreferences.of(
                    request.account,
                    null,
                    JobSearchPreferenceLists(emptyList(), emptyList()),
                )
                Verdict.Rollback(ShowJobSearchPreferencesOutcome.Shown(kept))
            }

        override fun toString(): String = "ShowJobSearchPreferences"
    }
}
