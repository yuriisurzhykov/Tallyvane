package tallyvane.vacancies.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.vacancies.domain.requirement.VacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import tallyvane.vacancies.infrastructure.persistence.table.VacancyRequirementTable
import tallyvane.vacancies.infrastructure.persistence.table.VacancyTable
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves a vacancy between the domain and its rows: one row of `vacancies.vacancies` and one row for each requirement.
 *
 * One mapper takes one vacancy: [write] gathers it through [Vacancy.Record], and [restore] rebuilds it from rows.
 */
internal class VacancyRowMapper : Vacancy.Record {
    private var kept: Kept? = null
    private val requirements = mutableListOf<VacancyRequirement>()

    /**
     * Keeps [vacancy]: its row is inserted, or its employer updated, and its requirements are replaced by the ones it
     * holds. Its text is never changed.
     */
    fun write(vacancy: Vacancy) {
        requirements.clear()
        vacancy.writeTo(this)
        val fields = checkNotNull(kept) { "A vacancy always tells its own fields" }
        VacancyTable.upsert(
            onUpdate = {
                it[VacancyTable.company] = fields.employer.company
                it[VacancyTable.position] = fields.employer.position
            },
        ) {
            it[VacancyTable.id] = fields.id
            it[VacancyTable.accountId] = fields.account
            it[VacancyTable.text] = fields.text
            it[VacancyTable.link] = fields.link
            it[VacancyTable.company] = fields.employer.company
            it[VacancyTable.position] = fields.employer.position
            it[VacancyTable.fingerprint] = VacancyTextFingerprint.of(fields.text).hex()
            it[VacancyTable.addedAt] = fields.addedAt
        }
        VacancyRequirementTable.deleteWhere { vacancyId eq fields.id }
        requirements.forEachIndexed { ordinal, requirement ->
            VacancyRequirementTable.insert {
                it[VacancyRequirementTable.id] = requirement.id
                it[VacancyRequirementTable.vacancyId] = fields.id
                it[VacancyRequirementTable.ordinal] = ordinal
                it[VacancyRequirementTable.phrase] = requirement.phrase
                it[VacancyRequirementTable.startAt] = requirement.start
                it[VacancyRequirementTable.endAt] = requirement.end
                it[VacancyRequirementTable.summary] = requirement.summary
                it[VacancyRequirementTable.priority] = requirement.priority.key
                it[VacancyRequirementTable.skills] = skillsText(requirement.skills)
            }
        }
    }

    /**
     * The vacancy held by [row], with the requirement rows [requirementRows] read in their stored order.
     */
    fun restore(row: ResultRow, requirementRows: List<ResultRow>): Vacancy = Vacancy.restore(
        id = row[VacancyTable.id],
        account = row[VacancyTable.accountId],
        text = row[VacancyTable.text],
        link = row[VacancyTable.link],
        employer = VacancyEmployer(row[VacancyTable.company], row[VacancyTable.position]),
        addedAt = row[VacancyTable.addedAt],
        requirements = requirementRows.map { requirementOf(it) },
    )

    private fun requirementOf(row: ResultRow): VacancyRequirement = VacancyRequirement(
        id = row[VacancyRequirementTable.id],
        phrase = row[VacancyRequirementTable.phrase],
        start = row[VacancyRequirementTable.startAt],
        end = row[VacancyRequirementTable.endAt],
        summary = row[VacancyRequirementTable.summary],
        priority = checkNotNull(VacancyRequirementPriority.keyed(row[VacancyRequirementTable.priority])) {
            "A stored requirement names a priority the domain does not know"
        },
        skills = row[VacancyRequirementTable.skills].split(SEPARATOR).filter { it.isNotEmpty() },
    )

    override fun vacancy(
        id: Uuid,
        account: Uuid,
        text: String,
        link: String?,
        employer: VacancyEmployer,
        addedAt: Instant,
    ) {
        kept = Kept(id, account, text, link, employer, addedAt)
    }

    override fun requirement(vacancy: Uuid, requirement: VacancyRequirement) {
        requirements += requirement
    }

    override fun toString(): String = "VacancyRowMapper"

    /**
     * The fields of the vacancy being written, as [Vacancy.Record.vacancy] gave them.
     */
    private class Kept(
        val id: Uuid,
        val account: Uuid,
        val text: String,
        val link: String?,
        val employer: VacancyEmployer,
        val addedAt: Instant,
    )

    private companion object {
        // A skill slug never holds a line break, so the line break is a safe separator inside one text column.
        const val SEPARATOR = "\n"

        fun skillsText(skills: List<String>): String = skills.joinToString(SEPARATOR) { it.replace('\n', ' ') }
    }
}
