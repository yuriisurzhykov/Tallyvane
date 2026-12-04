package tallyvane.vacancies.domain.vacancy

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class VacancyTextFingerprintSpec :
    StringSpec(
        {
            "gives the same fingerprint to a text that differs only in spacing and capitals" {
                VacancyTextFingerprint.of("Backend  Engineer\n\nKotlin") shouldBe
                    VacancyTextFingerprint.of("backend engineer kotlin")
            }

            "gives different fingerprints to different texts" {
                VacancyTextFingerprint.of("Backend engineer") shouldNotBe VacancyTextFingerprint.of("Frontend engineer")
            }

            "is a sha-256 in lowercase hexadecimal, sixty-four digits long" {
                VacancyTextFingerprint.of("x").hex() shouldBe
                    "2d711642b726b04401627ca9fbac32f5c8530fb1903cc4db02258717921a4881"
            }

            "is restored from its stored hexadecimal, unchanged" {
                val made = VacancyTextFingerprint.of("Backend engineer")

                VacancyTextFingerprint.restore(made.hex()) shouldBe made
            }
        },
    )
