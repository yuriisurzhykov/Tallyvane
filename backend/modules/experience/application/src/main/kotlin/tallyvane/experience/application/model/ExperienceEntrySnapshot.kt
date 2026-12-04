package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * What the application layer reads of an entry, taken from it through [ExperienceEntry.Record].
 */
internal class ExperienceEntrySnapshot(
    val account: Uuid,
    val words: String,
    val channel: ExperienceEntryInputChannel,
    val saidAt: Instant,
) {
    override fun toString(): String = "ExperienceEntrySnapshot($account)"

    companion object {
        fun of(entry: ExperienceEntry): ExperienceEntrySnapshot {
            val taken = mutableListOf<ExperienceEntrySnapshot>()
            entry.writeTo { _, account, words, channel, saidAt, _ ->
                taken.add(ExperienceEntrySnapshot(account, words, channel, saidAt))
            }
            return taken.single()
        }
    }
}
