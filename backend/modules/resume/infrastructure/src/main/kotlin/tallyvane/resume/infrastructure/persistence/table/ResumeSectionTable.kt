package tallyvane.resume.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `resume.sections`: the sections of each resume, one row each, in the order of `ordinal`.
 */
internal object ResumeSectionTable : Table("resume.sections") {
    val id = uuid("id")
    val resumeId = uuid("resume_id")
    val ordinal = integer("ordinal")
    val workplaceId = uuid("workplace_id").nullable()
    val heading = text("heading")
    val period = text("period")

    override val primaryKey = PrimaryKey(id)
}
