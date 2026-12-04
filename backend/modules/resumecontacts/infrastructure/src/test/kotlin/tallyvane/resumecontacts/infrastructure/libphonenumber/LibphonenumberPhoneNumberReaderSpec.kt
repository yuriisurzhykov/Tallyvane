package tallyvane.resumecontacts.infrastructure.libphonenumber

import tallyvane.resumecontacts.application.PhoneNumberReaderConformance
import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader
import tallyvane.resumecontacts.infrastructure.factory.ResumeContactsInfrastructureFactory

/**
 * The libphonenumber adapter judged by the suite the scripted reader also passes, with no database involved.
 */
class LibphonenumberPhoneNumberReaderSpec : PhoneNumberReaderConformance() {
    override fun fresh(): PhoneNumberReader = ResumeContactsInfrastructureFactory().phoneNumbers()
}
