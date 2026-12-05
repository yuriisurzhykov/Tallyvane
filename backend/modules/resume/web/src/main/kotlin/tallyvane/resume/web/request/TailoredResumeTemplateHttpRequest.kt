package tallyvane.resume.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /resume-template/{vacancy}`: the key of the template the person chooses, such as `plain`.
 */
@Serializable
internal class TailoredResumeTemplateHttpRequest(val template: String) {
    override fun toString(): String = "TailoredResumeTemplateHttpRequest"
}
