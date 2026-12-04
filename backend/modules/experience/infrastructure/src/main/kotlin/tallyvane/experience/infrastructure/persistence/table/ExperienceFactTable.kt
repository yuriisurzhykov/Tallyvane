package tallyvane.experience.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `experience.facts`: one row a fact, replaced ones included.
 */
internal object ExperienceFactTable : Table("experience.facts") {
    val id = uuid("id")
    val accountId = uuid("account_id")
    val workplaceId = uuid("workplace_id").nullable()
    val category = text("category")
    val text = text("text")
    val figures = text("figures")
    val technologies = text("technologies")
    val skills = text("skills")
    val replacedBy = uuid("replaced_by").nullable()

    override val primaryKey = PrimaryKey(id)
}
