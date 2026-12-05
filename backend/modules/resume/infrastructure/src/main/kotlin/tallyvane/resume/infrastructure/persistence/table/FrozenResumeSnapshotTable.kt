package tallyvane.resume.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `resume.frozen_snapshots`: the copy of each sent resume, one row for each account and vacancy, with its document as
 * JSON text and the moment it was frozen.
 */
internal object FrozenResumeSnapshotTable : Table("resume.frozen_snapshots") {
    val accountId = uuid("account_id")
    val vacancyId = uuid("vacancy_id")
    val document = text("document")
    val frozenAt = timestamp("frozen_at")

    override val primaryKey = PrimaryKey(accountId, vacancyId)
}
