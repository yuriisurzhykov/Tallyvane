package tallyvane.resumecontacts.application.usecase.save

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails

/**
 * Replaces a person's contact details, or refuses them with what is wrong with them.
 */
public interface SaveResumeContactDetailsUseCase : UseCase {
    public suspend fun save(request: SaveResumeContactDetailsRequest): SaveResumeContactDetailsOutcome

    /**
     * Checks the details first, and only a valid set opens a transaction and keeps the details in it. A refusal
     * opens no transaction, so nothing is written for it.
     */
    public class SaveResumeContactDetails(
        private val details: ResumeContactDetailsRepository,
        private val transactions: TransactionRunner,
    ) : SaveResumeContactDetailsUseCase {
        override suspend fun save(request: SaveResumeContactDetailsRequest): SaveResumeContactDetailsOutcome {
            val made = ResumeContactDetails.of(request.account, request.fields)
            val violations = made.violations()
            if (violations.isNotEmpty()) {
                return SaveResumeContactDetailsOutcome.Failed.InvalidFields(violations)
            }
            return transactions.inTransaction {
                details.save(made)
                Verdict.Commit(SaveResumeContactDetailsOutcome.Saved(made))
            }
        }

        override fun toString(): String = "SaveResumeContactDetails"
    }
}
