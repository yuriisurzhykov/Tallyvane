package tallyvane.resume.domain.snapshot

import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate

/**
 * Everything that goes into a resume file: the header, the headline, the skills, the sections and the template. A file
 * is made from this value on each download, and a sent resume keeps one as its copy.
 */
public class ResumeDocument(
    public val header: ResumeHeaderContacts,
    public val headline: String,
    public val skills: List<String>,
    public val sections: List<ResumeSection>,
    public val template: ResumeTemplate,
) {
    /**
     * The text of every line in the order of the sections, which is what a file must show in that same order.
     */
    public fun lines(): List<String> = sections.flatMap { section -> section.lines.map { it.text } }

    override fun equals(other: Any?): Boolean = other is ResumeDocument &&
        other.header == header &&
        other.headline == headline &&
        other.skills == skills &&
        other.sections == sections &&
        other.template == template

    override fun hashCode(): Int = listOf(header, headline, skills, sections, template).hashCode()

    override fun toString(): String = "ResumeDocument(${sections.size} sections, ${template.key})"
}
