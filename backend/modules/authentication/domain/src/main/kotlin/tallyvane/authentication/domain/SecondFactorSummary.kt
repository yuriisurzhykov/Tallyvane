package tallyvane.authentication.domain

import kotlin.time.Instant

/**
 * What an active second factor tells the person: how many recovery codes are unspent, how many were
 * given in all, and when TOTP was turned on.
 *
 * [turnedOnAt] is null for a seed confirmed before the moment was kept, and that is shown as no date.
 */
public class SecondFactorSummary(
    public val codesLeft: Int,
    public val codesTotal: Int,
    public val turnedOnAt: Instant?,
) {
    override fun equals(other: Any?): Boolean = other is SecondFactorSummary &&
        other.codesLeft == codesLeft &&
        other.codesTotal == codesTotal &&
        other.turnedOnAt == turnedOnAt

    override fun hashCode(): Int = listOf(codesLeft, codesTotal, turnedOnAt).hashCode()

    override fun toString(): String = "SecondFactorSummary(codesLeft=$codesLeft, codesTotal=$codesTotal)"
}
