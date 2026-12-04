package tallyvane.experience.infrastructure.model

import kotlinx.serialization.Serializable
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ProposedExperienceFact

/**
 * One fact as the spec answers it. [workplace] is the number of its place, from zero, in the places of the answer.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class ExtractedFactModelAnswer(
    val category: String,
    val textEn: String,
    val quotes: List<String>,
    val figures: List<Double> = emptyList(),
    val tech: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val workplace: Int? = null,
) {
    /**
     * The fact as the domain takes it, or null when its category is one the spec does not name.
     */
    fun proposed(): ProposedExperienceFact? = ExperienceFactCategory.entries
        .firstOrNull { it.name.lowercase() == category }
        ?.let { ProposedExperienceFact(it, textEn, quotes, figures, tech, skills) }
}
