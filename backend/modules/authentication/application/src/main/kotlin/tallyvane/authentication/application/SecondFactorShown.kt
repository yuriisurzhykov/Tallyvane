package tallyvane.authentication.application

import tallyvane.authentication.domain.SecondFactorSummary

/**
 * What an account has set up as its second factor, as the settings screen needs to say it.
 *
 * An active one carries its [SecondFactorSummary]; the other cases carry only the recovery codes left.
 * Its contents are private, and the way to read them is [reportTo].
 */
public class SecondFactorShown internal constructor(
    private val standing: Standing,
    private val recoveryCodesLeft: Int,
    private val summary: SecondFactorSummary?,
) {
    /**
     * Tells [report] which case this is.
     */
    public fun <T> reportTo(report: Report<T>): T = when (standing) {
        Standing.Off -> report.off()
        Standing.Active -> report.active(checkNotNull(summary) { "An active second factor has its summary." })
        Standing.Retired -> report.retired(recoveryCodesLeft)
    }

    override fun toString(): String = "SecondFactorShown($standing)"

    internal enum class Standing { Off, Active, Retired }

    /**
     * A reader of [SecondFactorShown], one method per case.
     */
    public interface Report<out T> {
        /**
         * TOTP is off, or begun and not yet confirmed.
         */
        public fun off(): T

        /**
         * TOTP is on, with the recovery codes left, the codes given, and the moment it was turned on.
         */
        public fun active(summary: SecondFactorSummary): T

        /**
         * The seed does not work, because a recovery code was spent or because a new one was begun over it and
         * not confirmed; this many recovery codes are unspent. The person turns TOTP on again.
         */
        public fun retired(recoveryCodesLeft: Int): T
    }
}
