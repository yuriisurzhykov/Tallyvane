package tallyvane.resume.application.flow

import tallyvane.platform.kernel.IdGenerator
import tallyvane.resume.application.model.writing.WrittenResumeLineView
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineFactVerificationPolicy
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.line.ResumeSourceFact
import tallyvane.resume.domain.line.TemplatedResumeLinePolicy
import kotlin.uuid.Uuid

/**
 * Turns what the model wrote into resume lines. A written line is kept only when the facts it cites hold it; a fact
 * no kept line covers gets a templated line from its own English text, so every selected fact is said once. Each line
 * comes with the workplace of the fact it was placed under.
 */
public class ResumeLineWritingFlow(private val ids: IdGenerator) {
    private val verification = ResumeLineFactVerificationPolicy()
    private val templated = TemplatedResumeLinePolicy()

    /**
     * The lines of [selected] in their order, each paired with the workplace it belongs under, from what the model
     * wrote. [allFacts] are every fact of the person, which the verification needs for technology names.
     */
    public fun placementsOf(
        selected: List<ResumeSourceFact>,
        allFacts: List<ResumeSourceFact>,
        written: List<WrittenResumeLineView>,
    ): List<Pair<Uuid?, ResumeLine>> {
        val accepted = written.mapNotNull { acceptedOf(it, selected, allFacts) }
        return placedOn(selected, accepted)
    }

    private fun acceptedOf(
        line: WrittenResumeLineView,
        selected: List<ResumeSourceFact>,
        allFacts: List<ResumeSourceFact>,
    ): ResumeLine? {
        val cited = selected.filter { it.id in line.factIds }
        val holds = cited.isNotEmpty() && verification.accept(line.text, cited, allFacts)
        return if (holds) {
            ResumeLine(ids.next(), line.text.trim(), cited.map { it.id }, ResumeLineWritingStyle.RewrittenByModel)
        } else {
            null
        }
    }

    private fun placedOn(selected: List<ResumeSourceFact>, accepted: List<ResumeLine>): List<Pair<Uuid?, ResumeLine>> {
        val placed = mutableSetOf<Uuid>()
        return selected.mapNotNull { fact ->
            val covering = accepted.firstOrNull { fact.id in it.factIds }
            when {
                covering == null -> fact.workplaceId to templatedOf(fact)
                placed.add(covering.id) -> fact.workplaceId to covering
                else -> null
            }
        }
    }

    private fun templatedOf(fact: ResumeSourceFact): ResumeLine =
        ResumeLine(ids.next(), templated.compose(fact), listOf(fact.id), ResumeLineWritingStyle.Templated)

    override fun toString(): String = "ResumeLineWritingFlow"
}
