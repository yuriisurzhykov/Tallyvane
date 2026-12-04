package tallyvane.vacancymatching.domain.coverage

import kotlin.uuid.Uuid

/**
 * How one requirement of a vacancy stands against a person's experience: its level, the facts that prove it, the note
 * the model wrote, and whether the person has already answered a question about it.
 *
 * A coverage is a value; a change returns a new one. The [note] is text the model wrote, so it never appears in
 * [toString].
 */
@Suppress("LongParameterList") // A coverage is these six facts, and each one is named where it is read.
public class RequirementCoverage(
    public val requirementId: Uuid,
    public val priority: RequirementCoveragePriority,
    public val level: RequirementCoverageLevel,
    public val factIds: List<Uuid>,
    public val note: String?,
    public val answered: Boolean,
) {
    /**
     * Whether the requirement is fully proven, which is the [RequirementCoverageLevel.Present] level.
     */
    public fun isClosed(): Boolean = level == RequirementCoverageLevel.Present

    /**
     * Whether a question about this requirement is still owed: it is not closed and the person has not answered yet.
     */
    public fun needsQuestion(): Boolean = !isClosed() && !answered

    /**
     * This requirement taking the evaluation [proposed], marked as answered by the person.
     */
    public fun answeredAs(proposed: RequirementCoverage): RequirementCoverage = evaluatedAs(proposed, true)

    /**
     * This requirement taking the evaluation [proposed]. It stays answered once it was, and it becomes answered when
     * [proposed] is answered too, so a never-had found by a remembered topic is not asked about again.
     */
    public fun refreshedWith(proposed: RequirementCoverage): RequirementCoverage =
        evaluatedAs(proposed, answered || proposed.answered)

    /**
     * This requirement as the person declared it: never had, with no facts, and answered.
     */
    public fun declined(): RequirementCoverage = RequirementCoverage(
        requirementId,
        priority,
        RequirementCoverageLevel.NeverHad,
        emptyList(),
        null,
        true,
    )

    private fun evaluatedAs(proposed: RequirementCoverage, isAnswered: Boolean): RequirementCoverage =
        RequirementCoverage(requirementId, priority, proposed.level, proposed.factIds, proposed.note, isAnswered)

    override fun equals(other: Any?): Boolean = other is RequirementCoverage &&
        other.requirementId == requirementId &&
        other.priority == priority &&
        other.level == level &&
        other.factIds == factIds &&
        other.note == note &&
        other.answered == answered

    override fun hashCode(): Int = listOf(requirementId, priority, level, factIds, note, answered).hashCode()

    override fun toString(): String = "RequirementCoverage($requirementId, $level)"
}
