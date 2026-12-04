package tallyvane.resume.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * One fact as the specs take it: its short id, its category, its English text, the technologies it names and the
 * figures it states. The text is the person's, so it never appears in [toString].
 */
@Serializable
internal data class ResumeFactModelInput(
    val id: String,
    val category: String,
    val text: String,
    val technologies: List<String>,
    val figures: List<Double>,
) {
    override fun toString(): String = "ResumeFactModelInput($id, $category)"
}
