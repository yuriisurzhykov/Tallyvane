package tallyvane.resume.infrastructure.persistence.document

import kotlinx.serialization.Serializable

/**
 * The JSON shape of the header of a resume copy: each contact field, null where the person left it empty.
 */
@Serializable
@Suppress("LongParameterList") // The fields a header may carry, all of them written so that a null stays a null.
internal data class StoredResumeHeader(
    val name: String?,
    val email: String?,
    val phone: String?,
    val city: String?,
    val address: String?,
    val github: String?,
    val linkedin: String?,
) {
    override fun toString(): String = "StoredResumeHeader"
}
