package tallyvane.vacancymatching.infrastructure.persistence

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.infrastructure.persistence.row.VacancyExperienceComparisonRowMapper
import tallyvane.vacancymatching.infrastructure.persistence.table.VacancyExperienceComparisonTable
import tallyvane.vacancymatching.infrastructure.persistence.table.VacancyExperienceCoverageTable
import kotlin.uuid.Uuid

/**
 * [VacancyExperienceComparisonRepository] over the `vacancymatching` schema, inside the caller's transaction.
 *
 * Every read and every write names the account, so a comparison of another account is never reached by it. The
 * coverages of an account are read in one query and grouped by vacancy, so listing comparisons does not query per row.
 */
internal class PostgresVacancyExperienceComparisonRepository : VacancyExperienceComparisonRepository {
    override fun find(account: Uuid, vacancyId: Uuid): VacancyExperienceComparison? = VacancyExperienceComparisonTable
        .selectAll()
        .where {
            (VacancyExperienceComparisonTable.accountId eq account) and
                (VacancyExperienceComparisonTable.vacancyId eq vacancyId)
        }
        .singleOrNull()
        ?.let { restored(it, coveragesOf(account, vacancyId)) }

    override fun ofAccount(account: Uuid): List<VacancyExperienceComparison> {
        val coveragesByVacancy = VacancyExperienceCoverageTable.selectAll()
            .where { VacancyExperienceCoverageTable.accountId eq account }
            .orderBy(VacancyExperienceCoverageTable.ordinal, SortOrder.ASC)
            .toList()
            .groupBy { it[VacancyExperienceCoverageTable.vacancyId] }
        return VacancyExperienceComparisonTable.selectAll()
            .where { VacancyExperienceComparisonTable.accountId eq account }
            .map { restored(it, coveragesByVacancy[it[VacancyExperienceComparisonTable.vacancyId]].orEmpty()) }
    }

    override fun save(comparison: VacancyExperienceComparison) {
        VacancyExperienceComparisonRowMapper().write(comparison)
    }

    override fun markOutdatedOf(account: Uuid, newRevision: Long) {
        VacancyExperienceComparisonTable.update(
            where = {
                (VacancyExperienceComparisonTable.accountId eq account) and
                    (VacancyExperienceComparisonTable.experienceRevision less newRevision)
            },
        ) {
            it[VacancyExperienceComparisonTable.outdated] = true
        }
    }

    override fun eraseOf(account: Uuid) {
        VacancyExperienceCoverageTable.deleteWhere { accountId eq account }
        VacancyExperienceComparisonTable.deleteWhere { accountId eq account }
    }

    private fun coveragesOf(account: Uuid, vacancyId: Uuid): List<ResultRow> = VacancyExperienceCoverageTable
        .selectAll()
        .where {
            (VacancyExperienceCoverageTable.accountId eq account) and
                (VacancyExperienceCoverageTable.vacancyId eq vacancyId)
        }
        .orderBy(VacancyExperienceCoverageTable.ordinal, SortOrder.ASC)
        .toList()

    private fun restored(row: ResultRow, coverageRows: List<ResultRow>): VacancyExperienceComparison =
        VacancyExperienceComparisonRowMapper().restore(row, coverageRows)

    override fun toString(): String = "PostgresVacancyExperienceComparisonRepository(schema=vacancymatching)"
}
