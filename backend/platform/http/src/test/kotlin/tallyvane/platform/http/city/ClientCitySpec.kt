package tallyvane.platform.http.city

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

private const val LONG_CITY_LENGTH = 120

private const val CAP = 80

class ClientCitySpec :
    StringSpec(
        {
            "trims spaces and drops control characters" {
                ClientCity.of("  Kyiv\u0000\n\t ")?.name shouldBe "Kyiv"
            }

            "a missing, blank or control-only value gives no city" {
                ClientCity.of(null) shouldBe null
                ClientCity.of("") shouldBe null
                ClientCity.of("   \u0001 ") shouldBe null
            }

            "caps a long value at 80 characters" {
                ClientCity.of("a".repeat(LONG_CITY_LENGTH))?.name shouldBe "a".repeat(CAP)
            }

            "keeps a character made of two UTF-16 units whole when it is cut" {
                val cut = "a".repeat(CAP - 1) + "😀😀"
                ClientCity.of(cut)?.name shouldBe "a".repeat(CAP - 1) + "😀"
            }

            "its toString carries only the length, never the city" {
                ClientCity.of("Kyiv").toString() shouldBe "ClientCity(length=4)"
            }
        },
    )
