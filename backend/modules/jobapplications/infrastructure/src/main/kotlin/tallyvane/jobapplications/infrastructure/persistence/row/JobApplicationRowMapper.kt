package tallyvane.jobapplications.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.jobapplications.domain.history.JobApplicationHistoryKind
import tallyvane.jobapplications.domain.history.JobApplicationHistoryRecord
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.JobInterviewAppointment
import tallyvane.jobapplications.infrastructure.persistence.table.JobApplicationHistoryTable
import tallyvane.jobapplications.infrastructure.persistence.table.JobApplicationTable
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves an application between the domain and its rows: one row of `jobapplications.applications` and one row of
 * `jobapplications.history` for each line of history.
 *
 * One mapper takes one application: [write] gathers it through [JobApplication.Record], and [restore] rebuilds it from
 * rows. Its history lines are only inserted when they are not kept yet, so a line is never changed.
 */
internal class JobApplicationRowMapper : JobApplication.Record {
    private var kept: Kept? = null
    private val pending = mutableListOf<JobApplicationHistoryRecord>()

    /**
     * Keeps [application]: its row is inserted or updated, and each history line it holds that is new is inserted.
     */
    fun write(application: JobApplication) {
        pending.clear()
        application.writeTo(this)
        val fields = checkNotNull(kept) { "An application always tells its own row" }
        JobApplicationTable.upsert(
            onUpdate = {
                it[JobApplicationTable.company] = fields.company
                it[JobApplicationTable.position] = fields.position
                it[JobApplicationTable.enteredCompany] = fields.enteredCompany
                it[JobApplicationTable.status] = fields.status.key
                it[JobApplicationTable.statusChangedAt] = fields.statusChangedAt
                it[JobApplicationTable.interviewAt] = fields.interview?.at
                it[JobApplicationTable.interviewZone] = fields.interview?.zone?.id
                it[JobApplicationTable.hasResume] = fields.hasResume
            },
        ) {
            it[JobApplicationTable.id] = fields.identity.id
            it[JobApplicationTable.accountId] = fields.identity.account
            it[JobApplicationTable.vacancyId] = fields.identity.vacancyId
            it[JobApplicationTable.company] = fields.company
            it[JobApplicationTable.position] = fields.position
            it[JobApplicationTable.enteredCompany] = fields.enteredCompany
            it[JobApplicationTable.status] = fields.status.key
            it[JobApplicationTable.statusChangedAt] = fields.statusChangedAt
            it[JobApplicationTable.interviewAt] = fields.interview?.at
            it[JobApplicationTable.interviewZone] = fields.interview?.zone?.id
            it[JobApplicationTable.hasResume] = fields.hasResume
        }
        pending.forEach { line -> insertIfNew(fields.identity.id, line) }
    }

    /**
     * The application held by [row], with the history rows [historyRows] read in their stored order.
     */
    fun restore(row: ResultRow, historyRows: List<ResultRow>): JobApplication = JobApplication.restore(
        identity = JobApplicationIdentity(
            row[JobApplicationTable.id],
            row[JobApplicationTable.accountId],
            row[JobApplicationTable.vacancyId],
        ),
        company = row[JobApplicationTable.company],
        position = row[JobApplicationTable.position],
        enteredCompany = row[JobApplicationTable.enteredCompany],
        status = statusOf(row[JobApplicationTable.status]),
        statusChangedAt = row[JobApplicationTable.statusChangedAt],
        interview = appointmentOf(row[JobApplicationTable.interviewAt], row[JobApplicationTable.interviewZone]),
        hasResume = row[JobApplicationTable.hasResume],
        history = historyRows.map { historyOf(it) },
    )

    private fun insertIfNew(applicationId: Uuid, line: JobApplicationHistoryRecord) {
        val known = JobApplicationHistoryTable.selectAll()
            .where { JobApplicationHistoryTable.id eq line.id }
            .none()
        if (known) {
            JobApplicationHistoryTable.insert {
                it[JobApplicationHistoryTable.id] = line.id
                it[JobApplicationHistoryTable.applicationId] = applicationId
                it[JobApplicationHistoryTable.kind] = line.kind.key
                it[JobApplicationHistoryTable.status] = line.status?.key
                it[JobApplicationHistoryTable.at] = line.at
                it[JobApplicationHistoryTable.interviewAt] = line.interview?.at
                it[JobApplicationHistoryTable.interviewZone] = line.interview?.zone?.id
            }
        }
    }

    private fun historyOf(row: ResultRow): JobApplicationHistoryRecord = JobApplicationHistoryRecord(
        id = row[JobApplicationHistoryTable.id],
        kind = checkNotNull(JobApplicationHistoryKind.keyed(row[JobApplicationHistoryTable.kind])) {
            "A stored history line names a kind the domain does not know"
        },
        status = row[JobApplicationHistoryTable.status]?.let { statusOf(it) },
        at = row[JobApplicationHistoryTable.at],
        interview = appointmentOf(
            row[JobApplicationHistoryTable.interviewAt],
            row[JobApplicationHistoryTable.interviewZone],
        ),
    )

    private fun statusOf(key: String): JobApplicationStatus = checkNotNull(JobApplicationStatus.keyed(key)) {
        "A stored application names a status the domain does not know"
    }

    private fun appointmentOf(at: Instant?, zone: String?): JobInterviewAppointment? =
        if (at == null || zone == null) null else JobInterviewAppointment(at, ZoneId.of(zone))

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
        kept = Kept(identity, company, position, enteredCompany, status, statusChangedAt, interview, hasResume)
    }

    override fun history(record: JobApplicationHistoryRecord) {
        pending += record
    }

    override fun toString(): String = "JobApplicationRowMapper"

    /**
     * The fields of the application being written, as [JobApplication.Record.application] gave them.
     */
    private class Kept(
        val identity: JobApplicationIdentity,
        val company: String?,
        val position: String?,
        val enteredCompany: String?,
        val status: JobApplicationStatus,
        val statusChangedAt: Instant,
        val interview: JobInterviewAppointment?,
        val hasResume: Boolean,
    )
}
