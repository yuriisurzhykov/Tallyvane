package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * The answer to a change of a line. When [saved] is false nothing was kept, and [unconfirmed] names the numbers and
 * names the person must confirm first. [line] is only there when the change was kept.
 */
@Serializable
internal class TailoredResumeLineChangeHttpResponse(
    val saved: Boolean,
    val line: TailoredResumeLineHttpResponse? = null,
    val unconfirmed: List<String>,
) {
    override fun toString(): String = "TailoredResumeLineChangeHttpResponse(saved=$saved)"
}
