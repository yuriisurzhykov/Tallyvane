package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * One section of the resume: its identifier, its heading and period, and its lines in their order.
 */
@Serializable
internal class TailoredResumeSectionHttpResponse(
    val id: String,
    val heading: String,
    val period: String,
    val lines: List<TailoredResumeLineHttpResponse>,
) {
    override fun toString(): String = "TailoredResumeSectionHttpResponse(${lines.size} lines)"
}
