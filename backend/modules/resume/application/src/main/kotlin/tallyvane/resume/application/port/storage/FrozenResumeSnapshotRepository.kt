package tallyvane.resume.application.port.storage

import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import kotlin.uuid.Uuid

/**
 * Where the copies of sent resumes are kept: one per account and vacancy, the document as it was when the application
 * was sent.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own. Every answer and every removal
 * concerns the account asked about; no method reaches another account's copy.
 */
public interface FrozenResumeSnapshotRepository {
    /**
     * The copy of [account] kept for the vacancy [vacancyId], or null when there is none.
     */
    public fun find(account: Uuid, vacancyId: Uuid): FrozenResumeSnapshot?

    /**
     * Keeps [snapshot] in place of the copy of the same account and vacancy, if there is one.
     */
    public fun save(snapshot: FrozenResumeSnapshot)

    /**
     * Forgets the copy of [account] for the vacancy [vacancyId] and nothing else; does nothing when there is none.
     */
    public fun remove(account: Uuid, vacancyId: Uuid)

    /**
     * Forgets the copies of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
