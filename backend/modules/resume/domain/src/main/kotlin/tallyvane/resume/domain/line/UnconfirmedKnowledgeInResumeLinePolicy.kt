package tallyvane.resume.domain.line

/**
 * Finds what a new text of a resume line says and no fact of the person says: a number nobody gave, or a known name
 * (a skill or a technology) nobody named. Such a line is kept only after the person confirms it as new experience.
 *
 * Numbers and names are read by [ResumeTextReader], the same way the experience module reads them.
 */
public class UnconfirmedKnowledgeInResumeLinePolicy {
    private val reader = ResumeTextReader()

    /**
     * What [newText] says that [allFacts] do not: the numbers as written in the text, then the names from [knownNames]
     * in their order. Empty when every number and every name is confirmed by a fact.
     */
    public fun findUnconfirmed(
        newText: String,
        allFacts: List<ResumeSourceFact>,
        knownNames: List<String>,
    ): List<String> {
        val numbers = reader.figuresIn(newText).filter { (_, value) -> allFacts.none { value in it.figures } }
        val names = knownNames.filter { name -> reader.mentions(newText, name) && unnamedInFacts(name, allFacts) }
        return (numbers.map { (text, _) -> text } + names).distinct()
    }

    private fun unnamedInFacts(name: String, allFacts: List<ResumeSourceFact>): Boolean = allFacts.none { fact ->
        reader.mentions(fact.englishText, name) || fact.technologies.any { it.equals(name.trim(), ignoreCase = true) }
    }

    override fun toString(): String = "UnconfirmedKnowledgeInResumeLinePolicy"
}
