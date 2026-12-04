package tallyvane.platform.llm.masking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.slf4j.Logger
import org.slf4j.helpers.NOPLogger
import tallyvane.platform.kernel.Secret
import tallyvane.platform.llm.ModelCall
import tallyvane.platform.llm.ModelFake
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val QUIET: Logger = NOPLogger.NOP_LOGGER
private val ADA_VALUES = listOf(
    PersonalValue(Secret("Ada Lovelace"), PersonalValueKind.Name),
    PersonalValue(Secret("ada@example.com"), PersonalValueKind.Email),
)
private val ADA_PROVIDER = PersonalValuesProvider { account -> if (account == ADA) ADA_VALUES else emptyList() }

private fun call(input: String, account: Uuid = ADA): ModelCall =
    ModelCall("extract_facts@1", ModelTier.Fast, "Extract.", input, account)

class PersonalValuesMaskingModelSpec :
    StringSpec(
        {
            "keeps a known name away from the inner model and puts it back in the answer" {
                val inner = ModelFake().answers("extract_facts@1", "Hello [[name:1]].")
                val model = PersonalValuesMaskingModel(inner, listOf(ADA_PROVIDER), QUIET)

                val reply = model.ask(call("""{"name":"Ada Lovelace"}"""))

                inner.calls.single().input shouldBe """{"name":"[[name:1]]"}"""
                reply.shouldBeInstanceOf<ModelReply.Answered>().text shouldBe "Hello Ada Lovelace."
            }

            "masks a mail address, a link and a phone number that nobody listed" {
                val inner = ModelFake().answers("extract_facts@1", "ok")
                val model = PersonalValuesMaskingModel(inner, listOf(ADA_PROVIDER), QUIET)

                model.ask(call("""{"text":"grace@example.org https://example.org +44 7946 0958"}"""))

                inner.calls.single().input shouldBe """{"text":"[[email:1]] [[link:1]] [[phone:1]]"}"""
            }

            "passes an input without personal data through unchanged when no provider has values" {
                val inner = ModelFake().answers("extract_facts@1", "ok")
                val model = PersonalValuesMaskingModel(inner, listOf(PersonalValuesProvider { emptyList() }), QUIET)

                val reply = model.ask(call("""{"goal":"Read more"}""", GRACE))

                inner.calls.single().input shouldBe """{"goal":"Read more"}"""
                reply.shouldBeInstanceOf<ModelReply.Answered>().text shouldBe "ok"
            }

            "passes a refusal of the inner model through unchanged" {
                val inner = ModelFake().replies("extract_facts@1", ModelReply.OverBudget())
                val model = PersonalValuesMaskingModel(inner, listOf(ADA_PROVIDER), QUIET)

                model.ask(call("""{"name":"Ada Lovelace"}""")).shouldBeInstanceOf<ModelReply.OverBudget>()
            }

            "hides the account's own phone number in a writing with dots from the inner model" {
                val inner = ModelFake().answers("extract_facts@1", "ok")
                val phone = PersonalValuesProvider {
                    listOf(PersonalValue(Secret("+12065550100"), PersonalValueKind.Phone))
                }
                val model = PersonalValuesMaskingModel(inner, listOf(phone), QUIET)

                model.ask(call("""{"text":"206.555.0100"}"""))

                inner.calls.single().input shouldBe """{"text":"[[phone:1]]"}"""
            }
        },
    )
