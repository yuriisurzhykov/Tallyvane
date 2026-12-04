package tallyvane.vacancymatching.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * One fact of a person's experience as the spec takes it: its short id, its category, its English text and the skills
 * it names. The text is the person's, so it never appears in [toString]. The person's quote is not sent: the model
 * judges from the text.
 */
@Serializable
internal data class CoverageFactModelInput(
    val id: String,
    val category: String,
    val text: String,
    val skills: List<String>,
) {
    override fun toString(): String = "CoverageFactModelInput($id, $category)"
}
