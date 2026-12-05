package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * The proof of a line: the quote of the person's words and the moment they were said, in ISO-8601.
 */
@Serializable
internal class TailoredResumeSourceHttpResponse(val quote: String, val saidAt: String) {
    override fun toString(): String = "TailoredResumeSourceHttpResponse($saidAt)"
}
