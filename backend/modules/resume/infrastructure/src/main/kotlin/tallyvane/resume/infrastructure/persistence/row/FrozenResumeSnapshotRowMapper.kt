package tallyvane.resume.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.infrastructure.persistence.document.ResumeDocumentJsonMapper
import tallyvane.resume.infrastructure.persistence.table.FrozenResumeSnapshotTable
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves a resume copy between the domain and its row in `resume.frozen_snapshots`. The document is kept as JSON text.
 *
 * [write] receives the copy through [FrozenResumeSnapshot.Record], which tells all its parts at once, and keeps them in
 * the row of its account and vacancy. [restore] rebuilds a copy from its row.
 */
internal class FrozenResumeSnapshotRowMapper : FrozenResumeSnapshot.Record {
    private val documents = ResumeDocumentJsonMapper()

    /**
     * Keeps [snapshot] in place of the copy of the same account and vacancy, if there is one.
     */
    fun write(snapshot: FrozenResumeSnapshot) {
        snapshot.writeTo(this)
    }

    /**
     * The copy held by [row].
     */
    fun restore(row: ResultRow): FrozenResumeSnapshot = FrozenResumeSnapshot.restore(
        account = row[FrozenResumeSnapshotTable.accountId],
        vacancyId = row[FrozenResumeSnapshotTable.vacancyId],
        document = documents.documentOf(row[FrozenResumeSnapshotTable.document]),
        frozenAt = row[FrozenResumeSnapshotTable.frozenAt],
    )

    @Suppress("LongParameterList") // A copy is told in all its parts at once, as a record receives them.
    override fun snapshot(account: Uuid, vacancyId: Uuid, document: ResumeDocument, frozenAt: Instant) {
        val text = documents.textOf(document)
        FrozenResumeSnapshotTable.upsert(
            onUpdate = {
                it[FrozenResumeSnapshotTable.document] = text
                it[FrozenResumeSnapshotTable.frozenAt] = frozenAt
            },
        ) {
            it[FrozenResumeSnapshotTable.accountId] = account
            it[FrozenResumeSnapshotTable.vacancyId] = vacancyId
            it[FrozenResumeSnapshotTable.document] = text
            it[FrozenResumeSnapshotTable.frozenAt] = frozenAt
        }
    }

    override fun toString(): String = "FrozenResumeSnapshotRowMapper"
}
