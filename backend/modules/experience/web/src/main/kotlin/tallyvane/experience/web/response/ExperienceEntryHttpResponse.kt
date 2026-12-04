package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * What a person said once, with the quoted places marked.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class ExperienceEntryHttpResponse(
    val id: String,
    val saidAt: String,
    val channel: String,
    val words: String,
    val highlights: List<TextHighlightHttpResponse>,
)
