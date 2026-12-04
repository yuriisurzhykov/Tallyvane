package tallyvane.vacancies.infrastructure

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.llm.ModelFake
import tallyvane.platform.llm.ModelReply
import tallyvane.platform.llm.ModelTier
import tallyvane.vacancies.application.VacancyRequirementExtractorConformance
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.port.model.VacancyRequirementExtractor
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.infrastructure.model.LanguageModelVacancyRequirementExtractor
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private const val SPEC = "extract_vacancy_requirements@1"
private val TEXT = checkNotNull(UntrustedText.of("Backend engineer. We use \"Kotlin\" daily."))
private const val GOOD_ANSWER = """{"company":"Acme","position":"Engineer","requirements":""" +
    """[{"phrase":"Kotlin daily","summary":"Writes Kotlin.","priority":"required","skills":["kotlin"]}]}"""

class LanguageModelVacancyRequirementExtractorSpec : VacancyRequirementExtractorConformance() {
    override fun fresh(): VacancyRequirementExtractor =
        LanguageModelVacancyRequirementExtractor(ModelFake(), listOf("kotlin"))

    init {
        "reads the employer and the requirements of a well-formed answer" {
            val model = ModelFake().answers(SPEC, GOOD_ANSWER)

            val outcome = LanguageModelVacancyRequirementExtractor(model, listOf("kotlin")).extract(TEXT, ADA)

            val extracted = outcome.shouldBeInstanceOf<VacancyExtractionOutcome.Extracted>()
            extracted.employer.company shouldBe "Acme"
            extracted.requirements shouldHaveSize 1
            extracted.requirements.single().priority shouldBe VacancyRequirementPriority.Required
        }

        "reads a well-formed answer wrapped in a json code block" {
            val model = ModelFake().answers(SPEC, "```json\n$GOOD_ANSWER\n```")

            val outcome = LanguageModelVacancyRequirementExtractor(model, listOf("kotlin")).extract(TEXT, ADA)

            outcome.shouldBeInstanceOf<VacancyExtractionOutcome.Extracted>().requirements shouldHaveSize 1
        }

        "takes an answer that is not the spec's JSON as unavailable" {
            val model = ModelFake().answers(SPEC, "Sure! Here are the requirements.")

            LanguageModelVacancyRequirementExtractor(model, listOf("kotlin")).extract(TEXT, ADA) shouldBe
                VacancyExtractionOutcome.Unavailable()
        }

        "takes a priority the spec does not name as unavailable" {
            val model = ModelFake().answers(
                SPEC,
                """{"requirements":[{"phrase":"Kotlin daily","summary":"x","priority":"maybe","skills":[]}]}""",
            )

            LanguageModelVacancyRequirementExtractor(model, listOf("kotlin")).extract(TEXT, ADA) shouldBe
                VacancyExtractionOutcome.Unavailable()
        }

        "asks the fast tier under the spec's name, with the text sent as a JSON string" {
            val model = ModelFake().answers(SPEC, GOOD_ANSWER)

            LanguageModelVacancyRequirementExtractor(model, listOf("kotlin")).extract(TEXT, ADA)

            val call = model.calls.single()
            call.spec shouldBe SPEC
            call.tier shouldBe ModelTier.Fast
            call.input shouldContain "\\\"Kotlin\\\""
        }

        "takes a model that cannot answer as unavailable, and a spent budget as over budget" {
            val unavailable = ModelFake().replies(SPEC, ModelReply.Unavailable("no key"))
            val spent = ModelFake().replies(SPEC, ModelReply.OverBudget())

            LanguageModelVacancyRequirementExtractor(unavailable, listOf("kotlin")).extract(TEXT, ADA) shouldBe
                VacancyExtractionOutcome.Unavailable()
            LanguageModelVacancyRequirementExtractor(spent, listOf("kotlin")).extract(TEXT, ADA) shouldBe
                VacancyExtractionOutcome.OverBudget()
        }
    }
}
