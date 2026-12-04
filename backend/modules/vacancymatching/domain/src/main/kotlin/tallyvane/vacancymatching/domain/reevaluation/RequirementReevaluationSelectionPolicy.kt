package tallyvane.vacancymatching.domain.reevaluation

import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import kotlin.uuid.Uuid

/**
 * Chooses what the model evaluates again after the experience changed. A requirement is chosen when it is not present
 * yet, or when any of its supporting facts is gone. Nothing is chosen when no fact is new and no support is lost.
 */
public class RequirementReevaluationSelectionPolicy {
    /**
     * The selection for [coverages], given the [factIds] living now and the [seenFactIds] seen by the last comparison.
     * When any support was lost, every living fact is offered; otherwise the new facts and the facts that already
     * support the chosen requirements are offered.
     */
    public fun select(
        coverages: List<RequirementCoverage>,
        factIds: Set<Uuid>,
        seenFactIds: Set<Uuid>,
    ): RequirementReevaluationSelection {
        val fresh = factIds - seenFactIds
        val lostSupport = coverages.filter { coverage -> coverage.factIds.any { it !in factIds } }
        val lostIds = lostSupport.map { it.requirementId }.toSet()
        val chosen = coverages.filter { !it.isClosed() || it.requirementId in lostIds }
        if ((fresh.isEmpty() && lostSupport.isEmpty()) || chosen.isEmpty()) return nothing()
        val offered = if (lostSupport.isNotEmpty()) {
            factIds
        } else {
            fresh + chosen.flatMap { it.factIds }.filter { it in factIds }
        }
        return RequirementReevaluationSelection(chosen.map { it.requirementId }, offered)
    }

    private fun nothing(): RequirementReevaluationSelection = RequirementReevaluationSelection(emptyList(), emptySet())

    override fun toString(): String = "RequirementReevaluationSelectionPolicy"
}
