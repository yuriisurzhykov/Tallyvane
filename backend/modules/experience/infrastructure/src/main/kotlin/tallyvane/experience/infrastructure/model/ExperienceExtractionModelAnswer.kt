package tallyvane.experience.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the extraction specs answer with: the places the words speak of, and the facts, each naming its place by
 * its number in that list.
 */
@Serializable
internal class ExperienceExtractionModelAnswer(
    val workplaces: List<ExtractedWorkplaceModelAnswer>,
    val facts: List<ExtractedFactModelAnswer>,
)
