package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * One template the person may choose: its key, whether applicant tracking systems read it, and whether it is the one
 * chosen now.
 */
@Serializable
internal class TailoredResumeTemplateChoiceHttpResponse(val name: String, val suitsAts: Boolean, val chosen: Boolean) {
    override fun toString(): String = "TailoredResumeTemplateChoiceHttpResponse($name)"
}
