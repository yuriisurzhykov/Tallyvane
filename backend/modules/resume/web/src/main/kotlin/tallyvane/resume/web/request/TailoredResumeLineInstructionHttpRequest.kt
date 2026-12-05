package tallyvane.resume.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /resume-line-rewrites/{id}`: the instruction the person gives for rewriting the line. The
 * instruction is never written into logs or into answers that repeat it.
 */
@Serializable
internal class TailoredResumeLineInstructionHttpRequest(val instruction: String) {
    override fun toString(): String = "TailoredResumeLineInstructionHttpRequest"
}
