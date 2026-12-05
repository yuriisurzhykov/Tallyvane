package tallyvane.resume.web.response

import kotlinx.serialization.Serializable

/**
 * The resume of a vacancy as the person sees it: the headline, the skills, the sections, the templates to choose from,
 * and whether the resume is frozen because the application was sent.
 */
@Serializable
internal class TailoredResumeHttpResponse(
    val headline: String,
    val skills: List<String>,
    val sections: List<TailoredResumeSectionHttpResponse>,
    val templates: List<TailoredResumeTemplateChoiceHttpResponse>,
    val frozen: Boolean,
) {
    override fun toString(): String = "TailoredResumeHttpResponse($frozen)"
}
