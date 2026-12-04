package tallyvane.vacancymatching.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `vacancymatching.coverages`: the coverage of each requirement of a compared vacancy, one row each, in the order of
 * `ordinal`.
 */
internal object VacancyExperienceCoverageTable : Table("vacancymatching.coverages") {
    val accountId = uuid("account_id")
    val vacancyId = uuid("vacancy_id")
    val requirementId = uuid("requirement_id")
    val ordinal = integer("ordinal")
    val priority = text("priority")
    val level = text("level")
    val factIds = text("fact_ids")
    val note = text("note").nullable()
    val answered = bool("answered")

    override val primaryKey = PrimaryKey(accountId, vacancyId, requirementId)
}
