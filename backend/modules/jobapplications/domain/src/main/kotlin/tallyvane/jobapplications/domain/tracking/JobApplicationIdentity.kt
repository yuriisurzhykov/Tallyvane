package tallyvane.jobapplications.domain.tracking

import kotlin.uuid.Uuid

/**
 * The three facts that name an application: its own identifier, the account it belongs to, and the saved vacancy it
 * answers.
 */
public class JobApplicationIdentity(public val id: Uuid, public val account: Uuid, public val vacancyId: Uuid) {
    override fun equals(other: Any?): Boolean = other is JobApplicationIdentity &&
        other.id == id &&
        other.account == account &&
        other.vacancyId == vacancyId

    override fun hashCode(): Int = listOf(id, account, vacancyId).hashCode()

    override fun toString(): String = "JobApplicationIdentity($id)"
}
