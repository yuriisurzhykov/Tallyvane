package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.TextFragmentPosition
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An entry as a person reads it again: their words, and where in them the facts quote.
 */
public class ExperienceEntryTextView(
    public val id: Uuid,
    public val saidAt: Instant,
    public val channel: String,
    public val words: String,
    public val highlights: List<TextFragmentPosition>,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceEntryTextView &&
        other.id == id &&
        other.saidAt == saidAt &&
        other.channel == channel &&
        other.words == words &&
        other.highlights == highlights

    override fun hashCode(): Int = listOf(id, saidAt, channel, words, highlights).hashCode()

    override fun toString(): String = "ExperienceEntryTextView($id, highlights=${highlights.size})"
}
