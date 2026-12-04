package tallyvane.resume.domain.line

import kotlin.uuid.Uuid

/**
 * Chooses which facts of the person a resume may show, so that each workplace keeps only its best facts.
 *
 * Facts that support a required requirement come first, then facts that support a nice-to-have one, then the rest;
 * inside each group the newest comes first. A fact that only says the person worked at a place is never chosen: the
 * owner decided it is not a bullet of a resume.
 */
public class ResumeFactSelectionPolicy {
    /**
     * The facts to show from [facts], at most [limitPerWorkplace] for each workplace, in the order they were chosen.
     */
    public fun select(
        supports: List<ResumeRequirementSupport>,
        facts: List<ResumeSourceFact>,
        limitPerWorkplace: Int,
    ): List<ResumeSourceFact> {
        val required = idsOf(supports, ResumeRequirementImportance.Required)
        val wanted = idsOf(supports, ResumeRequirementImportance.NiceToHave)
        val ranked = facts
            .filterNot { it.category == WORKPLACE_CATEGORY }
            .sortedWith(compareBy<ResumeSourceFact> { rankOf(it.id, required, wanted) }.thenByDescending { it.saidAt })
        return ranked.fold(emptyList<ResumeSourceFact>()) { chosen, fact ->
            if (chosen.count { it.workplaceId == fact.workplaceId } < limitPerWorkplace) chosen + fact else chosen
        }
    }

    private fun idsOf(supports: List<ResumeRequirementSupport>, importance: ResumeRequirementImportance): Set<Uuid> =
        supports.filter { it.importance == importance }.flatMap { it.factIds }.toSet()

    private fun rankOf(id: Uuid, required: Set<Uuid>, wanted: Set<Uuid>): Int = when {
        id in required -> 0
        id in wanted -> 1
        else -> 2
    }

    override fun toString(): String = "ResumeFactSelectionPolicy"

    private companion object {
        // The key of the experience category `Workplace`: a fact that only says the person worked at a place.
        const val WORKPLACE_CATEGORY = "workplace"
    }
}
