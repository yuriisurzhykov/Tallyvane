package tallyvane.jobpreferences.domain.preferences

/**
 * One reason the preferences cannot be kept: the wire name of the field it is about, and the reason, such as
 * `out_of_range`, `too_many` or `too_long`.
 */
public class JobSearchPreferencesViolation(public val field: String, public val reason: String) {
    override fun equals(other: Any?): Boolean =
        other is JobSearchPreferencesViolation && other.field == field && other.reason == reason

    override fun hashCode(): Int = listOf(field, reason).hashCode()

    override fun toString(): String = "JobSearchPreferencesViolation($field, $reason)"
}
