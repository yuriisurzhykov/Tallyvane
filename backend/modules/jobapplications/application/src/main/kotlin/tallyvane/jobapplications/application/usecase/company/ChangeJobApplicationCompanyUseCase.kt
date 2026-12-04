package tallyvane.jobapplications.application.usecase.company

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict

/**
 * Sets the company the person types for an application. The company the vacancy names is never overwritten, and the
 * status and the history do not change.
 */
public interface ChangeJobApplicationCompanyUseCase : UseCase {
    /**
     * Sets or removes the typed company of the account's application, or refuses it with its reason.
     */
    public suspend fun change(request: ChangeJobApplicationCompanyRequest): ChangeJobApplicationCompanyOutcome

    /**
     * Trims the name and keeps it in one transaction. A name longer than [MAX_LENGTH] characters is refused.
     */
    public class ChangeJobApplicationCompany(
        private val applications: JobApplicationRepository,
        private val transactions: TransactionRunner,
        private val clock: Clock,
        private val policy: SilentEmployerPolicy,
    ) : ChangeJobApplicationCompanyUseCase {
        override suspend fun change(request: ChangeJobApplicationCompanyRequest): ChangeJobApplicationCompanyOutcome =
            transactions.inTransaction<ChangeJobApplicationCompanyOutcome> {
                val current = applications.find(request.applicationId)?.takeIf { it.isOf(request.account) }
                val typed = request.company.trim().takeIf { it.isNotEmpty() }
                when {
                    current == null -> Verdict.Rollback(ChangeJobApplicationCompanyOutcome.Failed.UnknownApplication())
                    typed != null && typed.length > MAX_LENGTH ->
                        Verdict.Rollback(ChangeJobApplicationCompanyOutcome.Failed.TooLongCompanyName())
                    else -> {
                        val now = clock.now()
                        val next = current.companyEntered(typed)
                        val answer = ChangeJobApplicationCompanyOutcome.Changed(
                            JobApplicationDetailsView.of(next, next.shownStatus(now, policy)),
                        )
                        if (next == current) {
                            Verdict.Rollback(answer)
                        } else {
                            applications.save(next)
                            Verdict.Commit(answer)
                        }
                    }
                }
            }

        override fun toString(): String = "ChangeJobApplicationCompany"

        private companion object {
            const val MAX_LENGTH = 200
        }
    }
}
