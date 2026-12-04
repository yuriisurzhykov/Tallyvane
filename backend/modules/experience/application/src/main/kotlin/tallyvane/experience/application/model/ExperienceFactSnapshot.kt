package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.TextFragmentPosition
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ExperienceFactQuote
import kotlin.uuid.Uuid

/**
 * What the application layer reads of a fact, taken from it through [ExperienceFact.Record].
 */
internal class ExperienceFactSnapshot(
    val id: Uuid,
    val workplaceId: Uuid?,
    val category: ExperienceFactCategory,
    val text: String,
    val quotes: List<ExperienceFactQuote>,
) {
    override fun toString(): String = "ExperienceFactSnapshot($id)"

    private class Reader : ExperienceFact.Record {
        private val heads = mutableListOf<(List<ExperienceFactQuote>) -> ExperienceFactSnapshot>()
        private val quotes = mutableListOf<ExperienceFactQuote>()

        override fun fact(
            id: Uuid,
            account: Uuid,
            workplaceId: Uuid?,
            category: ExperienceFactCategory,
            text: String,
            figures: List<Double>,
            technologies: List<String>,
            skills: List<String>,
            replacedBy: Uuid?,
        ) {
            heads.add { ExperienceFactSnapshot(id, workplaceId, category, text, it) }
        }

        override fun quote(entryId: Uuid, fragment: String, position: TextFragmentPosition) {
            quotes.add(ExperienceFactQuote(entryId, fragment, position))
        }

        fun snapshot(): ExperienceFactSnapshot = heads.single()(quotes.toList())

        override fun toString(): String = "ExperienceFactSnapshot.Reader"
    }

    companion object {
        fun of(fact: ExperienceFact): ExperienceFactSnapshot = Reader().also { fact.writeTo(it) }.snapshot()
    }
}
