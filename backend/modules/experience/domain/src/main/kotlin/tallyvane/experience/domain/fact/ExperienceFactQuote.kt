package tallyvane.experience.domain.fact

import tallyvane.experience.domain.entry.TextFragmentPosition
import kotlin.uuid.Uuid

/**
 * An exact fragment of an entry that proves a fact, and where in the entry it stands.
 */
public class ExperienceFactQuote(
    public val entryId: Uuid,
    public val fragment: String,
    public val position: TextFragmentPosition,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceFactQuote &&
        other.entryId == entryId &&
        other.fragment == fragment &&
        other.position == position

    override fun hashCode(): Int = listOf(entryId, fragment, position).hashCode()

    override fun toString(): String = "ExperienceFactQuote($entryId, ${fragment.length} characters)"
}
