package tallyvane.jobapplications.application.model

import tallyvane.jobapplications.domain.history.JobApplicationHistoryRecord
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.JobInterviewAppointment
import kotlin.time.Instant

/**
 * Reads one application through its [JobApplication.Record] and turns what it tells into the views the application
 * layer hands out. It is built per call and kept by nobody.
 */
internal class JobApplicationReading private constructor() : JobApplication.Record {
    private var identity: JobApplicationIdentity? = null
    private var company: String? = null
    private var position: String? = null
    private var enteredCompany: String? = null
    private var status: JobApplicationStatus = JobApplicationStatus.NotSent
    private var statusChangedAt: Instant? = null
    private var interview: JobInterviewAppointment? = null
    private var hasResume: Boolean = false
    private val lines = mutableListOf<JobApplicationHistoryRecord>()

    /**
     * The summary of the application as it shows [shownStatus].
     */
    fun summary(shownStatus: JobApplicationStatus): JobApplicationSummaryView {
        val known = checkNotNull(identity) { "An application always tells its own row" }
        return JobApplicationSummaryView(
            id = known.id,
            vacancyId = known.vacancyId,
            company = enteredCompany ?: company,
            position = position,
            status = shownStatus,
            interviewAt = interview?.at,
            interviewZone = interview?.zone?.id,
            hasResume = hasResume,
            changedAt = checkNotNull(statusChangedAt) { "An application always tells when it changed" },
        )
    }

    /**
     * The history lines, newest first.
     */
    fun historyNewestFirst(): List<JobApplicationHistoryView> = lines.reversed().map {
        JobApplicationHistoryView(it.kind, it.status, it.at, it.interview?.at, it.interview?.zone?.id)
    }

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
        this.identity = identity
        this.company = company
        this.position = position
        this.enteredCompany = enteredCompany
        this.status = status
        this.statusChangedAt = statusChangedAt
        this.interview = interview
        this.hasResume = hasResume
    }

    override fun history(record: JobApplicationHistoryRecord) {
        lines += record
    }

    override fun toString(): String = "JobApplicationReading"

    internal companion object {
        /**
         * Reads [application] once, with every fact it holds.
         */
        fun of(application: JobApplication): JobApplicationReading {
            val reading = JobApplicationReading()
            application.writeTo(reading)
            return reading
        }
    }
}
