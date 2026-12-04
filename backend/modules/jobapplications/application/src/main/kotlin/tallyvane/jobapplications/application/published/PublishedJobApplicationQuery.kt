package tallyvane.jobapplications.application.published

import tallyvane.jobapplications.application.model.JobApplicationReading
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.contract.model.JobApplicationView
import tallyvane.jobapplications.contract.query.JobApplicationQuery
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.Clock
import kotlin.uuid.Uuid

/**
 * The applications of an account, for the modules that prepare for an interview, plan the next step, or attach a
 * résumé. It reads inside the caller's transaction and opens none of its own.
 */
public class PublishedJobApplicationQuery(
    private val applications: JobApplicationRepository,
    private val clock: Clock,
    private val policy: SilentEmployerPolicy,
) : JobApplicationQuery {
    override fun applicationOfVacancy(account: Uuid, vacancyId: Uuid): JobApplicationView? =
        applications.findByVacancy(account, vacancyId)?.let { viewOf(it) }

    override fun find(account: Uuid, applicationId: Uuid): JobApplicationView? =
        applications.find(applicationId)?.takeIf { it.isOf(account) }?.let { viewOf(it) }

    override fun applicationsOf(account: Uuid): List<JobApplicationView> =
        applications.ofAccount(account, null).map { viewOf(it) }

    private fun viewOf(application: JobApplication): JobApplicationView {
        val now = clock.now()
        val shown = application.shownStatus(now, policy)
        val summary = JobApplicationReading.of(application).summary(shown)
        return JobApplicationView(
            id = summary.id,
            vacancyId = summary.vacancyId,
            company = summary.company,
            position = summary.position,
            status = application.status().key,
            shownStatus = shown.key,
            interviewAt = summary.interviewAt,
            interviewZone = summary.interviewZone,
            changedAt = summary.changedAt,
        )
    }

    override fun toString(): String = "PublishedJobApplicationQuery"
}
