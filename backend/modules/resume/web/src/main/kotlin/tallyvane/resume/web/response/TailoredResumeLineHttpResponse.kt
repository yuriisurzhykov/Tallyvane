package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * One line of the resume: its identifier, its text, how it was written (`verbatim`, `rewritten_by_model`, `templated`
 * or `edited_by_person`) and the sources that prove it.
 */
@Serializable
internal class TailoredResumeLineHttpResponse(
    val id: String,
    val text: String,
    val style: String,
    val sources: List<TailoredResumeSourceHttpResponse>,
) {
    override fun toString(): String = "TailoredResumeLineHttpResponse($id, $style)"
}
