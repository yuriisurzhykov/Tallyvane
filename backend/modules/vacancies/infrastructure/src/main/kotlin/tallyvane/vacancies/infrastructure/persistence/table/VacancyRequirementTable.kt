package tallyvane.vacancies.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `vacancies.requirements`: the requirements read from a vacancy, one row each, in the order of `ordinal`.
 */
internal object VacancyRequirementTable : Table("vacancies.requirements") {
    val id = uuid("id")
    val vacancyId = uuid("vacancy_id")
    val ordinal = integer("ordinal")
    val phrase = text("phrase")
    val startAt = integer("start_at")
    val endAt = integer("end_at")
    val summary = text("summary")
    val priority = text("priority")
    val skills = text("skills")

    override val primaryKey = PrimaryKey(id)
}
