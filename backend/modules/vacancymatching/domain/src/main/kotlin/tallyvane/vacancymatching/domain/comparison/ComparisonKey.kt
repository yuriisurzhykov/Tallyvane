package tallyvane.vacancymatching.domain.comparison

import kotlin.uuid.Uuid

/**
 * Identifies one comparison: the account it belongs to and the vacancy it compares with that account's experience.
 */
public class ComparisonKey(public val account: Uuid, public val vacancyId: Uuid) {
    override fun equals(other: Any?): Boolean = other is ComparisonKey &&
        other.account == account &&
        other.vacancyId == vacancyId

    override fun hashCode(): Int = listOf(account, vacancyId).hashCode()

    override fun toString(): String = "ComparisonKey($vacancyId)"
}
