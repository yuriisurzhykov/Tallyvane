package tallyvane.resume.domain.line

/**
 * Decides whether a text of a resume line may be kept, given the facts it cites. Nothing the line states may be missing
 * from those facts: every number and every technology the line names must be one the cited facts give.
 *
 * The text may not be blank and may not be longer than [LONGEST_TEXT] characters. Technology names are those of all
 * facts, so a line that names a technology of another fact, without citing that fact, is refused.
 */
public class ResumeLineFactVerificationPolicy {
    private val reader = ResumeTextReader()

    /**
     * Whether [text] holds for the facts it cites, [citedFacts], given every fact of the person, [allFacts].
     */
    public fun accept(text: String, citedFacts: List<ResumeSourceFact>, allFacts: List<ResumeSourceFact>): Boolean =
        isWritten(text) && numbersHeld(text, citedFacts) && technologiesHeld(text, citedFacts, allFacts)

    private fun isWritten(text: String): Boolean = text.isNotBlank() && text.length <= LONGEST_TEXT

    private fun numbersHeld(text: String, citedFacts: List<ResumeSourceFact>): Boolean {
        val given = citedFacts.flatMap { it.figures }
        return reader.figuresIn(text).all { (_, value) -> value in given }
    }

    private fun technologiesHeld(
        text: String,
        citedFacts: List<ResumeSourceFact>,
        allFacts: List<ResumeSourceFact>,
    ): Boolean {
        val cited = citedFacts.flatMap { it.technologies }
        val names = allFacts.flatMap { it.technologies }.distinct()
        return names.filter { reader.mentions(text, it) }
            .all { name -> cited.any { it.equals(name, ignoreCase = true) } }
    }

    override fun toString(): String = "ResumeLineFactVerificationPolicy"

    private companion object {
        const val LONGEST_TEXT = 250
    }
}
