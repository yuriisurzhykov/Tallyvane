package tallyvane.resume.infrastructure.persistence.document

import kotlinx.serialization.json.Json
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import kotlin.uuid.Uuid

/**
 * Turns a resume document into the JSON text a copy keeps, and the text back into the document.
 *
 * The JSON is shaped only by the stored classes of this package, so a change in the domain never changes what a copy
 * already keeps. A stored template or style key the domain does not know means a broken copy, and it fails.
 */
internal class ResumeDocumentJsonMapper {
    private val json = Json

    /**
     * The JSON text that keeps [document].
     */
    fun textOf(document: ResumeDocument): String =
        json.encodeToString(StoredResumeDocument.serializer(), storedOf(document))

    /**
     * The document kept as the JSON text [text].
     */
    fun documentOf(text: String): ResumeDocument =
        documentFrom(json.decodeFromString(StoredResumeDocument.serializer(), text))

    private fun storedOf(document: ResumeDocument): StoredResumeDocument = StoredResumeDocument(
        header = headerStoredOf(document.header),
        headline = document.headline,
        skills = document.skills,
        sections = document.sections.map { sectionStoredOf(it) },
        template = document.template.key,
    )

    private fun headerStoredOf(header: ResumeHeaderContacts): StoredResumeHeader = StoredResumeHeader(
        name = header.name,
        email = header.email,
        phone = header.phone,
        city = header.city,
        address = header.address,
        github = header.github,
        linkedin = header.linkedin,
    )

    private fun sectionStoredOf(section: ResumeSection): StoredResumeSection = StoredResumeSection(
        id = section.id.toString(),
        workplaceId = section.workplaceId?.toString(),
        heading = section.heading,
        period = section.period,
        lines = section.lines.map { lineStoredOf(it) },
    )

    private fun lineStoredOf(line: ResumeLine): StoredResumeLine = StoredResumeLine(
        id = line.id.toString(),
        text = line.text,
        factIds = line.factIds.map { it.toString() },
        style = line.style.key,
    )

    private fun documentFrom(stored: StoredResumeDocument): ResumeDocument = ResumeDocument(
        header = headerFrom(stored.header),
        headline = stored.headline,
        skills = stored.skills,
        sections = stored.sections.map { sectionFrom(it) },
        template = ResumeTemplate.keyed(stored.template)
            ?: error("A stored resume copy names a template the domain does not know"),
    )

    private fun headerFrom(stored: StoredResumeHeader): ResumeHeaderContacts = ResumeHeaderContacts(
        name = stored.name,
        email = stored.email,
        phone = stored.phone,
        city = stored.city,
        address = stored.address,
        github = stored.github,
        linkedin = stored.linkedin,
    )

    private fun sectionFrom(stored: StoredResumeSection): ResumeSection = ResumeSection(
        id = uuidOf(stored.id),
        workplaceId = stored.workplaceId?.let { uuidOf(it) },
        heading = stored.heading,
        period = stored.period,
        lines = stored.lines.map { lineFrom(it) },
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

    override fun toString(): String = "ResumeDocumentJsonMapper"
}
