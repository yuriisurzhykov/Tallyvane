package tallyvane.vacancymatching.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * One requirement as the spec takes it: its short id, its summary from the vacancy, its priority name and the skills it
 * names. The summary is text from the vacancy, so it never appears in [toString].
 */
@Serializable
internal data class CoverageRequirementModelInput(
    val id: String,
    val summary: String,
    val priority: String,
    val skills: List<String>,
) {
    override fun toString(): String = "CoverageRequirementModelInput($id)"
}
