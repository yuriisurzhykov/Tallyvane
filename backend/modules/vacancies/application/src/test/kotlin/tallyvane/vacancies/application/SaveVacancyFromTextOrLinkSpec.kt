package tallyvane.vacancies.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkOutcome
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkRequest
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkUseCase
import tallyvane.vacancies.contract.event.VacancySavedEvent
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily."
private const val LINK = "https://example.test/jobs/1"
private const val PAGE_TEXT = "Senior backend engineer, Kotlin and Postgres."

private class SaveSetup(page: VacancyPageOutcome = VacancyPageOutcome.Unreadable()) {
    val vacancies = VacancyRepositoryFake()
    val pages = VacancyPageFetcherFake(page)
    val transactions = TransactionRunnerFake()
    val events = EventPublisherFake()

    fun useCase(): SaveVacancyFromTextOrLinkUseCase = SaveVacancyFromTextOrLinkUseCase.SaveVacancyFromTextOrLink(
        vacancies,
        pages,
        transactions,
        IdGeneratorFake(),
        ClockFake(AT),
        events,
    )

    fun commits(): Int = transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }

    suspend fun save(account: Uuid, textOrLink: String): SaveVacancyFromTextOrLinkOutcome =
        useCase().save(SaveVacancyFromTextOrLinkRequest(account, textOrLink))
}

class SaveVacancyFromTextOrLinkSpec :
    StringSpec(
        {
            "keeps pasted text as a new vacancy and announces it once in the same commit" {
                val setup = SaveSetup()

                val saved = setup.save(ADA, TEXT).shouldBeInstanceOf<SaveVacancyFromTextOrLinkOutcome.Saved>()

                setup.vacancies.find(saved.vacancyId)?.textFingerprint() shouldBe VacancyTextFingerprint.of(TEXT)
                setup.events.events.single().shouldBeInstanceOf<VacancySavedEvent>()
                setup.commits() shouldBe 1
            }

            "answers the same text again as already saved, and writes nothing more" {
                val setup = SaveSetup()
                val first = setup.save(ADA, TEXT).shouldBeInstanceOf<SaveVacancyFromTextOrLinkOutcome.Saved>()

                val again = setup.save(ADA, "backend   engineer. we use kotlin daily.")

                again shouldBe SaveVacancyFromTextOrLinkOutcome.AlreadySaved(first.vacancyId)
                setup.events.events.size shouldBe 1
                setup.commits() shouldBe 1
            }

            "reads the page a link names and keeps its text with the link" {
                val setup = SaveSetup(VacancyPageOutcome.Read(PAGE_TEXT, LINK))

                val saved = setup.save(ADA, LINK).shouldBeInstanceOf<SaveVacancyFromTextOrLinkOutcome.Saved>()

                setup.pages.requested shouldBe listOf(LINK)
                setup.vacancies.find(saved.vacancyId)?.textFingerprint() shouldBe VacancyTextFingerprint.of(PAGE_TEXT)
            }

            "refuses a link whose page cannot be read, opens no transaction and keeps nothing" {
                val setup = SaveSetup(VacancyPageOutcome.Unreadable())

                setup.save(ADA, LINK) shouldBe SaveVacancyFromTextOrLinkOutcome.Failed.PageUnreadable()

                setup.vacancies.ofAccount(ADA).shouldBeEmpty()
                setup.transactions.endings.shouldBeEmpty()
            }

            "keeps a sentence that only mentions a link as text, without reading it" {
                val setup = SaveSetup()

                val saved = setup.save(ADA, "Apply at $LINK today")
                    .shouldBeInstanceOf<SaveVacancyFromTextOrLinkOutcome.Saved>()

                setup.pages.requested.shouldBeEmpty()
                setup.vacancies.find(saved.vacancyId)?.textFingerprint() shouldBe
                    VacancyTextFingerprint.of("Apply at $LINK today")
            }

            "refuses blank text as empty and keeps nothing" {
                val setup = SaveSetup()

                setup.save(ADA, "   \n  ") shouldBe SaveVacancyFromTextOrLinkOutcome.Failed.Empty()

                setup.vacancies.ofAccount(ADA).shouldBeEmpty()
                setup.commits() shouldBe 0
            }

            "refuses text longer than the backend keeps and keeps nothing" {
                val setup = SaveSetup()
                val long = "x".repeat(tallyvane.platform.kernel.UntrustedText.LIMIT + 1)

                setup.save(ADA, long) shouldBe SaveVacancyFromTextOrLinkOutcome.Failed.TooLong()

                setup.vacancies.ofAccount(ADA).shouldBeEmpty()
            }

            "keeps the same text of another account as a vacancy of its own" {
                val setup = SaveSetup()
                setup.save(ADA, TEXT)

                val other = setup.save(GRACE, TEXT).shouldBeInstanceOf<SaveVacancyFromTextOrLinkOutcome.Saved>()

                setup.vacancies.ofAccount(GRACE).map { it.id() } shouldBe listOf(other.vacancyId)
                setup.commits() shouldBe 2
            }
        },
    )
