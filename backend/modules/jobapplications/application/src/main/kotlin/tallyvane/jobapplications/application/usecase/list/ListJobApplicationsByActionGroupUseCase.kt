package tallyvane.jobapplications.application.usecase.list

import tallyvane.jobapplications.application.model.JobApplicationGroupView
import tallyvane.jobapplications.application.model.JobApplicationListView
import tallyvane.jobapplications.application.model.JobApplicationReading
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.grouping.JobApplicationActionGroup
import tallyvane.jobapplications.domain.grouping.JobApplicationGroupingPolicy
import tallyvane.jobapplications.domain.grouping.ShownJobApplication
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict

/**
 * Lists the applications of an account in three groups: what needs action, what waits for a reply, and what is closed.
 */
public interface ListJobApplicationsByActionGroupUseCase : UseCase {
    /**
     * The grouped list of the account's applications, reading in one transaction that writes nothing.
     */
    public suspend fun list(request: ListJobApplicationsByActionGroupRequest): ListJobApplicationsByActionGroupOutcome

    /**
     * Shows the first few applications of each group, and the total of each group. A missing or unreadable number
     * shows the default; a number above the maximum shows the maximum.
     */
    public class ListJobApplicationsByActionGroup(
        private val applications: JobApplicationRepository,
        private val transactions: TransactionRunner,
        private val clock: Clock,
        private val policy: SilentEmployerPolicy,
        private val grouping: JobApplicationGroupingPolicy,
    ) : ListJobApplicationsByActionGroupUseCase {
        override suspend fun list(
            request: ListJobApplicationsByActionGroupRequest,
        ): ListJobApplicationsByActionGroupOutcome =
            transactions.inTransaction<ListJobApplicationsByActionGroupOutcome> {
                val now = clock.now()
                val query = request.companyQuery?.trim()?.takeIf { it.isNotEmpty() }
                val shown = applications.ofAccount(request.account, query).map {
                    ShownJobApplication(it, it.shownStatus(now, policy))
                }
                val byGroup = grouping.ordered(shown).groupBy { grouping.groupOf(it.shownStatus) }
                val groups = JobApplicationActionGroup.entries.map { group ->
                    val members = byGroup[group].orEmpty()
                    val limit = (request.shownPerGroup[group] ?: DEFAULT_SHOWN).coerceIn(1, MAX_SHOWN)
                    JobApplicationGroupView(
                        group,
                        members.size,
                        members.take(limit).map { JobApplicationReading.of(it.application).summary(it.shownStatus) },
                    )
                }
                Verdict.Rollback(ListJobApplicationsByActionGroupOutcome.Listed(JobApplicationListView(groups)))
            }

        override fun toString(): String = "ListJobApplicationsByActionGroup"

        private companion object {
            const val DEFAULT_SHOWN = 5
            const val MAX_SHOWN = 200
        }
    }
}
