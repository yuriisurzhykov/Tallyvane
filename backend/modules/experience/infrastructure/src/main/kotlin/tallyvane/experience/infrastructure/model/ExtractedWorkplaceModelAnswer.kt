package tallyvane.experience.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * One place as the spec answers it. [started] and [ended] are `YYYY-MM`.
 */
@Serializable
internal class ExtractedWorkplaceModelAnswer(
    val company: String? = null,
    val position: String? = null,
    val started: String? = null,
    val ended: String? = null,
)
