package tallyvane.experience.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /experience-fact-corrections`: the fact, and the words that correct it.
 */
@Serializable
internal class CorrectExperienceFactHttpRequest(val factId: String, val words: String)
