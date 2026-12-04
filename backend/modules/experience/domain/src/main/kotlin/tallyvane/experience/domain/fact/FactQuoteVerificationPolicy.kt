package tallyvane.experience.domain.fact

import tallyvane.experience.domain.entry.ExperienceEntry
import kotlin.uuid.Uuid

/**
 * The one way a proposal becomes a fact, and where the rule "nothing is invented" is held.
 *
 * A proposal is accepted only if at least one of its quotes stands in the entry letter for letter, on whole words
 * and whole numbers, and every figure is written in digits in one of the quotes that do. Other quotes are dropped,
 * and so are skills the product does not know.
 */
public class FactQuoteVerificationPolicy {
    /**
     * [proposed] as a fact of the account of [entry], or null when it does not hold.
     */
    public fun accept(proposed: ProposedExperienceFact, entry: ExperienceEntry, context: FactContext): ExperienceFact? {
        val text = proposed.englishText.trim()
        val quotes = proposed.quotes.mapNotNull { quoteOf(entry, it) }
        val written = quotes.flatMap { figuresIn(it.fragment) }
        val said = text.isNotEmpty() && text.length <= LONGEST_TEXT
        val proven = quotes.isNotEmpty() && proposed.figures.all { figure -> written.any { it == figure } }
        return if (said && proven) {
            ExperienceFact.restore(
                context.id,
                accountOf(entry),
                context.workplaceId,
                proposed.category,
                text,
                proposed.figures,
                proposed.technologies,
                proposed.skills.filter { it in context.knownSkills },
                quotes,
                null,
            )
        } else {
            null
        }
    }

    private fun quoteOf(entry: ExperienceEntry, fragment: String): ExperienceFactQuote? =
        entry.positionOf(fragment)?.let { ExperienceFactQuote(entry.id(), fragment, it) }

    private fun accountOf(entry: ExperienceEntry): Uuid {
        val accounts = mutableListOf<Uuid>()
        entry.writeTo { _, account, _, _, _, _ -> accounts.add(account) }
        return accounts.single()
    }

    // Digits only: a number written in words is not accepted. Thousands may be grouped, as in `2 000 000`. Digits
    // straight after a letter are part of a name, as in `B2B` or `S3`; letters after them are a unit, as in `300ms`.
    private fun figuresIn(fragment: String): List<Double> {
        val ungrouped = GROUPED.replace(fragment) { grouped -> grouped.value.filter { it.isDigit() } }
        return DIGIT_RUN.findAll(ungrouped)
            .filterNot { run -> ungrouped.getOrNull(run.range.first - 1)?.isLetter() == true }
            .flatMap { run -> NUMBER.findAll(run.value) }
            .map { it.value.replace(',', '.').toDouble() }
            .toList()
    }

    override fun toString(): String = "FactQuoteVerificationPolicy"

    private companion object {
        const val LONGEST_TEXT = 400

        // One to three digits, then groups of exactly three behind the same separator: a space, a non-breaking
        // space, a narrow one or a comma. So `in 2023 300 users` stays two numbers.
        val GROUPED = Regex("""(?<!\d)(?<!\d[.,])[1-9]\d{0,2}([   ,])\d{3}(?:\1\d{3})*(?!\d)""")
        val DIGIT_RUN = Regex("""\d+(?:[.,]\d+)*""")
        val NUMBER = Regex("""\d+(?:[.,]\d+)?""")
    }
}
