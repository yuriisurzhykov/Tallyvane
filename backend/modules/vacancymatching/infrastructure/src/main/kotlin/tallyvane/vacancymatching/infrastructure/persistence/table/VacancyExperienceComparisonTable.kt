package tallyvane.vacancymatching.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `vacancymatching.comparisons`: one row for each vacancy a person has compared with their experience.
 */
internal object VacancyExperienceComparisonTable : Table("vacancymatching.comparisons") {
    val accountId = uuid("account_id")
    val vacancyId = uuid("vacancy_id")
    val experienceRevision = long("experience_revision")
    val outdated = bool("outdated")
    val comparedAt = timestamp("compared_at")
    val seenFactIds = text("seen_fact_ids")

    override val primaryKey = PrimaryKey(accountId, vacancyId)
}
