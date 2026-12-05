package tallyvane.resume.infrastructure.render

import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts

/**
 * Turns a resume document into the input of a Typst template, with the text cleaned the same way as in the Word file.
 *
 * Empty values are dropped here, so a template prints a value only when there is text to print.
 */
internal class TypstResumeInputBuilder(private val sanitizer: XmlTextSanitizer) {
    /**
     * The input for [document]: the name, the headline, the contact line, the skill line and the sections in order.
     */
    fun inputOf(document: ResumeDocument): TypstResumeInput = TypstResumeInput(
        name = clean(document.header.name),
        headline = clean(document.headline),
        contactLine = contactLine(document.header),
        skillLine = document.skills.mapNotNull(::cleanOrNull).joinToString(SKILL_SEPARATOR),
        sections = document.sections.map { section ->
            TypstResumeSection(
                heading = clean(section.heading),
                period = clean(section.period),
                lines = section.lines.mapNotNull { cleanOrNull(it.text) },
            )
        },
    )

    private fun contactLine(header: ResumeHeaderContacts): String = listOf(
        header.email,
        header.phone,
        header.city,
        header.address,
        header.github,
        header.linkedin,
    ).mapNotNull(::cleanOrNull).joinToString(CONTACT_SEPARATOR)

    private fun clean(text: String?): String = sanitizer.sanitize(text.orEmpty()).trim()

    private fun cleanOrNull(text: String?): String? = clean(text).takeIf { it.isNotEmpty() }

    override fun toString(): String = "TypstResumeInputBuilder"

    private companion object {
        const val CONTACT_SEPARATOR = " · "
        const val SKILL_SEPARATOR = ", "
    }
}
