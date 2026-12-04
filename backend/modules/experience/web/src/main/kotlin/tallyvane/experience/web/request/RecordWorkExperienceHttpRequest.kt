package tallyvane.experience.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /experience-entries`: the words, how they came in, and what they answer or are about.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class RecordWorkExperienceHttpRequest(
    val words: String,
    val channel: String,
    val answeringDetail: String? = null,
    val workplaceId: String? = null,
    val answeringEntryId: String? = null,
)
