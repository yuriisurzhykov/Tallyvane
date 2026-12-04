package tallyvane.vacancies.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.catalog.contract.SkillCatalogFake
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsOutcome
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsRequest
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsUseCase
import tallyvane.vacancies.contract.event.VacancyRequirementsExtractedEvent
import tallyvane.vacancies.domain.requirement.ProposedVacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily."

private fun kotlinAnswer(): VacancyExtractionOutcome.Extracted = VacancyExtractionOutcome.Extracted(
    VacancyEmployer("Acme", "Engineer"),
    listOf(proposal("Kotlin daily", listOf("kotlin"))),
)

private fun proposal(phrase: String, skills: List<String>): ProposedVacancyRequirement =
    ProposedVacancyRequirement(phrase, "Writes $phrase.", VacancyRequirementPriority.Required, skills)

private class ExtractSetup(answer: VacancyExtractionOutcome) {
    val vacancies = VacancyRepositoryFake()
    val extractor = VacancyRequirementExtractorFake(answer)
    val transactions = TransactionRunnerFake()
    val events = EventPublisherFake()

    init {
        vacancies.save(Vacancy.saved(VACANCY, ADA, TEXT, null, AT))
    }

    fun useCase(): ExtractVacancyRequirementsUseCase = ExtractVacancyRequirementsUseCase.ExtractVacancyRequirements(
        vacancies,
        extractor,
        SkillCatalogFake(),
        transactions,
        IdGeneratorFake(),
        ClockFake(AT),
        events,
    )

    fun commits(): Int = transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }

    suspend fun extract(account: Uuid, vacancy: Uuid = VACANCY): ExtractVacancyRequirementsOutcome =
        useCase().extract(ExtractVacancyRequirementsRequest(account, vacancy))
}

class ExtractVacancyRequirementsSpec :
    StringSpec(
        {
            "reads the requirements of a saved vacancy and keeps those that hold in its text" {
                val answer = VacancyExtractionOutcome.Extracted(
                    VacancyEmployer("Acme", "Engineer"),
                    listOf(proposal("Kotlin daily", listOf("kotlin", "cobol")), proposal("Haskell", listOf("kotlin"))),
                )
                val setup = ExtractSetup(answer)

                val extracted = setup.extract(ADA).shouldBeInstanceOf<ExtractVacancyRequirementsOutcome.Extracted>()

                extracted.vacancy.requirements shouldHaveSize 1
                extracted.vacancy.requirements.single().skills shouldBe listOf("kotlin")
                setup.vacancies.find(VACANCY)?.hasRequirements() shouldBe true
                setup.events.events.single().shouldBeInstanceOf<VacancyRequirementsExtractedEvent>()
                setup.commits() shouldBe 1
                setup.extractor.texts.size shouldBe 1
            }

            "answers a vacancy that already has requirements without asking the model again" {
                val setup = ExtractSetup(kotlinAnswer())
                setup.extract(ADA)
                val commitsBefore = setup.commits()

                val again = setup.extract(ADA).shouldBeInstanceOf<ExtractVacancyRequirementsOutcome.Extracted>()

                again.vacancy.requirements shouldHaveSize 1
                setup.extractor.texts.size shouldBe 1
                setup.commits() shouldBe commitsBefore
            }

            "refuses a vacancy of another account as unknown, and asks the model for nothing" {
                val setup = ExtractSetup(VacancyExtractionOutcome.Unavailable())

                setup.extract(GRACE) shouldBe ExtractVacancyRequirementsOutcome.Failed.UnknownVacancy()

                setup.extractor.texts.shouldBeEmpty()
            }

            "refuses a missing vacancy as unknown" {
                val setup = ExtractSetup(VacancyExtractionOutcome.Unavailable())

                setup.extract(ADA, Uuid.parse("00000000-0000-7000-8000-0000000000ff")) shouldBe
                    ExtractVacancyRequirementsOutcome.Failed.UnknownVacancy()
            }

            "keeps nothing when the model cannot be reached" {
                val setup = ExtractSetup(VacancyExtractionOutcome.Unavailable())

                setup.extract(ADA) shouldBe ExtractVacancyRequirementsOutcome.Failed.ModelUnavailable()

                setup.vacancies.find(VACANCY)?.hasRequirements() shouldBe false
                setup.events.events.shouldBeEmpty()
            }

            "keeps nothing when the account has spent its budget" {
                val setup = ExtractSetup(VacancyExtractionOutcome.OverBudget())

                setup.extract(ADA) shouldBe ExtractVacancyRequirementsOutcome.Failed.BudgetSpent()

                setup.vacancies.find(VACANCY)?.hasRequirements() shouldBe false
            }

            "refuses when no proposed phrase is in the text, and writes nothing" {
                val setup = ExtractSetup(
                    VacancyExtractionOutcome.Extracted(
                        VacancyEmployer(null, null),
                        listOf(proposal("Haskell", listOf())),
                    ),
                )

                setup.extract(ADA) shouldBe ExtractVacancyRequirementsOutcome.Failed.NoRequirementsFound()

                setup.vacancies.find(VACANCY)?.hasRequirements() shouldBe false
                setup.events.events.shouldBeEmpty()
                setup.commits() shouldBe 0
            }
        },
    )
