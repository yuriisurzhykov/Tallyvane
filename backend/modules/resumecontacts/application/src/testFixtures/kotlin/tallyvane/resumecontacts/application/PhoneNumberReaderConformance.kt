package tallyvane.resumecontacts.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.application.port.phone.PhoneNumberReader

/**
 * What every implementation of [PhoneNumberReader] must answer, whether it reads with a phone library or with a fake
 * that is told the answers. Hostile text is an answer, never a failure.
 */
abstract class PhoneNumberReaderConformance : StringSpec() {
    protected abstract fun fresh(): PhoneNumberReader

    companion object {
        /**
         * The default region the cases are read in.
         */
        const val REGION = "US"

        /**
         * Each typed text with the reading every implementation must give it in [REGION].
         */
        val CASES: Map<String, PhoneNumberReading> = mapOf(
            "+1 (206) 555-0100" to PhoneNumberReading.Read("+12065550100"),
            "(206) 555-0100" to PhoneNumberReading.Read("+12065550100"),
            "206.555.0100" to PhoneNumberReading.Read("+12065550100"),
            "+44 20 7946 0958" to PhoneNumberReading.Read("+442079460958"),
            "206 555 0100 ext. 12" to PhoneNumberReading.Unreadable(),
            "206 555 0100 x12" to PhoneNumberReading.Unreadable(),
            "not a phone" to PhoneNumberReading.Unreadable(),
            "555-01" to PhoneNumberReading.Unreadable(),
            "+" to PhoneNumberReading.Unreadable(),
            "1".repeat(300) to PhoneNumberReading.Unreadable(),
        )
    }

    init {
        "reads a number with its country code as E.164" {
            val reader = fresh()

            reader.read("+1 (206) 555-0100", REGION) shouldBe PhoneNumberReading.Read("+12065550100")
        }

        "reads a number without a country code in the default region" {
            val reader = fresh()

            reader.read("(206) 555-0100", REGION) shouldBe PhoneNumberReading.Read("+12065550100")
            reader.read("206.555.0100", REGION) shouldBe PhoneNumberReading.Read("+12065550100")
        }

        "reads a valid number of another country with its own country code" {
            val reader = fresh()

            reader.read("+44 20 7946 0958", REGION) shouldBe PhoneNumberReading.Read("+442079460958")
        }

        "refuses a number that carries an extension, because E.164 cannot keep it" {
            val reader = fresh()

            reader.read("206 555 0100 ext. 12", REGION) shouldBe PhoneNumberReading.Unreadable()
            reader.read("206 555 0100 x12", REGION) shouldBe PhoneNumberReading.Unreadable()
        }

        "refuses a text that is not a phone number, and does not fail" {
            val reader = fresh()

            reader.read("not a phone", REGION) shouldBe PhoneNumberReading.Unreadable()
            reader.read("555-01", REGION) shouldBe PhoneNumberReading.Unreadable()
            reader.read("+", REGION) shouldBe PhoneNumberReading.Unreadable()
            reader.read("1".repeat(300), REGION) shouldBe PhoneNumberReading.Unreadable()
        }
    }
}
