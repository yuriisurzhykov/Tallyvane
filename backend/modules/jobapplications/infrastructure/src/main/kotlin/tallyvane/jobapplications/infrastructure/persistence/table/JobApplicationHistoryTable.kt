package tallyvane.jobapplications.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `jobapplications.history`: one line for each change to an application. Lines are only added.
 */
internal object JobApplicationHistoryTable : Table("jobapplications.history") {
    val id = uuid("id")
    val applicationId = uuid("application_id")
    val kind = text("kind")
    val status = text("status").nullable()
    val at = timestamp("at")
    val interviewAt = timestamp("interview_at").nullable()
    val interviewZone = text("interview_zone").nullable()

    override val primaryKey = PrimaryKey(id)
}
