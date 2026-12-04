package tallyvane.resume.application.model.screen

/**
 * One template a person may choose for the resume: its key, whether applicant tracking systems read it, and whether it
 * is the one chosen now.
 */
public class ResumeTemplateChoiceView(
    public val name: String,
    public val suitsAts: Boolean,
    public val chosen: Boolean,
) {
    override fun equals(other: Any?): Boolean = other is ResumeTemplateChoiceView &&
        other.name == name &&
        other.suitsAts == suitsAts &&
        other.chosen == chosen

    override fun hashCode(): Int = listOf(name, suitsAts, chosen).hashCode()

    override fun toString(): String = "ResumeTemplateChoiceView($name)"
}
