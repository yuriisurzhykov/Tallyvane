package tallyvane.resumecontacts.application

import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader

/**
 * The scripted reader judged by the same suite the library adapter is judged by.
 */
class PhoneNumberReaderFakeSpec : PhoneNumberReaderConformance() {
    override fun fresh(): PhoneNumberReader = PhoneNumberReaderFake(PhoneNumberReaderConformance.CASES)
}
