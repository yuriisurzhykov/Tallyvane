package tallyvane.resume.application.model.screen

/**
 * The resume of a vacancy as the person sees it: the headline, the skills, the sections, the templates to choose from,
 * and whether the resume is frozen because the application was sent.
 */
public class ResumeScreenView(
    public val headline: String,
    public val skills: List<String>,
    public val sections: List<ResumeSectionView>,
    public val templates: List<ResumeTemplateChoiceView>,
    public val frozen: Boolean,
) {
    override fun equals(other: Any?): Boolean = other is ResumeScreenView &&
        other.headline == headline &&
        other.skills == skills &&
        other.sections == sections &&
        other.templates == templates &&
        other.frozen == frozen

    override fun hashCode(): Int = listOf(headline, skills, sections, templates, frozen).hashCode()

    override fun toString(): String = "ResumeScreenView(${sections.size} sections, frozen=$frozen)"
}
