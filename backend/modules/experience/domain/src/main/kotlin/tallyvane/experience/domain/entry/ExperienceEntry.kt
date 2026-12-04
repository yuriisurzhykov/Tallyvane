package tallyvane.experience.domain.entry

import tallyvane.platform.kernel.UntrustedText
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * What a person said about their work in one go, kept as they said it. It is what every quote points into, so it
 * never changes.
 */
@Suppress("LongParameterList") // The parts of an entry.
public class ExperienceEntry private constructor(
    private val id: Uuid,
    private val account: Uuid,
    private val words: String,
    private val channel: ExperienceEntryInputChannel,
    private val saidAt: Instant,
    private val processingState: ExperienceEntryProcessingState,
) {
    public fun id(): Uuid = id

    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Where [fragment] first stands in the words, letter for letter, with both its ends on the edge of a word and
     * outside every number; null when it stands nowhere like that or is blank.
     */
    public fun positionOf(fragment: String): TextFragmentPosition? {
        if (fragment.isBlank()) return null
        val numbers = NUMBERS.flatMap { number -> number.findAll(words).map { it.range }.toList() }
        val start = generateSequence(words.indexOf(fragment)) { words.indexOf(fragment, it + 1) }
            .takeWhile { it >= 0 }
            .firstOrNull { isEdge(it, numbers) && isEdge(it + fragment.length, numbers) }
        return start?.let { TextFragmentPosition(it, it + fragment.length) }
    }

    /**
     * This entry, marked as one the model has not read.
     */
    public fun notProcessed(): ExperienceEntry =
        ExperienceEntry(id, account, words, channel, saidAt, ExperienceEntryProcessingState.NotProcessed)

    public fun writeTo(record: Record) {
        record.entry(id, account, words, channel, saidAt, processingState)
    }

    // A quote may not start or end between two letters or digits, nor inside a number such as `1.5` or `2 000`.
    private fun isEdge(at: Int, numbers: List<IntRange>): Boolean {
        val insideWord = at > 0 &&
            at < words.length &&
            words[at - 1].isLetterOrDigit() &&
            words[at].isLetterOrDigit()
        return !insideWord && numbers.none { at > it.first && at <= it.last }
    }

    override fun equals(other: Any?): Boolean = other is ExperienceEntry &&
        other.id == id &&
        other.account == account &&
        other.words == words &&
        other.channel == channel &&
        other.saidAt == saidAt &&
        other.processingState == processingState

    override fun hashCode(): Int = listOf(id, account, words, channel, saidAt, processingState).hashCode()

    override fun toString(): String = "ExperienceEntry($id, $channel, $processingState, ${words.length} characters)"

    /**
     * Whoever keeps or shows an entry.
     */
    public fun interface Record {
        @Suppress("LongParameterList") // An entry has these parts, and a record is told all of them at once.
        public fun entry(
            id: Uuid,
            account: Uuid,
            words: String,
            channel: ExperienceEntryInputChannel,
            saidAt: Instant,
            processingState: ExperienceEntryProcessingState,
        )
    }

    public companion object {
        // A decimal or comma-separated number, and a number grouped in thousands by a space or a comma.
        private val NUMBERS = listOf(
            Regex("""\d+(?:[.,]\d+)*"""),
            Regex("""(?<!\d)(?<!\d[.,])[1-9]\d{0,2}([   ,])\d{3}(?:\1\d{3})*(?!\d)"""),
        )

        /**
         * An entry of words a person has just said, taken as read by the model until [notProcessed] says otherwise.
         */
        @Suppress("LongParameterList") // The parts of an entry.
        public fun recorded(
            id: Uuid,
            account: Uuid,
            words: UntrustedText,
            channel: ExperienceEntryInputChannel,
            saidAt: Instant,
        ): ExperienceEntry = ExperienceEntry(
            id,
            account,
            words.cleaned(),
            channel,
            saidAt,
            ExperienceEntryProcessingState.Processed,
        )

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
            processingState: ExperienceEntryProcessingState,
        ): ExperienceEntry = ExperienceEntry(id, account, words, channel, saidAt, processingState)
    }
}
