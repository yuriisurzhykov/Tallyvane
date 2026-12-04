package tallyvane.platform.llm.masking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tallyvane.platform.kernel.Secret

private fun name(text: String) = PersonalValue(Secret(text), PersonalValueKind.Name)

class PersonalValueMaskingSpec :
    StringSpec(
        {
            "replaces a known value, the longest first, whatever its case" {
                val masking = PersonalValueMasking(listOf(name("Ada Lovelace"), name("Ada")))

                masking.mask("Hello ADA LOVELACE and ada") shouldBe "Hello [[name:1]] and [[name:2]]"
            }

            "skips a known value shorter than three letters" {
                val masking = PersonalValueMasking(listOf(name("Al")))

                masking.mask("Al and Ali") shouldBe "Al and Ali"
            }

            "replaces a mail address, a link and a phone number that nobody listed" {
                val masking = PersonalValueMasking(emptyList())

                masking.mask(
                    "Write to grace@example.org, see https://example.org/cv, call +44 (20) 7946 0958.",
                ) shouldBe
                    "Write to [[email:1]], see [[link:1]], call [[phone:1]]."
            }

            "keeps years and small numbers that are not phone numbers" {
                val masking = PersonalValueMasking(emptyList())

                masking.mask("Worked 2021-2023 on 300 payments.") shouldBe "Worked 2021-2023 on 300 payments."
            }

            "gives one label to every occurrence of one value" {
                val masking = PersonalValueMasking(listOf(name("Ada")))

                masking.mask("Ada wrote to Ada.") shouldBe "[[name:1]] wrote to [[name:1]]."
            }

            "masks a value with a quote inside JSON and puts it back so that the JSON still parses" {
                val masking = PersonalValueMasking(listOf(name("Ada \"Countess\" Lovelace")))

                val masked = masking.mask("""{"name":"Ada \"Countess\" Lovelace"}""")
                masked shouldBe """{"name":"[[name:1]]"}"""

                val restored = masking.unmask("""{"reply":"Hi [[name:1]]"}""")
                Json.parseToJsonElement(restored).jsonObject["reply"]?.jsonPrimitive?.content shouldBe
                    "Hi Ada \"Countess\" Lovelace"
            }

            "keeps a label it did not make" {
                val masking = PersonalValueMasking(listOf(name("Ada")))

                masking.unmask("[[name:9]] and [[email:1]]") shouldBe "[[name:9]] and [[email:1]]"
            }

            "reports a listed value still in the text, ignoring case, and none once it is masked" {
                val masking = PersonalValueMasking(listOf(name("Ada")))

                masking.leaksIn("say ADA") shouldBe true
                masking.leaksIn(masking.mask("say ADA")) shouldBe false
            }
        },
    )
