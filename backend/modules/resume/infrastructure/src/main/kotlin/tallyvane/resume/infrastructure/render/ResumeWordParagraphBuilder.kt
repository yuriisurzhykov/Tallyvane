package tallyvane.resume.infrastructure.render

import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordParagraphStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts

/**
 * Turns a resume document into the paragraphs of a Word file, in the order the resume screen shows them.
 *
 * Empty and missing values make no paragraph, and every text passes through the sanitizer first, so the file never
 * holds a character that breaks it.
 */
internal class ResumeWordParagraphBuilder(private val sanitizer: XmlTextSanitizer) {
    /**
     * The paragraphs of [document]: name, headline, contacts, skills, then the experience with each section.
     */
    fun paragraphsOf(document: ResumeDocument): List<WordDocumentParagraph> = listOfNotNull(
        paragraph(document.header.name, WordParagraphStyle.Title),
        paragraph(document.headline, WordParagraphStyle.Body),
        paragraph(contactLine(document.header), WordParagraphStyle.Body),
    ) + skillParagraphs(document.skills) + experienceParagraphs(document.sections)

    private fun contactLine(header: ResumeHeaderContacts): String = listOf(
        header.email,
        header.phone,
        header.city,
        header.address,
        header.github,
        header.linkedin,
    ).map { clean(it) }.filter { it.isNotEmpty() }.joinToString(CONTACT_SEPARATOR)

    private fun skillParagraphs(skills: List<String>): List<WordDocumentParagraph> {
        val joined = skills.map { clean(it) }.filter { it.isNotEmpty() }.joinToString(SKILL_SEPARATOR)
        return if (joined.isEmpty()) {
            emptyList()
        } else {
            listOf(
                WordDocumentParagraph(SKILLS_HEADING, WordParagraphStyle.Heading),
                WordDocumentParagraph(joined, WordParagraphStyle.Body),
            )
        }
    }

    private fun experienceParagraphs(sections: List<ResumeSection>): List<WordDocumentParagraph> {
        val body = sections.flatMap { sectionParagraphs(it) }
        return if (body.isEmpty()) {
            emptyList()
        } else {
            listOf(WordDocumentParagraph(EXPERIENCE_HEADING, WordParagraphStyle.Heading)) + body
        }
    }

    private fun sectionParagraphs(section: ResumeSection): List<WordDocumentParagraph> = listOfNotNull(
        paragraph(section.heading, WordParagraphStyle.Heading),
        paragraph(section.period, WordParagraphStyle.Body),
    ) + section.lines.mapNotNull { paragraph(it.text, WordParagraphStyle.Bullet) }

    private fun paragraph(text: String?, style: WordParagraphStyle): WordDocumentParagraph? {
        val cleaned = clean(text)
        return if (cleaned.isEmpty()) null else WordDocumentParagraph(cleaned, style)
    }

    private fun clean(text: String?): String = sanitizer.sanitize(text.orEmpty()).trim()

    override fun toString(): String = "ResumeWordParagraphBuilder"

    private companion object {
        const val CONTACT_SEPARATOR = " · "
        const val SKILL_SEPARATOR = ", "
        const val SKILLS_HEADING = "Skills"
        const val EXPERIENCE_HEADING = "Experience"
    }
}
