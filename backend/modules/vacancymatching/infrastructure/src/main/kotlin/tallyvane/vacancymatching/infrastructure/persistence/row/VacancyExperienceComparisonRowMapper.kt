package tallyvane.vacancymatching.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import tallyvane.vacancymatching.infrastructure.persistence.table.VacancyExperienceComparisonTable
import tallyvane.vacancymatching.infrastructure.persistence.table.VacancyExperienceCoverageTable
import kotlin.uuid.Uuid

/**
 * Moves a comparison between the domain and its rows: one row of `vacancymatching.comparisons` and one row of
 * `vacancymatching.coverages` for each coverage.
 *
 * One mapper takes one comparison: [write] gathers it through [VacancyExperienceComparison.Record], and [restore]
 * rebuilds it from rows. A stored value that cannot be read fails with a message that names no content of the row.
 */
internal class VacancyExperienceComparisonRowMapper : VacancyExperienceComparison.Record {
    private var header: Header? = null
    private val coverages = mutableListOf<PositionedCoverage>()

    /**
     * Keeps [comparison]: its row is inserted or updated, and its coverages replace the ones kept before.
     */
    fun write(comparison: VacancyExperienceComparison) {
        coverages.clear()
        comparison.writeTo(this)
        val kept = checkNotNull(header) { "A comparison always tells its own header" }
        VacancyExperienceComparisonTable.upsert(
            onUpdate = {
                it[VacancyExperienceComparisonTable.experienceRevision] = kept.stamp.experienceRevision
                it[VacancyExperienceComparisonTable.outdated] = kept.outdated
                it[VacancyExperienceComparisonTable.comparedAt] = kept.stamp.at
                it[VacancyExperienceComparisonTable.seenFactIds] = idsText(kept.stamp.seenFactIds)
            },
        ) {
            it[VacancyExperienceComparisonTable.accountId] = kept.key.account
            it[VacancyExperienceComparisonTable.vacancyId] = kept.key.vacancyId
            it[VacancyExperienceComparisonTable.experienceRevision] = kept.stamp.experienceRevision
            it[VacancyExperienceComparisonTable.outdated] = kept.outdated
            it[VacancyExperienceComparisonTable.comparedAt] = kept.stamp.at
            it[VacancyExperienceComparisonTable.seenFactIds] = idsText(kept.stamp.seenFactIds)
        }
        VacancyExperienceCoverageTable.deleteWhere {
            (accountId eq kept.key.account) and (vacancyId eq kept.key.vacancyId)
        }
        coverages.forEach { insertCoverage(kept.key, it) }
    }

    /**
     * The comparison held by [row], with the coverage rows [coverageRows] read in their stored order.
     */
    fun restore(row: ResultRow, coverageRows: List<ResultRow>): VacancyExperienceComparison =
        VacancyExperienceComparison.restore(
            key = ComparisonKey(
                row[VacancyExperienceComparisonTable.accountId],
                row[VacancyExperienceComparisonTable.vacancyId],
            ),
            stamp = ComparisonStamp(
                experienceRevision = row[VacancyExperienceComparisonTable.experienceRevision],
                at = row[VacancyExperienceComparisonTable.comparedAt],
                seenFactIds = idsOf(row[VacancyExperienceComparisonTable.seenFactIds]).toSet(),
            ),
            outdated = row[VacancyExperienceComparisonTable.outdated],
            coverages = coverageRows.map { coverageOf(it) },
        )

    override fun comparison(key: ComparisonKey, stamp: ComparisonStamp, outdated: Boolean) {
        header = Header(key, stamp, outdated)
    }

    override fun coverage(ordinal: Int, coverage: RequirementCoverage) {
        coverages += PositionedCoverage(ordinal, coverage)
    }

    private fun insertCoverage(key: ComparisonKey, positioned: PositionedCoverage) {
        val coverage = positioned.coverage
        VacancyExperienceCoverageTable.insert {
            it[VacancyExperienceCoverageTable.accountId] = key.account
            it[VacancyExperienceCoverageTable.vacancyId] = key.vacancyId
            it[VacancyExperienceCoverageTable.requirementId] = coverage.requirementId
            it[VacancyExperienceCoverageTable.ordinal] = positioned.ordinal
            it[VacancyExperienceCoverageTable.priority] = priorityKey(coverage.priority)
            it[VacancyExperienceCoverageTable.level] = levelKey(coverage.level)
            it[VacancyExperienceCoverageTable.factIds] = idsText(coverage.factIds)
            it[VacancyExperienceCoverageTable.note] = coverage.note
            it[VacancyExperienceCoverageTable.answered] = coverage.answered
        }
    }

    private fun coverageOf(row: ResultRow): RequirementCoverage = RequirementCoverage(
        requirementId = row[VacancyExperienceCoverageTable.requirementId],
        priority = priorityOf(row[VacancyExperienceCoverageTable.priority]),
        level = levelOf(row[VacancyExperienceCoverageTable.level]),
        factIds = idsOf(row[VacancyExperienceCoverageTable.factIds]),
        note = row[VacancyExperienceCoverageTable.note],
        answered = row[VacancyExperienceCoverageTable.answered],
    )

    private fun priorityKey(priority: RequirementCoveragePriority): String = when (priority) {
        RequirementCoveragePriority.Required -> "required"
        RequirementCoveragePriority.NiceToHave -> "nice_to_have"
    }

    private fun priorityOf(key: String): RequirementCoveragePriority = when (key) {
        "required" -> RequirementCoveragePriority.Required
        "nice_to_have" -> RequirementCoveragePriority.NiceToHave
        else -> error("A stored coverage names a priority the domain does not know")
    }

    private fun levelKey(level: RequirementCoverageLevel): String = when (level) {
        RequirementCoverageLevel.Present -> "present"
        RequirementCoverageLevel.Partial -> "partial"
        RequirementCoverageLevel.Missing -> "missing"
        RequirementCoverageLevel.NeverHad -> "never_had"
    }

    private fun levelOf(key: String): RequirementCoverageLevel = when (key) {
        "present" -> RequirementCoverageLevel.Present
        "partial" -> RequirementCoverageLevel.Partial
        "missing" -> RequirementCoverageLevel.Missing
        "never_had" -> RequirementCoverageLevel.NeverHad
        else -> error("A stored coverage names a level the domain does not know")
    }

    override fun toString(): String = "VacancyExperienceComparisonRowMapper"

    /**
     * The fields of the comparison being written, as [VacancyExperienceComparison.Record.comparison] gave them.
     */
    private class Header(val key: ComparisonKey, val stamp: ComparisonStamp, val outdated: Boolean)

    /**
     * One coverage with the position [VacancyExperienceComparison.Record.coverage] gave it.
     */
    private class PositionedCoverage(val ordinal: Int, val coverage: RequirementCoverage)

    private companion object {
        // A uuid never holds a line break, so the line break is a safe separator inside one text column.
        const val SEPARATOR = "\n"

        fun idsText(ids: Iterable<Uuid>): String = ids.joinToString(SEPARATOR)

        fun idsOf(text: String): List<Uuid> = text.split(SEPARATOR).filter { it.isNotEmpty() }.map { stored ->
            checkNotNull(Uuid.parseOrNull(stored)) { "A stored fact id is not a uuid" }
        }
    }
}
