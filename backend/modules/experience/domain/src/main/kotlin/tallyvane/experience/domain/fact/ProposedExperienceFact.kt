package tallyvane.experience.domain.fact

/**
 * What a reader of the words says the person said. Nothing in it is believed until
 * [FactQuoteVerificationPolicy] finds its quotes in the words.
 */
@Suppress("LongParameterList") // The parts of a proposal, as a reader gives them together.
public class ProposedExperienceFact(
    public val category: ExperienceFactCategory,
    public val englishText: String,
    public val quotes: List<String>,
    public val figures: List<Double>,
    public val technologies: List<String>,
    public val skills: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is ProposedExperienceFact &&
        other.category == category &&
        other.englishText == englishText &&
        other.quotes == quotes &&
        other.figures == figures &&
        other.technologies == technologies &&
        other.skills == skills

    override fun hashCode(): Int = listOf(category, englishText, quotes, figures, technologies, skills).hashCode()

    override fun toString(): String = "ProposedExperienceFact($category, quotes=${quotes.size})"
}
