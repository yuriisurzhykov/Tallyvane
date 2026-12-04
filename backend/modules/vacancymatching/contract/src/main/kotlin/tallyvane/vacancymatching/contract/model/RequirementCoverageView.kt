package tallyvane.vacancymatching.contract.model

import kotlin.uuid.Uuid

/**
 * The coverage of one requirement as the other modules read it. [level] is one of `present`, `partial`, `missing`,
 * `never_had`; [priority] is `required` or `nice_to_have`. The [note] is text the model wrote.
 */
public class RequirementCoverageView(
    public val requirementId: Uuid,
    public val priority: String,
    public val level: String,
    public val factIds: List<Uuid>,
    public val note: String?,
) {
    override fun equals(other: Any?): Boolean = other is RequirementCoverageView &&
        other.requirementId == requirementId &&
        other.priority == priority &&
        other.level == level &&
        other.factIds == factIds &&
        other.note == note

    override fun hashCode(): Int = listOf(requirementId, priority, level, factIds, note).hashCode()

    override fun toString(): String = "RequirementCoverageView($requirementId, $level)"
}
