package tallyvane.resume.application.flow

import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.time.Instant

/**
 * What a resume holds, read out of it by [ResumeStateReader]: its headline and skills, the template, the moment it was
 * built and its sections in their order.
 */
internal class ResumeState(
    val headline: String,
    val skills: List<String>,
    val template: ResumeTemplate,
    val builtAt: Instant,
    val sections: List<ResumeSection>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeState &&
        other.headline == headline &&
        other.skills == skills &&
        other.template == template &&
        other.builtAt == builtAt &&
        other.sections == sections

    override fun hashCode(): Int = listOf(headline, skills, template, builtAt, sections).hashCode()

    override fun toString(): String = "ResumeState(${sections.size} sections)"
}
