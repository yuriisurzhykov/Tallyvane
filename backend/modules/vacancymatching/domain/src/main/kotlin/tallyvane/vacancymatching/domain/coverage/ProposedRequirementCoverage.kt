package tallyvane.vacancymatching.domain.coverage

import kotlin.uuid.Uuid

/**
 * The coverage the model proposes for one requirement, before the rules check it. Its ids and its note are untrusted
 * until [RequirementCoverageVerificationPolicy] has accepted them.
 */
public class ProposedRequirementCoverage(
    public val requirementId: Uuid,
    public val level: RequirementCoverageLevel,
    public val factIds: List<Uuid>,
    public val note: String?,
) {
    override fun equals(other: Any?): Boolean = other is ProposedRequirementCoverage &&
        other.requirementId == requirementId &&
        other.level == level &&
        other.factIds == factIds &&
        other.note == note

    override fun hashCode(): Int = listOf(requirementId, level, factIds, note).hashCode()

    override fun toString(): String = "ProposedRequirementCoverage($requirementId, $level)"
}
