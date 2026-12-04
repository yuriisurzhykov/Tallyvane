package tallyvane.resume.application.model.screen

import kotlin.uuid.Uuid

/**
 * One line of the resume on the screen: its id, its text, how it was written (the key of its style) and the sources
 * that prove it.
 */
public class ResumeLineView(
    public val id: Uuid,
    public val text: String,
    public val style: String,
    public val sources: List<ResumeLineSourceView>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeLineView &&
        other.id == id &&
        other.text == text &&
        other.style == style &&
        other.sources == sources

    override fun hashCode(): Int = listOf(id, text, style, sources).hashCode()

    override fun toString(): String = "ResumeLineView($id, $style)"
}
