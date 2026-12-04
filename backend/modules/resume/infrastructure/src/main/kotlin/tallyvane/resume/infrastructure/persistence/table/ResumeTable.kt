package tallyvane.resume.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `resume.resumes`: one row for each resume, with its headline, its skills, its template and its freeze.
 */
internal object ResumeTable : Table("resume.resumes") {
    val id = uuid("id")
    val accountId = uuid("account_id")
    val vacancyId = uuid("vacancy_id")
    val headline = text("headline")
    val skills = text("skills")
    val template = text("template")
    val frozenAt = timestamp("frozen_at").nullable()
    val builtAt = timestamp("built_at")

    override val primaryKey = PrimaryKey(id)
}
