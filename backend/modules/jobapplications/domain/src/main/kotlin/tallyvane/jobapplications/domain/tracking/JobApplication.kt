package tallyvane.jobapplications.domain.tracking

import tallyvane.jobapplications.domain.history.JobApplicationHistoryKind
import tallyvane.jobapplications.domain.history.JobApplicationHistoryRecord
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The application a person has for one saved vacancy: the company and position the vacancy names, the company the
 * person typed, the status it holds, the interview set for it, whether a résumé was built for it, and the history of
 * every change. Nothing outside this class reads its fields; state leaves through [writeTo].
 *
 * A change returns a new application and leaves this one as it was. The history only grows.
 */
@Suppress("LongParameterList", "TooManyFunctions") // An application is these facts; each change is one of its acts.
public class JobApplication private constructor(
    private val identity: JobApplicationIdentity,
    private val company: String?,
    private val position: String?,
    private val enteredCompany: String?,
    private val status: JobApplicationStatus,
    private val statusChangedAt: Instant,
    private val interview: JobInterviewAppointment?,
    private val hasResume: Boolean,
    private val history: List<JobApplicationHistoryRecord>,
) {
    /**
     * The identifier of this application.
     */
    public fun id(): Uuid = identity.id

    /**
     * Whether this application belongs to [account].
     */
    public fun isOf(account: Uuid): Boolean = identity.account == account

    /**
     * The vacancy this application answers.
     */
    public fun vacancyId(): Uuid = identity.vacancyId

    /**
     * The status as stored, which is the one the person set, not the one they see when a sent application is silent.
     */
    public fun status(): JobApplicationStatus = status

    /**
     * When the status last changed. The company, the position, the interview and the résumé do not move it.
     */
    public fun changedAt(): Instant = statusChangedAt

    /**
     * This application with the company and the position the vacancy names. A company the person typed stays as it is.
     */
    public fun employerKnown(company: String?, position: String?): JobApplication = JobApplication(
        identity,
        company,
        position,
        enteredCompany,
        status,
        statusChangedAt,
        interview,
        hasResume,
        history,
    )

    /**
     * This application with the company the person typed, or with none when [company] is null. Nothing is recorded in
     * the history, and the status does not move.
     */
    public fun companyEntered(company: String?): JobApplication = JobApplication(
        identity,
        this.company,
        position,
        company,
        status,
        statusChangedAt,
        interview,
        hasResume,
        history,
    )

    /**
     * This application moved to [status] at the time of [change]. The same status returns this application unchanged.
     * Rejection takes the interview away, because an interview for a rejected application is no longer to be kept.
     */
    public fun movedTo(status: JobApplicationStatus, change: JobApplicationChange): JobApplication {
        if (status == this.status) return this
        val kept = if (status == JobApplicationStatus.Rejected) null else interview
        return withStatus(status, change, kept)
    }

    /**
     * This sent application starts its two weeks again at the time of [change], because a person sent it again while
     * the employer was silent. Any other application is returned unchanged.
     */
    public fun waitingRestarted(change: JobApplicationChange): JobApplication =
        if (status == JobApplicationStatus.Sent) withStatus(JobApplicationStatus.Sent, change, interview) else this

    /**
     * Whether this application left "not sent" for a sent state, given the status it [previous]ly held. A rejected
     * application that goes back into a sent state counts the same way, so the copy of the résumé is frozen again.
     */
    public fun leftNotSentBy(previous: JobApplicationStatus): Boolean =
        (previous == JobApplicationStatus.NotSent || previous == JobApplicationStatus.Rejected) &&
            status in SENT_STATES

    /**
     * Whether this application went back to "not sent" from [previous], which is any status but "not sent" itself.
     */
    public fun returnedToNotSentFrom(previous: JobApplicationStatus): Boolean =
        status == JobApplicationStatus.NotSent && previous != JobApplicationStatus.NotSent

    /**
     * This application with [appointment] as its interview. The same appointment returns this application unchanged.
     * The status does not move.
     */
    public fun interviewScheduled(appointment: JobInterviewAppointment, change: JobApplicationChange): JobApplication {
        if (appointment == interview) return this
        val record = historyRecord(JobApplicationHistoryKind.InterviewScheduled, null, change, appointment)
        return JobApplication(
            identity,
            company,
            position,
            enteredCompany,
            status,
            statusChangedAt,
            appointment,
            hasResume,
            history + record,
        )
    }

    /**
     * This application with a résumé built for it at the time of [change]. The flag is never cleared again.
     */
    public fun resumeBuilt(change: JobApplicationChange): JobApplication = JobApplication(
        identity,
        company,
        position,
        enteredCompany,
        status,
        statusChangedAt,
        interview,
        true,
        history + historyRecord(JobApplicationHistoryKind.ResumeBuilt, null, change, null),
    )

    /**
     * The status a person sees at [now]: a sent application that has waited long enough shows as silent.
     */
    public fun shownStatus(now: Instant, policy: SilentEmployerPolicy): JobApplicationStatus =
        if (policy.isSilent(status, statusChangedAt, now)) JobApplicationStatus.Silent else status

    /**
     * Tells [record] everything this application holds: its own row, and each history line in the order it was kept.
     */
    public fun writeTo(record: Record) {
        record.application(
            identity,
            company,
            position,
            enteredCompany,
            status,
            statusChangedAt,
            interview,
            hasResume,
        )
        history.forEach { record.history(it) }
    }

    override fun equals(other: Any?): Boolean = other is JobApplication &&
        other.identity == identity &&
        other.company == company &&
        other.position == position &&
        other.enteredCompany == enteredCompany &&
        other.status == status &&
        other.statusChangedAt == statusChangedAt &&
        other.interview == interview &&
        other.hasResume == hasResume &&
        other.history == history

    override fun hashCode(): Int = listOf(
        identity,
        company,
        position,
        enteredCompany,
        status,
        statusChangedAt,
        interview,
        hasResume,
        history,
    ).hashCode()

    override fun toString(): String = "JobApplication(${identity.id})"

    private fun withStatus(
        next: JobApplicationStatus,
        change: JobApplicationChange,
        kept: JobInterviewAppointment?,
    ): JobApplication = JobApplication(
        identity,
        company,
        position,
        enteredCompany,
        next,
        change.at,
        kept,
        hasResume,
        history + historyRecord(JobApplicationHistoryKind.StatusChanged, next, change, null),
    )

    private fun historyRecord(
        kind: JobApplicationHistoryKind,
        recordStatus: JobApplicationStatus?,
        change: JobApplicationChange,
        appointment: JobInterviewAppointment?,
    ): JobApplicationHistoryRecord =
        JobApplicationHistoryRecord(change.recordId, kind, recordStatus, change.at, appointment)

    /**
     * Receives what [JobApplication.writeTo] tells: one call for the application row, one for each history line.
     */
    public interface Record {
        @Suppress("LongParameterList") // An application row is these facts, and storage keeps each of them.
        public fun application(
            identity: JobApplicationIdentity,
            company: String?,
            position: String?,
            enteredCompany: String?,
            status: JobApplicationStatus,
            statusChangedAt: Instant,
            interview: JobInterviewAppointment?,
            hasResume: Boolean,
        )

        public fun history(record: JobApplicationHistoryRecord)
    }

    public companion object {
        private val SENT_STATES = listOf(
            JobApplicationStatus.Sent,
            JobApplicationStatus.Interview,
            JobApplicationStatus.Offer,
            JobApplicationStatus.Silent,
        )

        /**
         * A vacancy a person just saved: not sent, with no company and no position, and one history line that it was
         * added.
         */
        public fun opened(identity: JobApplicationIdentity, change: JobApplicationChange): JobApplication =
            JobApplication(
                identity,
                null,
                null,
                null,
                JobApplicationStatus.NotSent,
                change.at,
                null,
                false,
                listOf(
                    JobApplicationHistoryRecord(
                        change.recordId,
                        JobApplicationHistoryKind.VacancyAdded,
                        null,
                        change.at,
                        null,
                    ),
                ),
            )

        /**
         * An application as storage holds it, with no change to any of its facts.
         */
        @Suppress("LongParameterList") // The stored facts of an application, handed back as they were written.
        public fun restore(
            identity: JobApplicationIdentity,
            company: String?,
            position: String?,
            enteredCompany: String?,
            status: JobApplicationStatus,
            statusChangedAt: Instant,
            interview: JobInterviewAppointment?,
            hasResume: Boolean,
            history: List<JobApplicationHistoryRecord>,
        ): JobApplication = JobApplication(
            identity,
            company,
            position,
            enteredCompany,
            status,
            statusChangedAt,
            interview,
            hasResume,
            history,
        )
    }
}
