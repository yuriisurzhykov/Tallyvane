package tallyvane.resumecontacts.domain.details

/**
 * One reason the contact details cannot be kept: the snake_case name of the field it is about, and the reason, such
 * as `too_long` or `not_an_email`.
 */
public class ResumeContactDetailsViolation(public val field: String, public val reason: String) {
    override fun equals(other: Any?): Boolean =
        other is ResumeContactDetailsViolation && other.field == field && other.reason == reason

    override fun hashCode(): Int = listOf(field, reason).hashCode()

    override fun toString(): String = "ResumeContactDetailsViolation($field, $reason)"
}
