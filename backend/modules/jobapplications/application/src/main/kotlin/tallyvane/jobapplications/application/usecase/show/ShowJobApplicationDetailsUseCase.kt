package tallyvane.jobapplications.application.usecase.show

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict

/**
 * Shows one application of the account with its history, newest line first.
 */
public interface ShowJobApplicationDetailsUseCase : UseCase {
    /**
     * The application of the account, or the refusal that it is not there.
     */
    public suspend fun show(request: ShowJobApplicationDetailsRequest): ShowJobApplicationDetailsOutcome

    /**
     * Reads the application in one transaction that writes nothing, and shows the status it has at the time of the
     * read.
     */
    public class ShowJobApplicationDetails(
        private val applications: JobApplicationRepository,
        private val transactions: TransactionRunner,
        private val clock: Clock,
        private val policy: SilentEmployerPolicy,
    ) : ShowJobApplicationDetailsUseCase {
        override suspend fun show(request: ShowJobApplicationDetailsRequest): ShowJobApplicationDetailsOutcome =
            transactions.inTransaction<ShowJobApplicationDetailsOutcome> {
                val application = applications.find(request.applicationId)?.takeIf { it.isOf(request.account) }
                if (application == null) {
                    Verdict.Rollback(ShowJobApplicationDetailsOutcome.Failed.UnknownApplication())
                } else {
                    val shown = application.shownStatus(clock.now(), policy)
                    Verdict.Rollback(
                        ShowJobApplicationDetailsOutcome.Shown(JobApplicationDetailsView.of(application, shown)),
                    )
                }
            }

        override fun toString(): String = "ShowJobApplicationDetails"
    }
}
