package tallyvane.jobpreferences.application.usecase.save

import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict

/**
 * Replaces a person's job preferences, or refuses them with what is wrong with them.
 */
public interface SaveJobSearchPreferencesUseCase : UseCase {
    public suspend fun save(request: SaveJobSearchPreferencesRequest): SaveJobSearchPreferencesOutcome

    /**
     * Checks and keeps the preferences in one transaction. A refusal rolls it back, so nothing is written for it.
     */
    public class SaveJobSearchPreferences(
        private val preferences: JobSearchPreferencesRepository,
        private val transactions: TransactionRunner,
    ) : SaveJobSearchPreferencesUseCase {
        override suspend fun save(request: SaveJobSearchPreferencesRequest): SaveJobSearchPreferencesOutcome =
            transactions.inTransaction {
                val made = JobSearchPreferences.of(request.account, request.salaryFromCents, request.lists)
                val violations = made.violations()
                if (violations.isEmpty()) {
                    preferences.save(made)
                    Verdict.Commit(SaveJobSearchPreferencesOutcome.Saved(made))
                } else {
                    Verdict.Rollback(SaveJobSearchPreferencesOutcome.Failed.InvalidFields(violations))
                }
            }

        override fun toString(): String = "SaveJobSearchPreferences"
    }
}
