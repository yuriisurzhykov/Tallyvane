package tallyvane.experience.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.insert
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.infrastructure.persistence.table.ExperienceEntryTable
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves an entry between the domain and a row of `experience.entries`.
 */
internal class ExperienceEntryRowMapper : ExperienceEntry.Record {
    /**
     * Writes [entry] as a new row.
     */
    fun insertFrom(entry: ExperienceEntry) {
        entry.writeTo(this)
    }

    /**
     * The entry a row holds.
     */
    fun restore(row: ResultRow): ExperienceEntry = ExperienceEntry.restore(
        row[ExperienceEntryTable.id],
        row[ExperienceEntryTable.accountId],
        row[ExperienceEntryTable.words],
        ExperienceEntryInputChannel.valueOf(row[ExperienceEntryTable.channel]),
        row[ExperienceEntryTable.saidAt],
        ExperienceEntryProcessingState.valueOf(row[ExperienceEntryTable.processingState]),
    )

    override fun entry(
        id: Uuid,
        account: Uuid,
        words: String,
        channel: ExperienceEntryInputChannel,
        saidAt: Instant,
        processingState: ExperienceEntryProcessingState,
    ) {
        ExperienceEntryTable.insert {
            it[ExperienceEntryTable.id] = id
            it[ExperienceEntryTable.accountId] = account
            it[ExperienceEntryTable.words] = words
            it[ExperienceEntryTable.channel] = channel.name
            it[ExperienceEntryTable.saidAt] = saidAt
            it[ExperienceEntryTable.processingState] = processingState.name
        }
    }

    override fun toString(): String = "ExperienceEntryRowMapper"
}
