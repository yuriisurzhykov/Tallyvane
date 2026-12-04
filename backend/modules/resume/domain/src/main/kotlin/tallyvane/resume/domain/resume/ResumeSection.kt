package tallyvane.resume.domain.resume

import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import kotlin.uuid.Uuid

/**
 * One section of the resume: a workplace with its heading and period, and the lines said about it. A section with no
 * workplace holds the facts that were never placed at one. The person edits the heading and the period by [id].
 */
public class ResumeSection(
    public val id: Uuid,
    public val workplaceId: Uuid?,
    public val heading: String,
    public val period: String,
    public val lines: List<ResumeLine>,
) {
    /**
     * This section with the line that has the same id as [line] replaced by [line]; other lines are kept in order.
     */
    public fun withLine(line: ResumeLine): ResumeSection =
        ResumeSection(id, workplaceId, heading, period, lines.map { if (it.id == line.id) line else it })

    /**
     * This section, which is freshly built, taking the id of [previous] and the lines the person edited in [previous].
     * An edited line replaces the fresh line that shares a fact with it, in that line's place. An edited line with no
     * such fresh line goes to the end. A fresh line with the id of an edited line is not kept on its own.
     */
    public fun rebuiltOver(previous: ResumeSection): ResumeSection =
        ResumeSection(previous.id, workplaceId, heading, period, keptLinesOf(previous))

    /**
     * This section with only the lines the person edited. Used for a section the fresh content no longer has.
     */
    public fun editedOnly(): ResumeSection = ResumeSection(id, workplaceId, heading, period, editedLines())

    private fun editedLines(): List<ResumeLine> = lines.filter { it.style == ResumeLineWritingStyle.EditedByPerson }

    private fun keptLinesOf(previous: ResumeSection): List<ResumeLine> {
        val unplaced = previous.editedLines().toMutableList()
        val editedIds = unplaced.map { it.id }
        val kept = mutableListOf<ResumeLine>()
        lines.forEach { line ->
            val sameId = unplaced.firstOrNull { it.id == line.id }
            val counterpart = sameId ?: unplaced.firstOrNull { sharesFact(it, line) }
            when {
                counterpart != null -> {
                    kept += counterpart
                    unplaced -= counterpart
                }

                line.id !in editedIds -> kept += line
            }
        }
        return kept + unplaced
    }

    private fun sharesFact(edited: ResumeLine, fresh: ResumeLine): Boolean = edited.factIds.any { it in fresh.factIds }

    override fun equals(other: Any?): Boolean = other is ResumeSection && other.parts() == parts()

    override fun hashCode(): Int = parts().hashCode()

    override fun toString(): String = "ResumeSection($id, ${lines.size} lines)"

    private fun parts(): List<Any?> = listOf(id, workplaceId, heading, period, lines)
}
