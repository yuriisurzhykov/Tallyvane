package tallyvane.experience.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The JSON the specs `extract_experience_facts@1` and `correct_experience_fact@1` take: the words as data, the skill
 * slugs the model may credit, and either the question the words answer or the fact they correct.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class ExperienceExtractionModelInput(
    val words: String,
    val skills: List<String>,
    val topic: String? = null,
    val oldFact: String? = null,
    val oldQuote: String? = null,
)
