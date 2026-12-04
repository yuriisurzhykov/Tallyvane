package tallyvane.jobapplications.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `jobapplications.applications`: one row for each application a person has for a saved vacancy.
 */
internal object JobApplicationTable : Table("jobapplications.applications") {
    val id = uuid("id")
    val accountId = uuid("account_id")
    val vacancyId = uuid("vacancy_id")
    val company = text("company").nullable()
    val position = text("position").nullable()
    val enteredCompany = text("entered_company").nullable()
    val status = text("status")
    val statusChangedAt = timestamp("status_changed_at")
    val interviewAt = timestamp("interview_at").nullable()
    val interviewZone = text("interview_zone").nullable()
    val hasResume = bool("has_resume")

    override val primaryKey = PrimaryKey(id)
}
