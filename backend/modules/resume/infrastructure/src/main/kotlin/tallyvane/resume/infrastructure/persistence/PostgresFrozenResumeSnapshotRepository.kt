package tallyvane.resume.infrastructure.persistence

import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepository
import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.infrastructure.persistence.row.FrozenResumeSnapshotRowMapper
import tallyvane.resume.infrastructure.persistence.table.FrozenResumeSnapshotTable
import kotlin.uuid.Uuid

/**
 * [FrozenResumeSnapshotRepository] over the `resume` schema, inside the caller's transaction.
 *
 * Every statement names the account, so the copy of another account is never reached: a lookup, a removal and an
 * erasure all filter on it. Nothing here is written as SQL text; the statements are Exposed's DSL.
 */
internal class PostgresFrozenResumeSnapshotRepository : FrozenResumeSnapshotRepository {
    override fun find(account: Uuid, vacancyId: Uuid): FrozenResumeSnapshot? {
        val row = FrozenResumeSnapshotTable.selectAll()
            .where {
                (FrozenResumeSnapshotTable.accountId eq account) and (FrozenResumeSnapshotTable.vacancyId eq vacancyId)
            }
            .singleOrNull()
        return row?.let { FrozenResumeSnapshotRowMapper().restore(it) }
    }

    override fun save(snapshot: FrozenResumeSnapshot) {
        FrozenResumeSnapshotRowMapper().write(snapshot)
    }

    override fun remove(account: Uuid, vacancyId: Uuid) {
        FrozenResumeSnapshotTable.deleteWhere {
            (FrozenResumeSnapshotTable.accountId eq account) and (FrozenResumeSnapshotTable.vacancyId eq vacancyId)
        }
    }

    override fun eraseOf(account: Uuid) {
        FrozenResumeSnapshotTable.deleteWhere { FrozenResumeSnapshotTable.accountId eq account }
    }

    override fun toString(): String = "PostgresFrozenResumeSnapshotRepository(schema=resume)"
}
