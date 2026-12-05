package tallyvane.resume.application.port.storage

import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.domain.snapshot.ResumeDocument
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An in-memory [FrozenResumeSnapshotRepository] for the tests of the use cases. A copy is kept under its account and
 * vacancy.
 */
class FrozenResumeSnapshotRepositoryFake : FrozenResumeSnapshotRepository {
    private val kept = linkedMapOf<Pair<Uuid, Uuid>, FrozenResumeSnapshot>()

    override fun find(account: Uuid, vacancyId: Uuid): FrozenResumeSnapshot? = kept[account to vacancyId]

    override fun save(snapshot: FrozenResumeSnapshot) {
        val key = KeyRecord().also { snapshot.writeTo(it) }.key
        kept[key] = snapshot
    }

    override fun remove(account: Uuid, vacancyId: Uuid) {
        kept.remove(account to vacancyId)
    }

    override fun eraseOf(account: Uuid) {
        kept.keys.removeAll { it.first == account }
    }

    override fun toString(): String = "FrozenResumeSnapshotRepositoryFake(${kept.size})"

    /**
     * Reads the account and vacancy of a copy the way a record of it does, since a copy keeps them to itself.
     */
    private class KeyRecord : FrozenResumeSnapshot.Record {
        private val keys = mutableListOf<Pair<Uuid, Uuid>>()

        val key: Pair<Uuid, Uuid> get() = keys.single()

        @Suppress("LongParameterList") // A copy is told in all its parts at once, as a record receives them.
        override fun snapshot(account: Uuid, vacancyId: Uuid, document: ResumeDocument, frozenAt: Instant) {
            keys += account to vacancyId
        }
    }
}
