package tallyvane.resume.domain.line

/**
 * Writes a line without the model: the English text of a fact, with a capital first letter and no full stop at the end.
 * Used when the model is not asked, or did not give back a line the rules accept.
 */
public class TemplatedResumeLinePolicy {
    /**
     * The line text for [fact]. Blanks at both ends are removed before the capital is set.
     */
    public fun compose(fact: ResumeSourceFact): String =
        fact.englishText.trim().trimEnd('.').replaceFirstChar { it.uppercaseChar() }

    override fun toString(): String = "TemplatedResumeLinePolicy"
}
