package tallyvane.resume.application.flow

import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.domain.snapshot.ResumeDocument
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Reads the document a frozen copy keeps, since a copy keeps its parts to itself and tells them only through
 * [FrozenResumeSnapshot.writeTo]. One reader reads one copy, and keeps what it was told until the read is done.
 */
internal class ResumeSnapshotDocumentReader : FrozenResumeSnapshot.Record {
    private val documents = mutableListOf<ResumeDocument>()

    /**
     * The document that [snapshot] keeps.
     */
    fun documentOf(snapshot: FrozenResumeSnapshot): ResumeDocument {
        snapshot.writeTo(this)
        return documents.single()
    }

    @Suppress("LongParameterList") // A copy is told in all its parts at once, as a record receives them.
    override fun snapshot(account: Uuid, vacancyId: Uuid, document: ResumeDocument, frozenAt: Instant) {
        documents += document
    }

    override fun toString(): String = "ResumeSnapshotDocumentReader"
}
