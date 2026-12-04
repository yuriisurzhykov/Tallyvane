package tallyvane.experience.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table

/**
 * `experience.fact_quotes`: the fragments of entries that prove a fact, numbered in their order.
 */
internal object ExperienceFactQuoteTable : Table("experience.fact_quotes") {
    val factId = uuid("fact_id")
    val ordinal = integer("ordinal")
    val entryId = uuid("entry_id")
    val fragment = text("fragment")
    val startAt = integer("start_at")
    val endAt = integer("end_at")

    override val primaryKey = PrimaryKey(factId, ordinal)
}
