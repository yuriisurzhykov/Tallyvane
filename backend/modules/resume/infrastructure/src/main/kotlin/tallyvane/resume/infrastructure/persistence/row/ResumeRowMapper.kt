package tallyvane.resume.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.infrastructure.persistence.table.ResumeLineTable
import tallyvane.resume.infrastructure.persistence.table.ResumeSectionTable
import tallyvane.resume.infrastructure.persistence.table.ResumeTable
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves a resume between the domain and its rows: one row of `resume.resumes`, one of `resume.sections` for each
 * section and one of `resume.lines` for each line.
 *
 * [write] receives the resume through [Resume.Record], which tells the resume first, then each section in order, then
 * each line of that section. The rows are written as they are told, so no copy of the resume is kept in memory.
 * [restore] rebuilds a resume from its rows, which the repository reads already in their stored order.
 */
internal class ResumeRowMapper : Resume.Record {
    private var currentResumeId: Uuid? = null

    /**
     * Keeps [resume]: its row is inserted or updated, and its sections and lines replace the ones kept before.
     */
    fun write(resume: Resume) {
        resume.writeTo(this)
    }

    /**
     * The resume held by [resumeRow], with the section rows and line rows that belong to it, in their stored order.
     */
    fun restore(resumeRow: ResultRow, sectionRows: List<ResultRow>, lineRows: List<ResultRow>): Resume {
        val linesBySection = lineRows.groupBy { it[ResumeLineTable.sectionId] }
        val sections = sectionRows.map { sectionRow ->
            ResumeSection(
                id = sectionRow[ResumeSectionTable.id],
                workplaceId = sectionRow[ResumeSectionTable.workplaceId],
                heading = sectionRow[ResumeSectionTable.heading],
                period = sectionRow[ResumeSectionTable.period],
                lines = linesBySection[sectionRow[ResumeSectionTable.id]].orEmpty().map { lineOf(it) },
            )
        }
        val key = ResumeKey(
            resumeRow[ResumeTable.id],
            resumeRow[ResumeTable.accountId],
            resumeRow[ResumeTable.vacancyId],
        )
        val content = ResumeContent(
            resumeRow[ResumeTable.headline],
            skillsOf(resumeRow[ResumeTable.skills]),
            sections,
        )
        return Resume.restore(
            key = key,
            content = content,
            template = templateOf(resumeRow[ResumeTable.template]),
            builtAt = resumeRow[ResumeTable.builtAt],
            frozenAt = resumeRow[ResumeTable.frozenAt],
        )
    }

    @Suppress("LongParameterList") // A resume has these parts, and it is told all of them at once.
    override fun resume(
        key: ResumeKey,
        headline: String,
        skills: List<String>,
        template: ResumeTemplate,
        builtAt: Instant,
        frozenAt: Instant?,
    ) {
        currentResumeId = key.id
        // One resume per account and vacancy: a resume under another id gives its place to this one.
        ResumeTable.deleteWhere {
            (accountId eq key.account) and (vacancyId eq key.vacancyId) and (id neq key.id)
        }
        ResumeTable.upsert(
            onUpdate = {
                it[ResumeTable.headline] = headline
                it[ResumeTable.skills] = skillsText(skills)
                it[ResumeTable.template] = template.key
                it[ResumeTable.frozenAt] = frozenAt
                it[ResumeTable.builtAt] = builtAt
            },
        ) {
            it[ResumeTable.id] = key.id
            it[ResumeTable.accountId] = key.account
            it[ResumeTable.vacancyId] = key.vacancyId
            it[ResumeTable.headline] = headline
            it[ResumeTable.skills] = skillsText(skills)
            it[ResumeTable.template] = template.key
            it[ResumeTable.frozenAt] = frozenAt
            it[ResumeTable.builtAt] = builtAt
        }
        // Deleting the sections takes their lines with them (on delete cascade).
        ResumeSectionTable.deleteWhere { resumeId eq key.id }
    }

    override fun section(ordinal: Int, section: ResumeSection) {
        ResumeSectionTable.insert {
            it[ResumeSectionTable.id] = section.id
            it[ResumeSectionTable.resumeId] = checkNotNull(currentResumeId) { "A section is told after its resume" }
            it[ResumeSectionTable.ordinal] = ordinal
            it[ResumeSectionTable.workplaceId] = section.workplaceId
            it[ResumeSectionTable.heading] = section.heading
            it[ResumeSectionTable.period] = section.period
        }
    }

    override fun line(sectionId: Uuid, ordinal: Int, line: ResumeLine) {
        ResumeLineTable.insert {
            it[ResumeLineTable.id] = line.id
            it[ResumeLineTable.sectionId] = sectionId
            it[ResumeLineTable.ordinal] = ordinal
            it[ResumeLineTable.lineText] = line.text
            it[ResumeLineTable.factIds] = idsText(line.factIds)
            it[ResumeLineTable.style] = line.style.key
        }
    }

    private fun lineOf(row: ResultRow): ResumeLine = ResumeLine(
        id = row[ResumeLineTable.id],
        text = row[ResumeLineTable.lineText],
        factIds = idsOf(row[ResumeLineTable.factIds]),
        style = styleOf(row[ResumeLineTable.style]),
    )

    private fun styleOf(key: String): ResumeLineWritingStyle =
        ResumeLineWritingStyle.keyed(key) ?: error("A stored resume line names a style the domain does not know")

    private fun templateOf(key: String): ResumeTemplate =
        ResumeTemplate.keyed(key) ?: error("A stored resume names a template the domain does not know")

    override fun toString(): String = "ResumeRowMapper"

    private companion object {
        // Items of a text column are split on a line break, so a skill never keeps one: it becomes a space.
        const val SEPARATOR = "\n"

        fun skillsText(skills: List<String>): String = skills.joinToString(SEPARATOR) { it.replace(SEPARATOR, " ") }

        fun skillsOf(text: String): List<String> = text.takeUnless { it.isEmpty() }?.split(SEPARATOR).orEmpty()

        fun idsText(ids: Iterable<Uuid>): String = ids.joinToString(SEPARATOR)

        fun idsOf(text: String): List<Uuid> = text.split(SEPARATOR).filter { it.isNotEmpty() }.map { stored ->
            checkNotNull(Uuid.parseOrNull(stored)) { "A stored fact id is not a uuid" }
        }
    }
}
