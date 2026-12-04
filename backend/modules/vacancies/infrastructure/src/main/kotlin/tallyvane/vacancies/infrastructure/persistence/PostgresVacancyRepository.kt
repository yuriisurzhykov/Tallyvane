package tallyvane.vacancies.infrastructure.persistence

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import tallyvane.vacancies.infrastructure.persistence.row.VacancyRowMapper
import tallyvane.vacancies.infrastructure.persistence.table.VacancyRequirementTable
import tallyvane.vacancies.infrastructure.persistence.table.VacancyTable
import kotlin.uuid.Uuid

/**
 * [VacancyRepository] over the `vacancies` schema, inside the caller's transaction.
 */
internal class PostgresVacancyRepository : VacancyRepository {
    override fun find(id: Uuid): Vacancy? = VacancyTable.selectAll()
        .where { VacancyTable.id eq id }
        .singleOrNull()
        ?.let { restored(it) }

    override fun findByFingerprint(account: Uuid, fingerprint: VacancyTextFingerprint): Vacancy? =
        VacancyTable.selectAll()
            .where { (VacancyTable.accountId eq account) and (VacancyTable.fingerprint eq fingerprint.hex()) }
            .singleOrNull()
            ?.let { restored(it) }

    override fun ofAccount(account: Uuid): List<Vacancy> = VacancyTable.selectAll()
        .where { VacancyTable.accountId eq account }
        .orderBy(VacancyTable.addedAt, SortOrder.ASC)
        .map { restored(it) }

    override fun save(vacancy: Vacancy) {
        VacancyRowMapper().write(vacancy)
    }

    override fun eraseOf(account: Uuid) {
        VacancyTable.deleteWhere { accountId eq account }
    }

    private fun restored(row: ResultRow): Vacancy =
        VacancyRowMapper().restore(row, requirementsOf(row[VacancyTable.id]))

    private fun requirementsOf(vacancyId: Uuid): List<ResultRow> = VacancyRequirementTable.selectAll()
        .where { VacancyRequirementTable.vacancyId eq vacancyId }
        .orderBy(VacancyRequirementTable.ordinal, SortOrder.ASC)
        .toList()

    override fun toString(): String = "PostgresVacancyRepository(schema=vacancies)"
}
