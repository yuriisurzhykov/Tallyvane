package tallyvane.resume.application.flow

import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Reads what a [Resume] holds, since a resume keeps its state to itself and tells it only through [Resume.writeTo].
 * One reader reads one resume; it keeps what it was told until the read is done.
 */
internal class ResumeStateReader : Resume.Record {
    private val headers = mutableListOf<ResumeState>()
    private val sections = mutableListOf<ResumeSection>()

    /**
     * The state of [resume] as it stands.
     */
    fun stateOf(resume: Resume): ResumeState {
        resume.writeTo(this)
        val header = headers.single()
        return ResumeState(header.headline, header.skills, header.template, header.builtAt, sections.toList())
    }

    @Suppress("LongParameterList") // A resume has these parts, and a record is told all of them at once.
    override fun resume(
        key: ResumeKey,
        headline: String,
        skills: List<String>,
        template: ResumeTemplate,
        builtAt: Instant,
        frozenAt: Instant?,
    ) {
        headers += ResumeState(headline, skills, template, builtAt, emptyList())
    }

    override fun section(ordinal: Int, section: ResumeSection) {
        sections += section
    }

    override fun line(sectionId: Uuid, ordinal: Int, line: ResumeLine) = Unit

    override fun toString(): String = "ResumeStateReader"
}
