package tallyvane.experience.contract.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * One fact about a person's work with the quotes of their words that prove it, as a neighbouring module reads it.
 *
 * The texts are the person's, so this view never shows them in its own text.
 */
@Suppress("LongParameterList") // What a fact says, what proves it, and when it was said: read all at once.
public class ExperienceFactView(
    public val id: Uuid,
    public val workplaceId: Uuid?,
    public val category: String,
    public val text: String,
    public val quotes: List<String>,
    public val technologies: List<String>,
    public val figures: List<Double>,
    public val skills: List<String>,
    public val saidAt: Instant,
) {
    override fun equals(other: Any?): Boolean = other is ExperienceFactView &&
        other.id == id &&
        other.workplaceId == workplaceId &&
        other.category == category &&
        other.text == text &&
        other.quotes == quotes &&
        other.technologies == technologies &&
        other.figures == figures &&
        other.skills == skills &&
        other.saidAt == saidAt

    override fun hashCode(): Int =
        listOf(id, workplaceId, category, text, quotes, technologies, figures, skills, saidAt).hashCode()

    override fun toString(): String = "ExperienceFactView($id, quotes=${quotes.size})"
}
