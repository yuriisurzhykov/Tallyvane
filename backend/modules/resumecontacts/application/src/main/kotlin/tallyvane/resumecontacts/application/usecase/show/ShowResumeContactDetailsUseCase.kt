package tallyvane.resumecontacts.application.usecase.show

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields

/**
 * Shows a person their own contact details for the header of their résumé.
 */
public interface ShowResumeContactDetailsUseCase : UseCase {
    public suspend fun show(request: ShowResumeContactDetailsRequest): ShowResumeContactDetailsOutcome

    /**
     * Reads the details of the requesting account in one transaction, which commits what it read.
     */
    public class ShowResumeContactDetails(
        private val details: ResumeContactDetailsRepository,
        private val transactions: TransactionRunner,
    ) : ShowResumeContactDetailsUseCase {
        override suspend fun show(request: ShowResumeContactDetailsRequest): ShowResumeContactDetailsOutcome =
            transactions.inTransaction {
                val kept = details.find(request.account)
                    ?: ResumeContactDetails.of(
                        request.account,
                        ResumeContactFields(null, null, null, null, null, null, null),
                    )
                Verdict.Commit(ShowResumeContactDetailsOutcome.Shown(kept))
            }

        override fun toString(): String = "ShowResumeContactDetails"
    }
}
