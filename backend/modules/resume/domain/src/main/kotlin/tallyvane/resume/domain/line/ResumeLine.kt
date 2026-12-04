package tallyvane.resume.domain.line

import kotlin.uuid.Uuid

/**
 * One line of the resume and the facts that prove it. A line with no fact behind it is never kept, so a line always
 * says something a person said.
 */
public class ResumeLine(
    public val id: Uuid,
    public val text: String,
    public val factIds: List<Uuid>,
    public val style: ResumeLineWritingStyle,
) {
    init {
        require(factIds.isNotEmpty()) { "A resume line needs at least one fact." }
    }

    override fun equals(other: Any?): Boolean = other is ResumeLine &&
        other.id == id &&
        other.text == text &&
        other.factIds == factIds &&
        other.style == style

    override fun hashCode(): Int = listOf(id, text, factIds, style).hashCode()

    override fun toString(): String = "ResumeLine($id, ${style.key})"
}
