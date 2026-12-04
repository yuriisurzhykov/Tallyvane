package tallyvane.resume.application.model.screen

import kotlin.uuid.Uuid

/**
 * One section of the resume on the screen: its id, its heading and period, and its lines in their order.
 */
public class ResumeSectionView(
    public val id: Uuid,
    public val heading: String,
    public val period: String,
    public val lines: List<ResumeLineView>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeSectionView &&
        other.id == id &&
        other.heading == heading &&
        other.period == period &&
        other.lines == lines

    override fun hashCode(): Int = listOf(id, heading, period, lines).hashCode()

    override fun toString(): String = "ResumeSectionView($id, ${lines.size} lines)"
}
