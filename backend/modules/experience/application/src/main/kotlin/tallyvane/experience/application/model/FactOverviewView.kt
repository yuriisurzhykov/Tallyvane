package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.fact.ExperienceFact
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A fact as a person sees it: what it is about, their own words that prove it, and when and how they said them.
 */
public class FactOverviewView(
    public val id: Uuid,
    public val category: String,
    public val quote: String,
    public val saidAt: Instant,
    public val channel: String,
) {
    override fun equals(other: Any?): Boolean = other is FactOverviewView &&
        other.id == id &&
        other.category == category &&
        other.quote == quote &&
        other.saidAt == saidAt &&
        other.channel == channel

    override fun hashCode(): Int = listOf(id, category, quote, saidAt, channel).hashCode()

    override fun toString(): String = "FactOverviewView($id, $category)"

    public companion object {
        /**
         * [fact] shown with its first quote, which stands in [entry].
         */
        public fun of(fact: ExperienceFact, entry: ExperienceEntry): FactOverviewView {
            val said = ExperienceFactSnapshot.of(fact)
            val heard = ExperienceEntrySnapshot.of(entry)
            return FactOverviewView(
                said.id,
                said.category.name.lowercase(),
                said.quotes.first().fragment,
                heard.saidAt,
                ExperienceEntryInputChannelNames().nameOf(heard.channel),
            )
        }
    }
}
