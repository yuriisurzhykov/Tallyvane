package tallyvane.resumecontacts.web.response

import kotlinx.serialization.Serializable

/**
 * The contact details as the person sees them: each of the seven fields when it is filled in, and absent otherwise.
 */
@Serializable
internal class ResumeContactDetailsHttpResponse(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val city: String? = null,
    val address: String? = null,
    val github: String? = null,
    val linkedin: String? = null,
)
