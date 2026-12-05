package tallyvane.resume.application.flow

import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import tallyvane.resumecontacts.contract.model.ResumeContactDetailsView

/**
 * Turns the contact details of an account into the header of a resume. A North American phone number is shown as
 * `+1 206-555-0100`; any other phone number is shown the way it is stored.
 */
public class ResumeHeaderContactsFlow {
    private val northAmericanPhone = Regex("""\+1(\d{3})(\d{3})(\d{4})""")

    /**
     * The header of a resume for the contact details [details].
     */
    public fun headerOf(details: ResumeContactDetailsView): ResumeHeaderContacts = ResumeHeaderContacts(
        name = details.name,
        email = details.email,
        phone = shownPhone(details.phone),
        city = details.city,
        address = details.address,
        github = details.github,
        linkedin = details.linkedin,
    )

    private fun shownPhone(phone: String?): String? {
        val parts = phone?.let { northAmericanPhone.matchEntire(it) } ?: return phone
        val (area, exchange, line) = parts.destructured
        return "+1 $area-$exchange-$line"
    }

    override fun toString(): String = "ResumeHeaderContactsFlow"
}
