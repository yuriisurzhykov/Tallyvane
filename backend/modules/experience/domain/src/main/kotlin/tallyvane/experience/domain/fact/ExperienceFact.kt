package tallyvane.experience.domain.fact

import tallyvane.experience.domain.entry.TextFragmentPosition
import kotlin.uuid.Uuid

/**
 * One thing a person said about their work, with the quotes that prove they said it.
 *
 * What it says never changes: a correction makes a new fact and marks this one as replaced by it. Only a fact kept
 * with no workplace may be placed at one, once the person says where it was.
 */
@Suppress("LongParameterList") // The parts of a fact.
public class ExperienceFact private constructor(
    private val id: Uuid,
    private val account: Uuid,
    private val workplaceId: Uuid?,
    private val category: ExperienceFactCategory,
    private val text: String,
    private val figures: List<Double>,
    private val technologies: List<String>,
    private val skills: List<String>,
    private val quotes: List<ExperienceFactQuote>,
    private val replacedBy: Uuid?,
) {
    public fun id(): Uuid = id

    public fun isOf(account: Uuid): Boolean = this.account == account

    public fun isLive(): Boolean = replacedBy == null

    /**
     * Whether this fact says [text], case aside.
     */
    public fun says(text: String): Boolean = this.text.equals(text, ignoreCase = true)

    /**
     * This fact, replaced by the fact [newId].
     */
    public fun replacedBy(newId: Uuid): ExperienceFact = ExperienceFact(
        id,
        account,
        workplaceId,
        category,
        text,
        figures,
        technologies,
        skills,
        quotes,
        newId,
    )

    /**
     * This fact, hung on the workplace [workplaceId].
     */
    public fun placedAt(workplaceId: Uuid): ExperienceFact = ExperienceFact(
        id,
        account,
        workplaceId,
        category,
        text,
        figures,
        technologies,
        skills,
        quotes,
        replacedBy,
    )

    /**
     * Tells [record] the fact, then each of its quotes in their order.
     */
    public fun writeTo(record: Record) {
        record.fact(id, account, workplaceId, category, text, figures, technologies, skills, replacedBy)
        quotes.forEach { record.quote(it.entryId, it.fragment, it.position) }
    }

    override fun equals(other: Any?): Boolean = other is ExperienceFact &&
        other.id == id &&
        other.account == account &&
        other.workplaceId == workplaceId &&
        other.category == category &&
        other.text == text &&
        other.figures == figures &&
        other.technologies == technologies &&
        other.skills == skills &&
        other.quotes == quotes &&
        other.replacedBy == replacedBy

    override fun hashCode(): Int =
        listOf(id, account, workplaceId, category, text, figures, technologies, skills, quotes, replacedBy).hashCode()

    override fun toString(): String = "ExperienceFact($id, $category, quotes=${quotes.size})"

    /**
     * Whoever keeps or shows a fact: told the fact, then each of its quotes.
     */
    public interface Record {
        @Suppress("LongParameterList") // A fact has these parts, and a record is told all of them at once.
        public fun fact(
            id: Uuid,
            account: Uuid,
            workplaceId: Uuid?,
            category: ExperienceFactCategory,
            text: String,
            figures: List<Double>,
            technologies: List<String>,
            skills: List<String>,
            replacedBy: Uuid?,
        )

        public fun quote(entryId: Uuid, fragment: String, position: TextFragmentPosition)
    }

    public companion object {
        /**
         * A fact storage kept, or one [FactQuoteVerificationPolicy] has just accepted.
         */
        @Suppress("LongParameterList") // The parts of a fact, as storage kept them.
        public fun restore(
            id: Uuid,
            account: Uuid,
            workplaceId: Uuid?,
            category: ExperienceFactCategory,
            text: String,
            figures: List<Double>,
            technologies: List<String>,
            skills: List<String>,
            quotes: List<ExperienceFactQuote>,
            replacedBy: Uuid?,
        ): ExperienceFact = ExperienceFact(
            id,
            account,
            workplaceId,
            category,
            text,
            figures,
            technologies,
            skills,
            quotes,
            replacedBy,
        )
    }
}
