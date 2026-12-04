package tallyvane.resumecontacts.infrastructure.libphonenumber

import com.google.i18n.phonenumbers.NumberParseException
import com.google.i18n.phonenumbers.PhoneNumberUtil
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat
import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader

/**
 * [PhoneNumberReader] over Google's libphonenumber: a number is read in the default region when it has no country code,
 * and kept only when the library says it is valid and it carries no extension, which E.164 cannot hold.
 */
internal class LibphonenumberPhoneNumberReader : PhoneNumberReader {
    private val library: PhoneNumberUtil = PhoneNumberUtil.getInstance()

    override fun read(raw: String, defaultRegion: String): PhoneNumberReading = try {
        val parsed = library.parse(raw, defaultRegion)
        if (parsed.hasExtension() || !library.isValidNumber(parsed)) {
            PhoneNumberReading.Unreadable()
        } else {
            PhoneNumberReading.Read(library.format(parsed, PhoneNumberFormat.E164))
        }
    } catch (unparsable: NumberParseException) {
        // The library reports text it cannot parse by throwing; for the reader that is an answer, not a failure.
        PhoneNumberReading.Unreadable()
    }

    override fun toString(): String = "LibphonenumberPhoneNumberReader"
}
