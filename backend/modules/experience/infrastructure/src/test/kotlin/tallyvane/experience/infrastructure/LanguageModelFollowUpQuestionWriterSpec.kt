package tallyvane.experience.infrastructure

import io.kotest.matchers.shouldBe
import tallyvane.experience.application.FollowUpQuestionWriterConformance
import tallyvane.experience.application.model.FollowUpQuestionOutcome
import tallyvane.experience.application.model.FollowUpQuestionRequest
import tallyvane.experience.application.port.model.FollowUpQuestionWriter
import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import tallyvane.experience.infrastructure.model.LanguageModelFollowUpQuestionWriter
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.llm.ModelFake
import tallyvane.platform.llm.ModelReply
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private const val SPEC = "write_follow_up_question@1"
private val REQUEST = FollowUpQuestionRequest(
    MissingExperienceDetailKind.PersonalContribution,
    checkNotNull(UntrustedText.of("We moved to Kotlin.")),
    ADA,
)

private suspend fun written(answer: String): FollowUpQuestionOutcome =
    LanguageModelFollowUpQuestionWriter(ModelFake().answers(SPEC, answer)).write(REQUEST)

class LanguageModelFollowUpQuestionWriterSpec : FollowUpQuestionWriterConformance() {
    override fun fresh(): FollowUpQuestionWriter = LanguageModelFollowUpQuestionWriter(ModelFake())

    init {
        "reads the question of a well-formed answer, wrapped in a code block or not" {
            val answer = """{"status":"question","question":"What was your part?"}"""

            written(answer) shouldBe FollowUpQuestionOutcome.Question("What was your part?")
            written("```json\n$answer\n```") shouldBe FollowUpQuestionOutcome.Question("What was your part?")
        }

        "reads that there is nothing to ask" {
            written("""{"status":"nothing_to_ask","question":null}""") shouldBe FollowUpQuestionOutcome.NothingToAsk()
        }

        "is undecided about an unsure, unreadable, blank or over-long answer" {
            val long = "a".repeat(201)

            listOf(
                """{"status":"unsure"}""",
                """{"status":"question","question":" "}""",
                """{"status":"question","question":"$long"}""",
                """{"status":"maybe","question":"Why?"}""",
                "Why did you do it?",
            ).map { written(it) } shouldBe List(5) { FollowUpQuestionOutcome.Undecided() }
        }

        "is undecided when the model cannot be asked" {
            val spent = ModelFake().replies(SPEC, ModelReply.OverBudget())

            LanguageModelFollowUpQuestionWriter(spent).write(REQUEST) shouldBe FollowUpQuestionOutcome.Undecided()
        }

        "sends the words and the missing detail as JSON values" {
            val model = ModelFake()

            LanguageModelFollowUpQuestionWriter(model).write(REQUEST)

            model.calls.single().input shouldBe
                """{"words":"We moved to Kotlin.","missing":"personal_contribution"}"""
        }
    }
}
