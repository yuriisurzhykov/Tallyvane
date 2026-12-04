package tallyvane.resume.domain.resume

/**
 * What the resume says: the headline, the skills it lists and its sections of experience, in the order they are shown.
 */
public class ResumeContent(
    public val headline: String,
    public val skills: List<String>,
    public val sections: List<ResumeSection>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeContent &&
        other.headline == headline &&
        other.skills == skills &&
        other.sections == sections

    override fun hashCode(): Int = listOf(headline, skills, sections).hashCode()

    override fun toString(): String = "ResumeContent(${sections.size} sections)"
}
