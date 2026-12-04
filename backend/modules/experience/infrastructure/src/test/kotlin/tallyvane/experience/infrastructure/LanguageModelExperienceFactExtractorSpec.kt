package tallyvane.experience.infrastructure

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.application.ExperienceFactExtractorConformance
import tallyvane.experience.application.model.ExperienceCorrectionRequest
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceExtractionRequest
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.port.model.ExperienceFactExtractor
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.WorkMonth
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.infrastructure.model.LanguageModelExperienceFactExtractor
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.llm.ModelFake
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private const val SPEC = "extract_experience_facts@2"
private const val CORRECTION_SPEC = "correct_experience_fact@2"
private val WORDS = checkNotNull(UntrustedText.of("At Acme I wrote \"billing\". I also mentored."))

private const val GOOD_ANSWER =
    """{"workplaces":[{"company":"Acme","position":" ","started":"2020-03","ended":"2022"}],""" +
        """"facts":[{"category":"project","textEn":"Wrote billing","quotes":["I wrote"],"figures":[],""" +
        """"tech":[],"skills":["kotlin"],"workplace":0},""" +
        """{"category":"mentoring","textEn":"Mentored","quotes":["I also mentored"],"workplace":null}]}"""

private fun answerWithDates(started: String, ended: String): String =
    """{"workplaces":[{"company":"Acme","position":null,"started":$started,"ended":$ended}],"facts":[]}"""

private fun extractor(model: ModelFake): ExperienceFactExtractor =
    LanguageModelExperienceFactExtractor(model, listOf("kotlin"))

private suspend fun read(answer: String): ExperienceExtractionOutcome =
    extractor(ModelFake().answers(SPEC, answer)).extract(ExperienceExtractionRequest(WORDS, ADA, null))

private suspend fun placeOf(started: String, ended: String): WorkPeriod {
    val outcome = read(answerWithDates(started, ended))
    outcome.shouldBeInstanceOf<ExperienceExtractionOutcome.Extracted>()
    return outcome.workplaces.single().period
}

private val HEARD = ExperienceExtractionOutcome.Extracted(
    listOf(
        HeardExperienceWorkplace(
            "Acme",
            null,
            WorkPeriod(WorkMonth.ofMonth(2020, 3), WorkMonth.ofYear(2022)),
            listOf(
                ProposedExperienceFact(
                    ExperienceFactCategory.Project,
                    "Wrote billing",
                    listOf("I wrote"),
                    emptyList(),
                    emptyList(),
                    listOf("kotlin"),
                ),
            ),
        ),
    ),
    listOf(
        ProposedExperienceFact(
            ExperienceFactCategory.Mentoring,
            "Mentored",
            listOf("I also mentored"),
            emptyList(),
            emptyList(),
            emptyList(),
        ),
    ),
)

class LanguageModelExperienceFactExtractorSpec : ExperienceFactExtractorConformance() {
    override fun fresh(): ExperienceFactExtractor = extractor(ModelFake())

    init {
        "reads the places of a well-formed answer with their facts, and keeps a bare year" {
            read(GOOD_ANSWER) shouldBe HEARD
        }

        "reads a well-formed answer wrapped in a json code block" {
            read("```json\n$GOOD_ANSWER\n```") shouldBe HEARD
        }

        "keeps a month, and a bare year where the month was not said" {
            placeOf("\"2020-03\"", "\"2022\"") shouldBe WorkPeriod(WorkMonth.ofMonth(2020, 3), WorkMonth.ofYear(2022))
            placeOf("\"1900\"", "null") shouldBe WorkPeriod(WorkMonth.ofYear(1900), null)
        }

        "keeps no date that has a day, a loose month, a year out of range or a length of time" {
            placeOf("\"2020-03-15\"", "null") shouldBe WorkPeriod(null, null)
            placeOf("\"2020-3\"", "null") shouldBe WorkPeriod(null, null)
            placeOf("\"1899\"", "null") shouldBe WorkPeriod(null, null)
            placeOf("\"2100\"", "null") shouldBe WorkPeriod(null, null)
            placeOf("\"3-5 years\"", "\"5 years\"") shouldBe WorkPeriod(null, null)
            placeOf("\"2020-03\"", "\"2022-13\"") shouldBe WorkPeriod(WorkMonth.ofMonth(2020, 3), null)
        }

        "takes an answer that is not the spec's JSON as unavailable" {
            read("Sure! Here are the facts.") shouldBe ExperienceExtractionOutcome.Unavailable()
            read("""{"facts":[]}""") shouldBe ExperienceExtractionOutcome.Unavailable()
        }

        "takes a category the spec does not name as unavailable" {
            read("""{"workplaces":[],"facts":[{"category":"hobby","textEn":"x","quotes":["I wrote"]}]}""") shouldBe
                ExperienceExtractionOutcome.Unavailable()
        }

        "takes a fact of a place that is not listed as unavailable" {
            read(
                """{"workplaces":[],"facts":[{"category":"project","textEn":"x","quotes":["I"],"workplace":0}]}""",
            ) shouldBe ExperienceExtractionOutcome.Unavailable()
        }

        "asks the fast tier under the spec's name, with the words and the question sent as JSON values" {
            val model = ModelFake().answers(SPEC, GOOD_ANSWER)

            extractor(model).extract(ExperienceExtractionRequest(WORDS, ADA, "Which company was this at?"))

            val call = model.calls.single()
            call.spec shouldBe SPEC
            call.tier shouldBe ModelTier.Fast
            call.onBehalfOf shouldBe ADA
            call.input shouldContain "\\\"billing\\\""
            call.input shouldContain "\"topic\":\"Which company was this at?\""
        }

        "corrects under its own spec, with the old fact and quote beside the new words" {
            val model = ModelFake().answers(CORRECTION_SPEC, """{"workplaces":[],"facts":[]}""")

            val outcome = extractor(model)
                .extractCorrection(ExperienceCorrectionRequest("Led five", "I led five", WORDS, ADA))

            outcome.shouldBeInstanceOf<ExperienceExtractionOutcome.Extracted>()
            model.calls.single().spec shouldBe CORRECTION_SPEC
            model.calls.single().input shouldContain "\"oldFact\":\"Led five\",\"oldQuote\":\"I led five\""
        }

        "takes a model that cannot answer as unavailable, and a spent budget as over budget" {
            val request = ExperienceExtractionRequest(WORDS, ADA, null)
            val unavailable = ModelFake().replies(SPEC, ModelReply.Unavailable("no key"))
            val spent = ModelFake().replies(SPEC, ModelReply.OverBudget())

            extractor(unavailable).extract(request) shouldBe ExperienceExtractionOutcome.Unavailable()
            extractor(spent).extract(request) shouldBe ExperienceExtractionOutcome.OverBudget()
        }
    }
}
