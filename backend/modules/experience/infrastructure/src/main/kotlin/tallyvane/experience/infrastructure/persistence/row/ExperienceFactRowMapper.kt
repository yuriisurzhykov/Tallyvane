package tallyvane.experience.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.experience.domain.entry.TextFragmentPosition
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ExperienceFactQuote
import tallyvane.experience.infrastructure.persistence.table.ExperienceFactQuoteTable
import tallyvane.experience.infrastructure.persistence.table.ExperienceFactTable
import kotlin.uuid.Uuid

/**
 * Moves a fact between the domain and its rows in `experience.facts` and `experience.fact_quotes`.
 *
 * A list is stored as its items joined by a line break; an item that holds one gets a space in its place. One
 * mapper takes one fact: it gathers the fact through [ExperienceFact.Record] and then writes it.
 */
internal class ExperienceFactRowMapper : ExperienceFact.Record {
    private var factId: Uuid? = null
    private var ownerAccount: Uuid? = null
    private var columns: ((UpdateBuilder<*>) -> Unit)? = null
    private val quotes = mutableListOf<ExperienceFactQuote>()

    /**
     * Writes [fact] and its quotes, replacing whatever was kept under its id.
     */
    fun upsertFrom(fact: ExperienceFact) {
        fact.writeTo(this)
        val id = checkNotNull(factId)
        val owner = checkNotNull(ownerAccount)
        val fill = checkNotNull(columns)
        ExperienceFactTable.upsert(onUpdate = { fill(it) }) {
            it[ExperienceFactTable.id] = id
            it[ExperienceFactTable.accountId] = owner
            fill(it)
        }
        ExperienceFactQuoteTable.deleteWhere { ExperienceFactQuoteTable.factId eq id }
        ExperienceFactQuoteTable.batchInsert(quotes.withIndex().toList()) { (index, quote) ->
            this[ExperienceFactQuoteTable.factId] = id
            this[ExperienceFactQuoteTable.ordinal] = index
            this[ExperienceFactQuoteTable.entryId] = quote.entryId
            this[ExperienceFactQuoteTable.fragment] = quote.fragment
            this[ExperienceFactQuoteTable.startAt] = quote.position.start
            this[ExperienceFactQuoteTable.endAt] = quote.position.end
        }
    }

    /**
     * The fact a row and the rows of its quotes, in their order, hold.
     */
    fun restore(row: ResultRow, quoteRows: List<ResultRow>): ExperienceFact = ExperienceFact.restore(
        row[ExperienceFactTable.id],
        row[ExperienceFactTable.accountId],
        row[ExperienceFactTable.workplaceId],
        ExperienceFactCategory.valueOf(row[ExperienceFactTable.category]),
        row[ExperienceFactTable.text],
        split(row[ExperienceFactTable.figures]).map(String::toDouble),
        split(row[ExperienceFactTable.technologies]),
        split(row[ExperienceFactTable.skills]),
        quoteRows.map { quoteOf(it) },
        row[ExperienceFactTable.replacedBy],
    )

    override fun fact(
        id: Uuid,
        account: Uuid,
        workplaceId: Uuid?,
        category: ExperienceFactCategory,
        text: String,
        figures: List<Double>,
        technologies: List<String>,
        skills: List<String>,
        replacedBy: Uuid?,
    ) {
        factId = id
        ownerAccount = account
        columns = { row ->
            row[ExperienceFactTable.workplaceId] = workplaceId
            row[ExperienceFactTable.category] = category.name
            row[ExperienceFactTable.text] = text
            row[ExperienceFactTable.figures] = joined(figures.map(Double::toString))
            row[ExperienceFactTable.technologies] = joined(technologies)
            row[ExperienceFactTable.skills] = joined(skills)
            row[ExperienceFactTable.replacedBy] = replacedBy
        }
    }

    override fun quote(entryId: Uuid, fragment: String, position: TextFragmentPosition) {
        quotes += ExperienceFactQuote(entryId, fragment, position)
    }

    private fun quoteOf(row: ResultRow): ExperienceFactQuote = ExperienceFactQuote(
        row[ExperienceFactQuoteTable.entryId],
        row[ExperienceFactQuoteTable.fragment],
        TextFragmentPosition(row[ExperienceFactQuoteTable.startAt], row[ExperienceFactQuoteTable.endAt]),
    )

    private fun joined(items: List<String>): String = items.joinToString(SEPARATOR) { it.replace(LINE_BREAK, " ") }

    private fun split(text: String): List<String> = if (text.isEmpty()) emptyList() else text.split(SEPARATOR)

    override fun toString(): String = "ExperienceFactRowMapper"

    private companion object {
        const val SEPARATOR = "\n"

        val LINE_BREAK = Regex("\r\n|\r|\n")
    }
}
