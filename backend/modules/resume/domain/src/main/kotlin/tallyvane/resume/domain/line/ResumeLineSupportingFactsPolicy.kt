package tallyvane.resume.domain.line

import kotlin.uuid.Uuid

/**
 * Finds the facts that back what a new text of a resume line says, where the facts the line already cites do not.
 * For each number and each known name the text says that the cited facts do not give, it takes the first fact in the
 * given order that gives it, so a line gains only the facts it needs.
 *
 * Numbers and names are read by [ResumeTextReader], and names count the same way
 * [UnconfirmedKnowledgeInResumeLinePolicy] counts them. The known names are the vocabulary of this policy, given once
 * when it is built.
 */
public class ResumeLineSupportingFactsPolicy(private val knownNames: List<String>) {
    private val reader = ResumeTextReader()

    /**
     * The ids of the facts of [allFacts] that back what [newText] says and [citedFacts] do not, in the order the
     * numbers and names appear, without repeats. A number or a name that no fact gives adds nothing.
     */
    public fun supportingFactIds(
        newText: String,
        citedFacts: List<ResumeSourceFact>,
        allFacts: List<ResumeSourceFact>,
    ): List<Uuid> {
        val numbers = reader.figuresIn(newText)
            .map { (_, value) -> value }
            .filter { value -> citedFacts.none { value in it.figures } }
        val names = knownNames.filter { name ->
            reader.mentions(newText, name) && citedFacts.none { reader.namesFact(it, name) }
        }
        val byNumber = numbers.mapNotNull { value -> allFacts.firstOrNull { value in it.figures }?.id }
        val byName = names.mapNotNull { name -> allFacts.firstOrNull { reader.namesFact(it, name) }?.id }
        return (byNumber + byName).distinct()
    }

    override fun toString(): String = "ResumeLineSupportingFactsPolicy(${knownNames.size} names)"
}
