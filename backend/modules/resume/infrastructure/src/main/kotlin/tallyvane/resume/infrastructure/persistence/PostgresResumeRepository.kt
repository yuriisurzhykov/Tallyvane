package tallyvane.resume.infrastructure.persistence

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.infrastructure.persistence.row.ResumeRowMapper
import tallyvane.resume.infrastructure.persistence.table.ResumeLineTable
import tallyvane.resume.infrastructure.persistence.table.ResumeSectionTable
import tallyvane.resume.infrastructure.persistence.table.ResumeTable
import kotlin.uuid.Uuid

/**
 * [ResumeRepository] over the `resume` schema, inside the caller's transaction.
 *
 * Every read names the account, so a resume of another account is never reached by it: a line is looked up by its id
 * and the resume it belongs to is then read only for the account asked about. The sections and lines of a resume are
 * read in one query each, not one query per row.
 */
internal class PostgresResumeRepository : ResumeRepository {
    // The row is locked until the transaction of the caller ends: a save of the same resume waits for it, so a change
    // made meanwhile (a freeze, for one) is never overwritten by a save that read the resume before it.
    override fun find(account: Uuid, vacancyId: Uuid): Resume? = ResumeTable.selectAll()
        .where { (ResumeTable.accountId eq account) and (ResumeTable.vacancyId eq vacancyId) }
        .forUpdate()
        .singleOrNull()
        ?.let { restored(it) }

    // Only the resume of [account] is locked: a line of another account's resume is found, but its row is not held.
    override fun findByLine(account: Uuid, lineId: Uuid): Resume? = resumeIdOf(lineId)
        ?.let { resumeId ->
            ResumeTable.selectAll()
                .where { (ResumeTable.id eq resumeId) and (ResumeTable.accountId eq account) }
                .forUpdate()
                .singleOrNull()
        }
        ?.let { restored(it) }

    override fun ofAccount(account: Uuid): List<Resume> = ResumeTable.selectAll()
        .where { ResumeTable.accountId eq account }
        .toList()
        .map { restored(it) }

    override fun save(resume: Resume) {
        ResumeRowMapper().write(resume)
    }

    override fun eraseOf(account: Uuid) {
        // The sections and the lines go with their resume: both reference it on delete cascade.
        ResumeTable.deleteWhere { accountId eq account }
    }

    /**
     * The resume that holds the line [lineId], whichever account owns it, or null when no line has that id.
     */
    private fun resumeIdOf(lineId: Uuid): Uuid? = ResumeLineTable.selectAll()
        .where { ResumeLineTable.id eq lineId }
        .singleOrNull()
        ?.let { line ->
            ResumeSectionTable.selectAll()
                .where { ResumeSectionTable.id eq line[ResumeLineTable.sectionId] }
                .singleOrNull()
        }
        ?.get(ResumeSectionTable.resumeId)

    private fun restored(resumeRow: ResultRow): Resume {
        val resumeId = resumeRow[ResumeTable.id]
        val sectionRows = ResumeSectionTable.selectAll()
            .where { ResumeSectionTable.resumeId eq resumeId }
            .orderBy(ResumeSectionTable.ordinal, SortOrder.ASC)
            .toList()
        val sectionIds = sectionRows.map { it[ResumeSectionTable.id] }
        val lineRows = ResumeLineTable.selectAll()
            .where { ResumeLineTable.sectionId inList sectionIds }
            .orderBy(ResumeLineTable.ordinal, SortOrder.ASC)
            .toList()
        return ResumeRowMapper().restore(resumeRow, sectionRows, lineRows)
    }

    override fun toString(): String = "PostgresResumeRepository(schema=resume)"
}
