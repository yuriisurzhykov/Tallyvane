package tallyvane.resume.domain.snapshot

/**
 * The contact details printed in the header of a resume. Each field is null when the person left it empty.
 *
 * The values are personal, so the text of this holder never shows them.
 */
@Suppress("LongParameterList") // The fields a header may carry.
public class ResumeHeaderContacts(
    public val name: String?,
    public val email: String?,
    public val phone: String?,
    public val city: String?,
    public val address: String?,
    public val github: String?,
    public val linkedin: String?,
) {
    override fun equals(other: Any?): Boolean = other is ResumeHeaderContacts &&
        other.name == name &&
        other.email == email &&
        other.phone == phone &&
        other.city == city &&
        other.address == address &&
        other.github == github &&
        other.linkedin == linkedin

    override fun hashCode(): Int = listOf(name, email, phone, city, address, github, linkedin).hashCode()

    override fun toString(): String = "ResumeHeaderContacts"
}
