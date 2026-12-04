package tallyvane.resume.domain.resume

import kotlin.uuid.Uuid

/**
 * Names one resume: its own id, the account it belongs to and the vacancy it was built for. An account has at most one
 * resume per vacancy.
 */
public class ResumeKey(public val id: Uuid, public val account: Uuid, public val vacancyId: Uuid) {
    override fun equals(other: Any?): Boolean = other is ResumeKey &&
        other.id == id &&
        other.account == account &&
        other.vacancyId == vacancyId

    override fun hashCode(): Int = listOf(id, account, vacancyId).hashCode()

    override fun toString(): String = "ResumeKey($id)"
}
