package tallyvane.vacancymatching.domain.comparison

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * When a comparison was made: the experience revision it read, the moment it was made, and the ids of every living
 * fact it saw. The seen ids tell a later comparison which facts are new and which have gone.
 */
public class ComparisonStamp(
    public val experienceRevision: Long,
    public val at: Instant,
    public val seenFactIds: Set<Uuid>,
) {
    override fun equals(other: Any?): Boolean = other is ComparisonStamp &&
        other.experienceRevision == experienceRevision &&
        other.at == at &&
        other.seenFactIds == seenFactIds

    override fun hashCode(): Int = listOf(experienceRevision, at, seenFactIds).hashCode()

    override fun toString(): String = "ComparisonStamp($experienceRevision)"
}
