package tallyvane.resume.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `resume.lines`: the lines of each section, one row each, in the order of `ordinal`. The text of a line is the column
 * `text`; its property is [lineText], because `text(...)` is the builder of every text column.
 */
internal object ResumeLineTable : Table("resume.lines") {
    val id = uuid("id")
    val sectionId = uuid("section_id")
    val ordinal = integer("ordinal")
    val lineText = text("text")
    val factIds = text("fact_ids")
    val style = text("style")

    override val primaryKey = PrimaryKey(id)
}
