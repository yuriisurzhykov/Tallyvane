package tallyvane.resume.domain.resume

import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The resume one person builds for one vacancy: the headline, the skills, the sections of experience and the template
 * they chose. It is built from facts, then kept while the person edits it, and frozen once the application is sent.
 *
 * Once frozen, nothing changes: every edit gives null, and a frozen resume is never rebuilt. The state leaves only
 * through [writeTo].
 */
@Suppress("TooManyFunctions") // A resume is one aggregate; each change a person or an event makes is one of its acts.
public class Resume private constructor(
    private val key: ResumeKey,
    private val content: ResumeContent,
    private val template: ResumeTemplate,
    private val builtAt: Instant,
    private val frozenAt: Instant?,
) {
    public fun isOf(account: Uuid): Boolean = key.account == account

    public fun isFrozen(): Boolean = frozenAt != null

    /**
     * The line with the id [lineId], or null when this resume has no such line.
     */
    public fun lineOf(lineId: Uuid): ResumeLine? = content.sections.flatMap { it.lines }.firstOrNull { it.id == lineId }

    /**
     * This resume with [line] in place of the line of the same id, or null when the resume is frozen or has no such
     * line. The caller passes the line as the person edited it.
     */
    public fun lineEdited(line: ResumeLine): Resume? = if (isFrozen() || lineOf(line.id) == null) {
        null
    } else {
        withContent(ResumeContent(content.headline, content.skills, content.sections.map { it.withLine(line) }))
    }

    /**
     * This resume rebuilt from [content] at [at], or null when the resume is frozen. The template stays. Lines the
     * person edited survive: see [ResumeSection.rebuiltOver]. A section the fresh content no longer has keeps only its
     * edited lines, at the end, so the person never loses a line they wrote.
     */
    public fun rebuiltWith(content: ResumeContent, at: Instant): Resume? = if (isFrozen()) {
        null
    } else {
        val sections = ResumeSectionMerge(this.content.sections).merge(content.sections)
        Resume(key, ResumeContent(content.headline, content.skills, sections), template, at, null)
    }

    /**
     * This resume in [chosen] template, or null when the resume is frozen.
     */
    public fun templateChosen(chosen: ResumeTemplate): Resume? =
        if (isFrozen()) null else Resume(key, content, chosen, builtAt, frozenAt)

    /**
     * This resume as the document a file shows: the header [header], the headline, the skills, the sections and the
     * template it is in now.
     */
    public fun documentWith(header: ResumeHeaderContacts): ResumeDocument =
        ResumeDocument(header, content.headline, content.skills, content.sections, template)

    /**
     * This resume frozen at [at]: the application it was built for has been sent.
     */
    public fun frozen(at: Instant): Resume = Resume(key, content, template, builtAt, at)

    /**
     * This resume with the freeze lifted, so that it can be edited again.
     */
    public fun unfrozen(): Resume = Resume(key, content, template, builtAt, null)

    /**
     * Tells [record] the resume, then each section in its order, then each line of the section in its order.
     */
    public fun writeTo(record: Record) {
        record.resume(key, content.headline, content.skills, template, builtAt, frozenAt)
        content.sections.forEachIndexed { ordinal, section ->
            record.section(ordinal, section)
            section.lines.forEachIndexed { lineOrdinal, line -> record.line(section.id, lineOrdinal, line) }
        }
    }

    private fun withContent(changed: ResumeContent): Resume = Resume(key, changed, template, builtAt, frozenAt)

    override fun equals(other: Any?): Boolean = other is Resume &&
        other.key == key &&
        other.content == content &&
        other.template == template &&
        other.builtAt == builtAt &&
        other.frozenAt == frozenAt

    override fun hashCode(): Int = listOf(key, content, template, builtAt, frozenAt).hashCode()

    override fun toString(): String = "Resume($key, ${template.key})"

    /**
     * Whoever keeps a resume. Sections are told whole, with their ids; each line is told with the id of its section and
     * its place in that section.
     */
    public interface Record {
        @Suppress("LongParameterList") // A resume has these parts, and a record is told all of them at once.
        public fun resume(
            key: ResumeKey,
            headline: String,
            skills: List<String>,
            template: ResumeTemplate,
            builtAt: Instant,
            frozenAt: Instant?,
        )

        public fun section(ordinal: Int, section: ResumeSection)

        public fun line(sectionId: Uuid, ordinal: Int, line: ResumeLine)
    }

    public companion object {
        /**
         * A resume just built from facts: in the [ResumeTemplate.Plain] template and not frozen.
         */
        public fun built(key: ResumeKey, content: ResumeContent, at: Instant): Resume =
            Resume(key, content, ResumeTemplate.Plain, at, null)

        /**
         * A resume storage kept, with its template and freeze as they were saved.
         */
        @Suppress("LongParameterList") // The parts of a resume, as storage kept them.
        public fun restore(
            key: ResumeKey,
            content: ResumeContent,
            template: ResumeTemplate,
            builtAt: Instant,
            frozenAt: Instant?,
        ): Resume = Resume(key, content, template, builtAt, frozenAt)
    }
}
