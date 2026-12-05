package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * The answer to a chosen template: the key of the template that is now the resume's layout.
 */
@Serializable
internal class TailoredResumeChosenTemplateHttpResponse(val template: String) {
    override fun toString(): String = "TailoredResumeChosenTemplateHttpResponse($template)"
}
