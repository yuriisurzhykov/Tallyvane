package tallyvane.resume.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /resume-line/{id}` and `POST /resume-line-confirmations/{id}`: the new text of the line. The text
 * is never written into logs or into answers that repeat it.
 */
@Serializable
internal class TailoredResumeLineTextHttpRequest(val text: String) {
    override fun toString(): String = "TailoredResumeLineTextHttpRequest"
}
