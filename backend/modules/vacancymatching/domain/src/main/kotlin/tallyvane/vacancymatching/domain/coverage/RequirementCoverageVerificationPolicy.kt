package tallyvane.vacancymatching.domain.coverage

import kotlin.uuid.Uuid

/**
 * Checks what the model proposed against the requirements and the facts that exist, and turns it into one coverage
 * per requirement. The model is not trusted: an unknown or repeated fact id is dropped, a level without facts is
 * lowered to missing (and then keeps no facts), and a note is cut to [NOTE_LIMIT] characters.
 */
public class RequirementCoverageVerificationPolicy {
    /**
     * One coverage per requirement, in the order of [requirements]. Of several proposals for the same requirement the
     * first one wins, and a proposal for an unknown requirement is ignored.
     */
    public fun accept(
        requirements: List<RequirementToCover>,
        proposed: List<ProposedRequirementCoverage>,
        factIds: Set<Uuid>,
    ): List<RequirementCoverage> {
        val byRequirement = proposed.distinctBy { it.requirementId }.associateBy { it.requirementId }
        return requirements.map { requirement -> coverageOf(requirement, byRequirement[requirement.id], factIds) }
    }

    private fun coverageOf(
        requirement: RequirementToCover,
        proposal: ProposedRequirementCoverage?,
        factIds: Set<Uuid>,
    ): RequirementCoverage {
        val known = proposal?.factIds.orEmpty().filter { it in factIds }.distinct()
        val level = levelOf(proposal, known)
        val kept = if (level == RequirementCoverageLevel.Missing) emptyList() else known
        return RequirementCoverage(requirement.id, requirement.priority, level, kept, noteOf(proposal?.note), false)
    }

    private fun noteOf(note: String?): String? {
        val safe = note?.let { withoutUnsafeCharacters(it) } ?: return null
        val cut = safe.take(NOTE_LIMIT)
        val whole = if (cut.isNotEmpty() && cut.last().isHighSurrogate()) cut.dropLast(1) else cut
        return whole.ifBlank { null }
    }

    private fun withoutUnsafeCharacters(text: String): String = text.filterIndexed { index, _ -> isKept(text, index) }

    private fun isKept(text: String, index: Int): Boolean {
        val char = text[index]
        return when {
            char == '\n' || char == '\t' -> true
            char.isISOControl() -> false
            char.isHighSurrogate() -> index + 1 < text.length && text[index + 1].isLowSurrogate()
            char.isLowSurrogate() -> index > 0 && text[index - 1].isHighSurrogate()
            else -> true
        }
    }

    private fun levelOf(proposal: ProposedRequirementCoverage?, known: List<Uuid>): RequirementCoverageLevel {
        val level = proposal?.level ?: return RequirementCoverageLevel.Missing
        val isUnsupported = level == RequirementCoverageLevel.Missing || level == RequirementCoverageLevel.NeverHad
        return if (isUnsupported || known.isEmpty()) RequirementCoverageLevel.Missing else level
    }

    override fun toString(): String = "RequirementCoverageVerificationPolicy"

    private companion object {
        private const val NOTE_LIMIT = 200
    }
}
