package tallyvane.experience.web.response

import kotlinx.serialization.Serializable

/**
 * One fact with the words that prove it.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class ExperienceFactHttpResponse(
    val id: String,
    val category: String,
    val quote: String,
    val saidAt: String,
    val channel: String,
)
