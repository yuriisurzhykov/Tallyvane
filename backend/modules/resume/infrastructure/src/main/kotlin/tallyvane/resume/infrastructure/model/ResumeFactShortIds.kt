package tallyvane.resume.infrastructure.model

import tallyvane.resume.domain.line.ResumeSourceFact
import kotlin.uuid.Uuid

/**
 * Gives the facts of one request short ids the model can cite, such as "f1", and maps the model's citations back to
 * the ids of the domain. A citation that names no fact of this request is dropped, and so is a citation beyond the cap
 * on facts per line. Only what the spec needs leaves here: no quote, no workplace and no database id.
 */
internal class ResumeFactShortIds(private val facts: List<ResumeSourceFact>) {
    private val factIdByShortId: Map<String, Uuid> = facts.indices.associate { shortIdOf(it) to facts[it].id }

    /**
     * The facts as the spec takes them, in the order of the request.
     */
    fun factInputs(): List<ResumeFactModelInput> = facts.mapIndexed { index, fact ->
        ResumeFactModelInput(
            shortIdOf(index),
            fact.category,
            fact.englishText,
            fact.technologies,
            fact.figures,
        )
    }

    /**
     * The ids of the facts that the model cited by [shortIds], first ones first, each once.
     */
    fun idsOf(shortIds: List<String>): List<Uuid> =
        shortIds.take(MAX_FACTS_PER_LINE).mapNotNull { factIdByShortId[it] }.distinct()

    private fun shortIdOf(index: Int): String = "f${index + 1}"

    override fun toString(): String = "ResumeFactShortIds(${facts.size})"

    private companion object {
        const val MAX_FACTS_PER_LINE = 10
    }
}
