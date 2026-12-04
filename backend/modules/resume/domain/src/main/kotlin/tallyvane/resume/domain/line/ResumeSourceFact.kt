package tallyvane.resume.domain.line

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One fact of the experience as the resume sees it: what it says in English, the quote that proves it, its
 * technologies and figures, and when it was said. The resume keeps its own copy, so it never reads another module.
 *
 * [category] is the key of the experience category the fact has, such as `workplace` or `result`.
 */
@Suppress("LongParameterList") // The parts of a fact the resume reads, all of them needed to write a line.
public class ResumeSourceFact(
    public val id: Uuid,
    public val workplaceId: Uuid?,
    public val category: String,
    public val englishText: String,
    public val quote: String,
    public val technologies: List<String>,
    public val figures: List<Double>,
    public val saidAt: Instant,
) {
    override fun equals(other: Any?): Boolean = other is ResumeSourceFact && other.parts() == parts()

    override fun hashCode(): Int = parts().hashCode()

    override fun toString(): String = "ResumeSourceFact($id)"

    private fun parts(): List<Any?> =
        listOf(id, workplaceId, category, englishText, quote, technologies, figures, saidAt)
}
