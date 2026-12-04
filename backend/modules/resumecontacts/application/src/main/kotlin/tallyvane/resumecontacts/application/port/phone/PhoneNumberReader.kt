package tallyvane.resumecontacts.application.port.phone

import tallyvane.resumecontacts.application.model.PhoneNumberReading

/**
 * Reads a phone number as a person typed it, in any spelling, and gives it back in E.164 when it is valid.
 *
 * A number without a country code is read in [defaultRegion], an ISO 3166 code such as `US`. The reading never
 * throws: text it cannot make sense of is an [PhoneNumberReading.Unreadable] answer.
 */
public interface PhoneNumberReader {
    /**
     * Reads [raw] in [defaultRegion] when it has no country code.
     */
    public fun read(raw: String, defaultRegion: String): PhoneNumberReading
}
