package tallyvane.jobapplications.infrastructure.persistence

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.infrastructure.persistence.row.JobApplicationRowMapper
import tallyvane.jobapplications.infrastructure.persistence.table.JobApplicationHistoryTable
import tallyvane.jobapplications.infrastructure.persistence.table.JobApplicationTable
import kotlin.uuid.Uuid

/**
 * [JobApplicationRepository] over the `jobapplications` schema, inside the caller's transaction.
 *
 * The company search runs over the rows of the account: the company a person typed when there is one, else the one
 * the vacancy names. That keeps `%` and `_` in a query what they spell, with no pattern to escape.
 */
internal class PostgresJobApplicationRepository : JobApplicationRepository {
    override fun find(id: Uuid): JobApplication? = JobApplicationTable.selectAll()
        .where { JobApplicationTable.id eq id }
        .singleOrNull()
        ?.let { restored(it) }

    override fun findByVacancy(account: Uuid, vacancyId: Uuid): JobApplication? = JobApplicationTable.selectAll()
        .where { (JobApplicationTable.accountId eq account) and (JobApplicationTable.vacancyId eq vacancyId) }
        .singleOrNull()
        ?.let { restored(it) }

    override fun ofAccount(account: Uuid, companyQuery: String?): List<JobApplication> = JobApplicationTable
        .selectAll()
        .where { JobApplicationTable.accountId eq account }
        .orderBy(JobApplicationTable.statusChangedAt, SortOrder.ASC)
        .toList()
        .filter { companyQuery == null || shownCompanyOf(it).contains(companyQuery, ignoreCase = true) }
        .map { restored(it) }

    override fun save(application: JobApplication) {
        JobApplicationRowMapper().write(application)
    }

    override fun eraseOf(account: Uuid) {
        JobApplicationTable.deleteWhere { accountId eq account }
    }

    private fun shownCompanyOf(row: ResultRow): String =
        row[JobApplicationTable.enteredCompany] ?: row[JobApplicationTable.company].orEmpty()

    private fun restored(row: ResultRow): JobApplication =
        JobApplicationRowMapper().restore(row, historyOf(row[JobApplicationTable.id]))

    private fun historyOf(applicationId: Uuid): List<ResultRow> = JobApplicationHistoryTable.selectAll()
        .where { JobApplicationHistoryTable.applicationId eq applicationId }
        .orderBy(JobApplicationHistoryTable.at to SortOrder.ASC, JobApplicationHistoryTable.id to SortOrder.ASC)
        .toList()

    override fun toString(): String = "PostgresJobApplicationRepository(schema=jobapplications)"
}
