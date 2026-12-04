package tallyvane.experience.domain.entry

import tallyvane.platform.kernel.UntrustedText
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * What a person said about their work in one go, kept as they said it. It is what every quote points into, so it
 * never changes.
 */
public class ExperienceEntry private constructor(
    private val id: Uuid,
    private val account: Uuid,
    private val words: String,
    private val channel: ExperienceEntryInputChannel,
    private val saidAt: Instant,
) {
    public fun id(): Uuid = id

    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Where [fragment] first stands in the words, letter for letter; null when they do not contain it or it is blank.
     */
    public fun positionOf(fragment: String): TextFragmentPosition? {
        val start = if (fragment.isBlank()) -1 else words.indexOf(fragment)
        return if (start < 0) null else TextFragmentPosition(start, start + fragment.length)
    }

    public fun writeTo(record: Record) {
        record.entry(id, account, words, channel, saidAt)
    }

    override fun equals(other: Any?): Boolean = other is ExperienceEntry &&
        other.id == id &&
        other.account == account &&
        other.words == words &&
        other.channel == channel &&
        other.saidAt == saidAt

    override fun hashCode(): Int = listOf(id, account, words, channel, saidAt).hashCode()

    override fun toString(): String = "ExperienceEntry($id, $channel, ${words.length} characters)"

    /**
     * Whoever keeps or shows an entry.
     */
    public fun interface Record {
        @Suppress("LongParameterList") // An entry has these parts, and a record is told all of them at once.
        public fun entry(id: Uuid, account: Uuid, words: String, channel: ExperienceEntryInputChannel, saidAt: Instant)
    }

    public companion object {
        /**
         * An entry of words a person has just said.
         */
        @Suppress("LongParameterList") // The parts of an entry.
        public fun recorded(
            id: Uuid,
            account: Uuid,
            words: UntrustedText,
            channel: ExperienceEntryInputChannel,
            saidAt: Instant,
        ): ExperienceEntry = ExperienceEntry(id, account, words.cleaned(), channel, saidAt)

        /**
         * An entry storage kept.
         */
        @Suppress("LongParameterList") // The parts of an entry, as storage kept them.
        public fun restore(
            id: Uuid,
            account: Uuid,
            words: String,
            channel: ExperienceEntryInputChannel,
            saidAt: Instant,
        ): ExperienceEntry = ExperienceEntry(id, account, words, channel, saidAt)
    }
}
