package tallyvane.jobapplications.application

import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.history.JobApplicationHistoryRecord
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.JobInterviewAppointment
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A [JobApplicationRepository] held in memory, for the tests of the use cases and of the routes over them.
 */
class JobApplicationRepositoryFake : JobApplicationRepository {
    private val kept = linkedMapOf<Uuid, JobApplication>()

    override fun find(id: Uuid): JobApplication? = kept[id]

    override fun findByVacancy(account: Uuid, vacancyId: Uuid): JobApplication? =
        kept.values.firstOrNull { it.isOf(account) && it.vacancyId() == vacancyId }

    override fun ofAccount(account: Uuid, companyQuery: String?): List<JobApplication> = kept.values.filter {
        it.isOf(account) && (companyQuery == null || companyOf(it).contains(companyQuery, ignoreCase = true))
    }

    override fun save(application: JobApplication) {
        kept[application.id()] = application
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
    }

    private fun companyOf(application: JobApplication): String =
        Company().also { application.writeTo(it) }.value.orEmpty()

    override fun toString(): String = "JobApplicationRepositoryFake(${kept.size})"

    /**
     * Reads the company an application shows, which is the typed one when there is one.
     */
    private class Company : JobApplication.Record {
        var value: String? = null

        override fun application(
            identity: JobApplicationIdentity,
            company: String?,
            position: String?,
            enteredCompany: String?,
            status: JobApplicationStatus,
            statusChangedAt: Instant,
            interview: JobInterviewAppointment?,
            hasResume: Boolean,
        ) {
            value = enteredCompany ?: company
        }

        override fun history(record: JobApplicationHistoryRecord) {
            // The company does not depend on the history.
        }
    }
}
