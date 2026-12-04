package tallyvane.platform.llm.masking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import tallyvane.platform.kernel.Secret

private fun name(text: String) = PersonalValue(Secret(text), PersonalValueKind.Name)

private fun phone(text: String) = PersonalValue(Secret(text), PersonalValueKind.Phone)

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

            "keeps a plain number of seven digits or more with no sign, bracket, hyphen or ten-digit run" {
                PersonalValueMasking(emptyList()).mask("Revenue 2 000 000 dollars") shouldBe
                    "Revenue 2 000 000 dollars"
            }

            "hides a number that has a sign, a bracket, a hyphen or ten digits in a row" {
                listOf("+1 206 555 0100", "(206) 555-0100", "206-555-0100", "2065550100").forEach { number ->
                    PersonalValueMasking(emptyList()).mask("call $number now") shouldBe "call [[phone:1]] now"
                }
            }

            "keeps the period 2021-2023 even when a plain number follows it" {
                PersonalValueMasking(emptyList()).mask("2021-2023 2 000 000") shouldBe "2021-2023 2 000 000"
            }

            "hides the own phone number in every usual writing, with or without the country code" {
                val own = listOf(phone("+12065550100"))
                listOf(
                    "(206) 555-0100",
                    "206.555.0100",
                    "206 555 0100",
                    "+1 206 555 0100",
                    "206-555-0100",
                    "2065550100",
                    "12065550100",
                    "1 206 555 0100",
                ).forEach { number ->
                    PersonalValueMasking(own).mask("call $number now") shouldBe "call [[phone:1]] now"
                }
            }

            "hides a number saved without a plus in a writing with or without the leading one" {
                val own = listOf(phone("2065550100"))
                listOf("206 555 0100", "+1 206 555 0100", "12065550100").forEach { number ->
                    PersonalValueMasking(own).mask("call $number now") shouldBe "call [[phone:1]] now"
                }
            }

            "does not cut the own number out of a longer digit chain, which is hidden as one number" {
                val own = listOf(phone("+12065550100"))
                listOf("912065550100", "1206555010012", "+120655501009").forEach { chain ->
                    PersonalValueMasking(own).mask("code $chain") shouldBe "code [[phone:1]]"
                }
            }

            "does not replace a name inside a longer word, and replaces it at the edges of a text" {
                PersonalValueMasking(listOf(name("Ada"))).mask("Ada, Adapter and Ada.") shouldBe
                    "[[name:1]], Adapter and [[name:1]]."
            }

            "replaces a name right after a JSON escape of a line break, tab or carriage return" {
                val masked = PersonalValueMasking(listOf(name("Ada"))).mask("""{"text":"Hi\nAda\tAda\rAda, Adapter"}""")

                masked shouldBe """{"text":"Hi\n[[name:1]]\t[[name:1]]\r[[name:1]], Adapter"}"""
            }

            "replaces a name in a non-Latin alphabet, whatever its case, and gives each writing its own label" {
                val masking = PersonalValueMasking(listOf(name("Иван")))

                masking.mask("Привет, ИВАН и иван.") shouldBe "Привет, [[name:1]] и [[name:2]]."
                masking.unmask("[[name:1]] [[name:2]]") shouldBe "ИВАН иван"
            }

            "unmask gives back the exact writing of a value, with its case and its number format" {
                val masking = PersonalValueMasking(listOf(name("Ada"), phone("+12065550100")))
                val text = "ADA called (206) 555-0100, then 206.555.0100 and +1 206 555 0100."

                val masked = masking.mask(text)

                masked shouldBe "[[name:1]] called [[phone:1]], then [[phone:2]] and [[phone:3]]."
                masking.unmask(masked) shouldBe text
            }

            "keeps the JSON valid after the values are hidden and put back" {
                val masking = PersonalValueMasking(listOf(name("Ada \"Countess\" Lovelace"), phone("+12065550100")))
                val input = """{"name":"Ada \"Countess\" Lovelace","phone":"206.555.0100"}"""

                masking.mask(input) shouldBe """{"name":"[[name:1]]","phone":"[[phone:1]]"}"""
                val restored = masking.unmask("""{"reply":"[[name:1]] on [[phone:1]]"}""")
                Json.parseToJsonElement(restored).jsonObject["reply"]?.jsonPrimitive?.content shouldBe
                    "Ada \"Countess\" Lovelace on 206.555.0100"
            }

            "finds a value by the same rules that mask uses" {
                val masking = PersonalValueMasking(listOf(name("Ada"), phone("+12065550100")))

                masking.leaksIn("Adapter") shouldBe false
                masking.leaksIn("""Hi\nAda""") shouldBe true
                masking.leaksIn("call 206.555.0100") shouldBe true
                masking.leaksIn("912065550100") shouldBe false
                masking.leaksIn(masking.mask("Ada, call 206.555.0100")) shouldBe false
            }

            "hides a North American number in groups of three, three and four, with or without a leading 1" {
                val numbers = listOf("206 555 0100", "206.555.0100", "206 555.0100", "1 206 555 0100", "1.206.555.0100")
                numbers.forEach { number ->
                    PersonalValueMasking(emptyList()).mask("call $number now") shouldBe "call [[phone:1]] now"
                }
            }

            "hides such a number right after a JSON escape of a line break" {
                PersonalValueMasking(emptyList()).mask("""{"text":"Hi\n206 555 0100"}""") shouldBe
                    """{"text":"Hi\n[[phone:1]]"}"""
            }

            "keeps counts of three groups and a period visible, as the model needs them" {
                PersonalValueMasking(emptyList()).mask("2 000 000 and 2 000 000 000 and 2021-2023") shouldBe
                    "2 000 000 and 2 000 000 000 and 2021-2023"
            }

            "does not find a group of three, three and four that touches a longer digit run" {
                PersonalValueMasking(emptyList()).mask("9206 555 0100 and 206 555 01001") shouldBe
                    "9206 555 0100 and 206 555 01001"
            }

            "puts back the exact writing of a number found by its groups" {
                val masking = PersonalValueMasking(emptyList())
                val text = "206.555.0100 and 1 206 555 0100"

                val masked = masking.mask(text)

                masked shouldBe "[[phone:1]] and [[phone:2]]"
                masking.unmask(masked) shouldBe text
            }

            "does not take node@18 for a mail address, as the mail shape needs a dot and a top-level part" {
                PersonalValueMasking(emptyList()).mask("host node@18 is up") shouldBe "host node@18 is up"
            }

            "hides a mail address that follows a JSON line break, and the masked JSON still parses" {
                val masked = PersonalValueMasking(emptyList()).mask("""{"text":"Hi\nada@example.org"}""")

                masked shouldBe """{"text":"Hi\n[[email:1]]"}"""
                Json.parseToJsonElement(masked).jsonObject["text"]?.jsonPrimitive?.content shouldBe "Hi\n[[email:1]]"
            }

            "hides a mail address after a JSON escape, a space or at the start, and the JSON still parses" {
                val prefixes = listOf("Hi\\n", "Hi\\\\", "Hi\\u000b", "Hi ", "")

                prefixes.forEach { prefix ->
                    val masked = PersonalValueMasking(emptyList()).mask("""{"text":"${prefix}ada@example.org"}""")

                    masked shouldBe """{"text":"$prefix[[email:1]]"}"""
                    Json.parseToJsonElement(masked).jsonObject["text"]?.jsonPrimitive?.content shouldBe
                        Json.parseToJsonElement("\"$prefix[[email:1]]\"").jsonPrimitive.content
                }
            }

            "returns a very long run of letters without an at sign unchanged, and quickly" {
                val run = "a".repeat(200_000)

                PersonalValueMasking(emptyList()).mask(run) shouldBe run
            }

            "hides a plus-led number with dots between its digits" {
                PersonalValueMasking(emptyList()).mask("call +44.20.7946.0958 now") shouldBe "call [[phone:1]] now"
            }

            "hides own and grouped numbers written with no-break spaces and en dashes" {
                val spaced = "call 206\u00A0555\u00A00100 now"
                val dashed = "call 206\u2013555\u20130100 now"

                PersonalValueMasking(listOf(phone("+12065550100"))).mask(spaced) shouldBe "call [[phone:1]] now"
                PersonalValueMasking(emptyList()).mask(spaced) shouldBe "call [[phone:1]] now"
                PersonalValueMasking(listOf(phone("+12065550100"))).mask(dashed) shouldBe "call [[phone:1]] now"
            }

            "ignores a saved value with fewer than three digits" {
                PersonalValueMasking(listOf(phone("5"))).mask("I have 5 cats and 55") shouldBe "I have 5 cats and 55"
            }

            "finds a name after a JSON escape of a backspace, a form feed or a unicode character" {
                val masking = PersonalValueMasking(listOf(name("Ada")))

                masking.mask("{\"text\":\"Hi\\bAda\\fAda\\u0041Ada\"}") shouldBe
                    "{\"text\":\"Hi\\b[[name:1]]\\f[[name:1]]\\u0041[[name:1]]\"}"
            }
        },
    )
