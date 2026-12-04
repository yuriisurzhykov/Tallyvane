package tallyvane.experience.application.model

import tallyvane.experience.domain.fact.ProposedExperienceFact
import kotlin.uuid.Uuid

/**
 * The ids already promised for some proposals, so that the facts they become are kept under them. A proposal is told
 * apart by which one it is, not by what it says: the same thing may be said of two places.
 */
public class IssuedExperienceFactIds(private val issued: List<Pair<ProposedExperienceFact, Uuid>>) {
    /**
     * The id promised for [proposed], or null when none was.
     */
    public fun idOf(proposed: ProposedExperienceFact): Uuid? = issued.firstOrNull { it.first === proposed }?.second

    override fun equals(other: Any?): Boolean = other is IssuedExperienceFactIds && other.issued == issued

    override fun hashCode(): Int = issued.hashCode()

    override fun toString(): String = "IssuedExperienceFactIds(${issued.size})"
}
