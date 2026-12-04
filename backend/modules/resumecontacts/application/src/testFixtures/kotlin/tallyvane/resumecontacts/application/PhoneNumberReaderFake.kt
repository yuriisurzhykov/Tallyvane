package tallyvane.resumecontacts.application

import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader

/**
 * A phone reader that answers what it is told, for the tests of the use cases. A text it was not told about is
 * unreadable, and every call is remembered so that a test can see what was asked.
 */
class PhoneNumberReaderFake(private val answers: Map<String, PhoneNumberReading> = emptyMap()) : PhoneNumberReader {
    private val asked = mutableListOf<Pair<String, String>>()

    override fun read(raw: String, defaultRegion: String): PhoneNumberReading {
        asked += raw to defaultRegion
        return answers[raw] ?: PhoneNumberReading.Unreadable()
    }

    /**
     * Every text this reader was asked to read, with the region it was asked in.
     */
    fun askedWith(): List<Pair<String, String>> = asked.toList()

    override fun toString(): String = "PhoneNumberReaderFake(${answers.size})"
}
