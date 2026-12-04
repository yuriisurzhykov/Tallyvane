package tallyvane.resumecontacts.contract.model

/**
 * The contact details of an account as a neighbouring module reads them: seven optional texts, null where absent.
 *
 * The texts are personal, so this view never shows them in its own text.
 */
@Suppress("LongParameterList") // The fields a header may carry.
public class ResumeContactDetailsView(
    public val name: String?,
    public val email: String?,
    public val phone: String?,
    public val city: String?,
    public val address: String?,
    public val github: String?,
    public val linkedin: String?,
) {
    override fun equals(other: Any?): Boolean = other is ResumeContactDetailsView &&
        other.name == name &&
        other.email == email &&
        other.phone == phone &&
        other.city == city &&
        other.address == address &&
        other.github == github &&
        other.linkedin == linkedin

    override fun hashCode(): Int = listOf(name, email, phone, city, address, github, linkedin).hashCode()

    override fun toString(): String = "ResumeContactDetailsView"
}
