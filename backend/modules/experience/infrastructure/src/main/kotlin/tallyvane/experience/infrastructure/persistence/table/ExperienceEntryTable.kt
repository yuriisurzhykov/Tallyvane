package tallyvane.experience.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `experience.entries`: what a person said, as they said it.
 */
internal object ExperienceEntryTable : Table("experience.entries") {
    val id = uuid("id")
    val accountId = uuid("account_id")
    val words = text("words")
    val channel = text("channel")
    val saidAt = timestamp("said_at")
    val processingState = text("processing_state")

    override val primaryKey = PrimaryKey(id)
}
