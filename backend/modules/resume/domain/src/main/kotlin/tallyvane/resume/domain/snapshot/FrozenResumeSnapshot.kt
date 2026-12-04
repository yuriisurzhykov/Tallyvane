package tallyvane.resume.domain.snapshot

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The copy of a resume kept when its application is sent: the document as it was then, and when it was frozen. A
 * later download of the sent resume is made from this copy, so it never shows an edit made after the sending.
 */
public class FrozenResumeSnapshot private constructor(
    private val account: Uuid,
    private val vacancyId: Uuid,
    private val document: ResumeDocument,
    private val frozenAt: Instant,
) {
    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * Tells [record] the snapshot, so that the caller can keep it.
     */
    public fun writeTo(record: Record) {
        record.snapshot(account, vacancyId, document, frozenAt)
    }

    override fun equals(other: Any?): Boolean = other is FrozenResumeSnapshot &&
        other.account == account &&
        other.vacancyId == vacancyId &&
        other.document == document &&
        other.frozenAt == frozenAt

    override fun hashCode(): Int = listOf(account, vacancyId, document, frozenAt).hashCode()

    override fun toString(): String = "FrozenResumeSnapshot($account)"

    /**
     * Whoever keeps a snapshot.
     */
    public fun interface Record {
        @Suppress("LongParameterList") // A snapshot has these parts, and a record is told all of them at once.
        public fun snapshot(account: Uuid, vacancyId: Uuid, document: ResumeDocument, frozenAt: Instant)
    }

    public companion object {
        /**
         * A snapshot of [document] taken at [frozenAt] for the account [account] and its vacancy [vacancyId].
         */
        @Suppress("LongParameterList") // The parts of a snapshot, all of them needed to keep it.
        public fun made(
            account: Uuid,
            vacancyId: Uuid,
            document: ResumeDocument,
            frozenAt: Instant,
        ): FrozenResumeSnapshot = FrozenResumeSnapshot(account, vacancyId, document, frozenAt)

        /**
         * A snapshot storage kept.
         */
        @Suppress("LongParameterList") // The parts of a snapshot, as storage kept them.
        public fun restore(
            account: Uuid,
            vacancyId: Uuid,
            document: ResumeDocument,
            frozenAt: Instant,
        ): FrozenResumeSnapshot = FrozenResumeSnapshot(account, vacancyId, document, frozenAt)
    }
}
