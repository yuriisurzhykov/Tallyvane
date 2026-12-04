package tallyvane.experience.domain.fact

import kotlin.uuid.Uuid

/**
 * What a proposal does not say about the fact it may become: its id, the workplace it belongs to, and the slugs
 * of the skills the product knows.
 */
public class FactContext(public val id: Uuid, public val workplaceId: Uuid?, public val knownSkills: Set<String>) {
    override fun equals(other: Any?): Boolean = other is FactContext &&
        other.id == id &&
        other.workplaceId == workplaceId &&
        other.knownSkills == knownSkills

    override fun hashCode(): Int = listOf(id, workplaceId, knownSkills).hashCode()

    override fun toString(): String = "FactContext($id, knownSkills=${knownSkills.size})"
}
