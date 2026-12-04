package tallyvane.vacancymatching.application.model.evaluation

import kotlin.uuid.Uuid

/**
 * One fact of a person's experience as the model reads it: its id, its category, its text, the first quote that proves
 * it, and the skills it names. The texts are the person's, so this view never shows them in its own text.
 */
public class EvidenceFactView(
    public val id: Uuid,
    public val category: String,
    public val text: String,
    public val quote: String,
    public val skills: List<String>,
) {
    override fun equals(other: Any?): Boolean = other is EvidenceFactView &&
        other.id == id &&
        other.category == category &&
        other.text == text &&
        other.quote == quote &&
        other.skills == skills

    override fun hashCode(): Int = listOf(id, category, text, quote, skills).hashCode()

    override fun toString(): String = "EvidenceFactView($id, $category)"
}
