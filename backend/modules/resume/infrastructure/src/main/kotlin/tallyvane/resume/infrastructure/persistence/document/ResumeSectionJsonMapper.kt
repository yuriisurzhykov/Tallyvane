package tallyvane.resume.infrastructure.persistence.document

import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import kotlin.uuid.Uuid

/**
 * Turns a section of a resume document, and the lines of it, into the stored classes and back.
 *
 * The stored shape is the one of [StoredResumeSection] and [StoredResumeLine], so a change in the domain never changes
 * what a copy already keeps. A stored line style the domain does not know means a broken copy, and it fails.
 */
internal class ResumeSectionJsonMapper {
    /**
     * The stored shape of [section].
     */
    fun storedOf(section: ResumeSection): StoredResumeSection = StoredResumeSection(
        id = section.id.toString(),
        workplaceId = section.workplaceId?.toString(),
        heading = section.heading,
        period = section.period,
        lines = section.lines.map { lineStoredOf(it) },
    )

    /**
     * The section of the stored shape [stored].
     */
    fun sectionFrom(stored: StoredResumeSection): ResumeSection = ResumeSection(
        id = uuidOf(stored.id),
        workplaceId = stored.workplaceId?.let { uuidOf(it) },
        heading = stored.heading,
        period = stored.period,
        lines = stored.lines.map { lineFrom(it) },
    )

    private fun lineStoredOf(line: ResumeLine): StoredResumeLine = StoredResumeLine(
        id = line.id.toString(),
        text = line.text,
        factIds = line.factIds.map { it.toString() },
        style = line.style.key,
    )

    private fun lineFrom(stored: StoredResumeLine): ResumeLine = ResumeLine(
        id = uuidOf(stored.id),
        text = stored.text,
        factIds = stored.factIds.map { uuidOf(it) },
        style = ResumeLineWritingStyle.keyed(stored.style)
            ?: error("A stored resume copy names a line style the domain does not know"),
    )

    private fun uuidOf(text: String): Uuid =
        Uuid.parseOrNull(text) ?: error("A stored resume copy holds an id that is not a uuid")

    override fun toString(): String = "ResumeSectionJsonMapper"
}
