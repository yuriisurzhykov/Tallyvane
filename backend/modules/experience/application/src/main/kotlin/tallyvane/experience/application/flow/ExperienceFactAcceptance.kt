package tallyvane.experience.application.flow

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.PreparedExperienceRecording
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.FactContext
import tallyvane.experience.domain.fact.FactQuoteVerificationPolicy
import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.platform.kernel.IdGenerator
import kotlin.uuid.Uuid

/**
 * Chooses the facts one recording may add: those the quote policy accepts, none repeating an earlier one, no more
 * than twenty. A draft and the keeping of it follow these same rules.
 */
internal class ExperienceFactAcceptance(private val catalog: SkillCatalog, private val ids: IdGenerator) {
    private val policy = FactQuoteVerificationPolicy()

    /**
     * The facts that [proposals], each with its workplace, add to [live], under the ids [prepared] has promised.
     */
    fun accepted(
        prepared: PreparedExperienceRecording,
        live: List<ExperienceFact>,
        proposals: List<Pair<ProposedExperienceFact, Uuid?>>,
    ): List<ExperienceFact> {
        val skills = catalog.skills().map { it.slug }.toSet()
        return proposals.fold(emptyList()) { added, (proposed, workplaceId) ->
            val id = prepared.issuedFactIds.idOf(proposed) ?: ids.next()
            val fact = policy.accept(proposed, prepared.entry, FactContext(id, workplaceId, skills))
            val fresh = fact?.takeIf { candidate -> (live + added).none { isRepeat(candidate, it) } }
            if (added.size < MOST_FACTS) added + listOfNotNull(fresh) else added
        }
    }

    // The same text at the same workplace; a fact with no workplace repeats the same text wherever it is.
    private fun isRepeat(fact: ExperienceFact, earlier: ExperienceFact): Boolean {
        val said = ExperienceFactSnapshot.of(fact)
        val samePlace = said.workplaceId == null || said.workplaceId == ExperienceFactSnapshot.of(earlier).workplaceId
        return samePlace && earlier.says(said.text)
    }

    override fun toString(): String = "ExperienceFactAcceptance"

    private companion object {
        const val MOST_FACTS = 20
    }
}
