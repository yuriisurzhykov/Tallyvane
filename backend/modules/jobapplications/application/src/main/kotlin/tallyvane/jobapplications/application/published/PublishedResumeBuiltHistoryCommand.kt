package tallyvane.jobapplications.application.published

import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.contract.command.ResumeBuiltHistoryCommand
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.platform.kernel.IdGenerator
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Writes "a résumé was built" into the history of the application for a vacancy. Does nothing when the account has no
 * application for it. Runs inside the caller's transaction and opens none of its own.
 */
public class PublishedResumeBuiltHistoryCommand(
    private val applications: JobApplicationRepository,
    private val ids: IdGenerator,
) : ResumeBuiltHistoryCommand {
    override fun recordResumeBuilt(account: Uuid, vacancyId: Uuid, at: Instant) {
        val application = applications.findByVacancy(account, vacancyId) ?: return
        applications.save(application.resumeBuilt(JobApplicationChange(at, ids.next())))
    }

    override fun toString(): String = "PublishedResumeBuiltHistoryCommand"
}
