package tallyvane.resumecontacts.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `PUT /resume-contact-details`: the seven contact fields, each optional. A field left out is kept empty.
 */
@Serializable
internal class ResumeContactDetailsHttpRequest(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val city: String? = null,
    val address: String? = null,
    val github: String? = null,
    val linkedin: String? = null,
)
